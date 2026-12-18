package top.yogiczy.mytv.ui.screens.leanback.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import top.yogiczy.mytv.data.entities.EpgList
import top.yogiczy.mytv.data.entities.EpgList.Companion.mergeFrom
import top.yogiczy.mytv.data.entities.IptvGroupList
import top.yogiczy.mytv.data.entities.IptvGroupList.Companion.iptvList
import top.yogiczy.mytv.data.entities.IptvSourceEntry
import top.yogiczy.mytv.data.entities.MediaSource
import top.yogiczy.mytv.data.repositories.epg.EpgRepository
import top.yogiczy.mytv.data.repositories.iptv.IptvRepository
import top.yogiczy.mytv.data.utils.Constants
import top.yogiczy.mytv.ui.utils.SP
import top.yogiczy.mytv.ui.utils.SettingsChangeBus
import kotlin.coroutines.coroutineContext

class LeanbackMainViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<LeanbackMainUiState>(LeanbackMainUiState.Loading())
    val uiState: StateFlow<LeanbackMainUiState> = _uiState.asStateFlow()

    /** 一次性底部提示（例如“XX直播源加载失败”），由主界面收集并展示 */
    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    private var initialJob: Job? = null
    private var epgJob: Job? = null

    /** 后台加载中的直播源：sourceId -> (url, Job) */
    private val sourceLoadJobs = mutableMapOf<String, Pair<String, Job>>()

    /** 本次运行中已确认失效的源：sourceId -> url（下次启动会重新检测） */
    private val failedIptv = mutableMapOf<String, String>()
    private val failedEpg = mutableMapOf<String, String>()

    /**
     * 内置默认源由本机网关（YspLiveService）提供，网关通过 Chaquopy 启动 Python，
     * 需要数秒才能监听 127.0.0.1:8767。若在网关就绪前取址失败就直接判定失效，
     * 最左侧「默认」源会永久消失。
     * 默认源不能按用户添加源的方式“判失效后跳过”：它是 APP 的核心能力，
     * 必须始终重试加载；首轮快速重试（约 30 秒）仍失败时给出明确提示，
     * 之后转入低频（15 秒一次）后台持续重试，恢复后也提示一次。
     */
    private var defaultSourceRetryCount = 0
    private var defaultSourceRetryJob: Job? = null
    /** 首轮快速重试失败后是否已提示过：避免每轮重试都弹提示；恢复后复位 */
    private var defaultSourceFailureNotified = false

    init {
        reload()

        // 网页/设置页改动配置后实时刷新；已进入播放时只后台刷新，不打断当前播放
        viewModelScope.launch {
            SettingsChangeBus.events.collect {
                delay(150) // 合并短时间内多次改动
                reload()
            }
        }
    }

    /** 供设置页在关闭时主动触发刷新 */
    fun reload() {
        if (_uiState.value is LeanbackMainUiState.Ready) {
            refreshReadySources()
        } else {
            loadInitial()
        }
    }

    /**
     * 首次进入 / 全量重新加载：
     * 按顺序尝试启用的直播源，只要有一个源加载成功就立刻进入主界面开始播放；
     * 其余已启用的直播源在后台继续加载，失效的不会阻塞播放。
     */
    private fun loadInitial() {
        initialJob?.cancel()
        defaultSourceRetryJob?.cancel()
        defaultSourceRetryCount = 0
        defaultSourceFailureNotified = false
        sourceLoadJobs.values.forEach { it.second.cancel() }
        sourceLoadJobs.clear()
        epgJob?.cancel()
        failedIptv.clear()
        failedEpg.clear()

        initialJob = viewModelScope.launch {
            // 合并节目单缓存的读取（可达数 MB）放到 IO 线程，与直播源网络加载并行；
            // 读完后仅在节目单仍为空时填充，绝不覆盖后台刷新结果，也不阻塞进入 Ready。
            if (SP.epgEnable) {
                viewModelScope.launch(Dispatchers.IO) {
                    val cached = EpgRepository.readMergedCache()
                    if (cached != null && cached.isNotEmpty()) {
                        withContext(Dispatchers.Main) {
                            val ready = _uiState.value as? LeanbackMainUiState.Ready ?: return@withContext
                            if (ready.epgList.isEmpty()) _uiState.value = ready.copy(epgList = cached)
                        }
                    }
                }
            }
            // 优先加载上次使用的源，启动后尽量回到上次观看的源
            val savedSourceId = SP.iptvCurrentSourceId
            val sources = SP.iptvSourceList.filter { it.enabled }.let { list ->
                list.filter { it.id == savedSourceId } + list.filter { it.id != savedSourceId }
            }
            if (sources.isEmpty()) {
                _uiState.value = LeanbackMainUiState.Error("没有启用的直播源")
                return@launch
            }

            val loaded = mutableListOf<IptvSourceEntry>()
            val initialFailures = mutableListOf<String>()
            for (source in sources) {
                _uiState.value = LeanbackMainUiState.Loading(
                    "获取直播源：${source.name.ifBlank { "未命名" }}..."
                )
                val groupList = loadOneIptvWithTimeout(source)
                if (groupList != null) {
                    loaded += IptvSourceEntry(source, groupList)
                    break
                } else if (source.id == SP.DEFAULT_IPTV_SOURCE_ID) {
                    // 默认源是核心能力，永不判失效：即使初次加载失败也不写入 failedIptv，
                    // 让它进入进入主界面后的后台重试链（launchSourceLoad）持续重试直到恢复。
                    initialFailures += sourceFailureMessage(source, "直播源")
                } else {
                    failedIptv[source.id] = source.url
                    initialFailures += sourceFailureMessage(source, "直播源")
                }
            }

            if (loaded.isEmpty()) {
                _uiState.value = LeanbackMainUiState.Error("获取远程直播源失败，请检查网络连接")
                SP.iptvSourceUrlHistoryList -= SP.iptvSourceUrl
                return@launch
            }

            val entries = loaded.toList()
            _uiState.value = LeanbackMainUiState.Ready(
                iptvSources = entries,
                currentSourceId = resolveCurrentSourceId(entries),
                epgList = EpgList(),
            )
            entries.forEach { SP.iptvSourceUrlHistoryList += it.source.url }

            // 在第一个可用源之前失败且被跳过的源，进入主界面后补一条底部提示
            initialFailures.forEach { emitToast(it) }

            // 进入主界面后再后台补齐其余启用的直播源并加载节目单
            refreshReadySources()
        }
    }

    /**
     * 已进入播放界面时的后台刷新：
     * - 保留仍然有效的已加载源，当前播放频道不被中断；
     * - 新添加 / 修改链接 / 重新启用的源在后台加载，每个源独立超时；
     * - 超时或失败：底部提示“XX直播源加载失败”，且不加入最左侧源栏；
     * - 停用 / 删除的源立即从最左侧源栏移除。
     */
    private fun refreshReadySources() {
        val current = _uiState.value as? LeanbackMainUiState.Ready ?: return
        val enabledSources = SP.iptvSourceList.filter { it.enabled }
        val enabledById = enabledSources.associateBy { it.id }

        // 清理已停用/删除/改链接的失败记录，便于重新启用或改链接后重试
        failedIptv.keys.removeAll { id -> enabledById[id]?.url != failedIptv[id] }

        val oldById = current.iptvSources.associateBy { it.id }
        val kept = enabledSources.mapNotNull { src ->
            oldById[src.id]?.takeIf { it.source.url == src.url }?.let { IptvSourceEntry(src, it.groupList) }
        }
        val keptIds = kept.map { it.id }.toSet()

        // 取消失去意义的加载任务（源停用/删除/改链接，或已经加载成功）
        val iterator = sourceLoadJobs.entries.iterator()
        while (iterator.hasNext()) {
            val (id, jobInfo) = iterator.next()
            val src = enabledById[id]
            if (src == null || src.url != jobInfo.first || id in keptIds) {
                jobInfo.second.cancel()
                iterator.remove()
            }
        }

        if (kept.isNotEmpty()) {
            val newCurrentId = if (kept.any { it.id == current.currentSourceId }) {
                current.currentSourceId
            } else {
                kept.first().id
            }
            if (kept != current.iptvSources || newCurrentId != current.currentSourceId) {
                _uiState.value = current.copy(iptvSources = kept, currentSourceId = newCurrentId)
            }
        }

        // 新添加 / 改链接 / 重新启用的源：后台并行加载
        enabledSources.forEach { src ->
            if (src.id in keptIds) return@forEach
            if (failedIptv[src.id] == src.url) return@forEach
            val running = sourceLoadJobs[src.id]
            if (running != null && running.first == src.url) return@forEach
            launchSourceLoad(src)
        }

        scheduleEpgRefresh(300)
    }

    private fun launchSourceLoad(source: MediaSource) {
        val job = viewModelScope.launch {
            val thisJob = coroutineContext[Job]
            val groupList = loadOneIptvWithTimeout(source)

            // 任务已被新的配置取消/替换时不更新，也不提示
            if (sourceLoadJobs[source.id]?.second !== thisJob) return@launch
            sourceLoadJobs.remove(source.id)

            val stillDesired = SP.iptvSourceList.any {
                it.id == source.id && it.enabled && it.url == source.url
            }
            if (!stillDesired) return@launch

            if (groupList != null) {
                failedIptv.remove(source.id)
                if (source.id == SP.DEFAULT_IPTV_SOURCE_ID) {
                    defaultSourceRetryCount = 0
                    if (defaultSourceFailureNotified) {
                        defaultSourceFailureNotified = false
                        emitToast("默认直播源已恢复")
                    }
                }
                addLoadedSource(source, groupList)
            } else if (source.id == SP.DEFAULT_IPTV_SOURCE_ID) {
                // 默认源永不判失效：它是 APP 的核心能力，必须持续重试加载。
                // 首轮（约 30 秒内 5 次）快速重试网关启动竞态；仍失败则明确提示，
                // 之后每 15 秒后台重试一次直到恢复。
                val firstRound = defaultSourceRetryCount < DEFAULT_SOURCE_MAX_RETRY
                if (firstRound) defaultSourceRetryCount++ else defaultSourceRetryCount = DEFAULT_SOURCE_MAX_RETRY + 1
                val delayMs = if (firstRound) 2000L * defaultSourceRetryCount else 15_000L
                if (!firstRound && !defaultSourceFailureNotified) {
                    defaultSourceFailureNotified = true
                    emitToast("默认直播源加载失败，将持续重试；期间可先使用其他直播源")
                }
                defaultSourceRetryJob?.cancel()
                defaultSourceRetryJob = viewModelScope.launch {
                    delay(delayMs)
                    if ((_uiState.value as? LeanbackMainUiState.Ready)?.iptvSources?.any { it.id == source.id } == true) return@launch
                    if (SP.iptvSourceList.any { it.id == source.id && it.enabled && it.url == source.url }) {
                        failedIptv.remove(source.id)
                        launchSourceLoad(source)
                    }
                }
            } else {
                failedIptv[source.id] = source.url
                emitToast(sourceFailureMessage(source, "直播源"))
            }
        }
        sourceLoadJobs[source.id] = source.url to job
    }

    companion object {
        /** 本机网关冷启动较慢，默认源最多重试 5 次（2+4+6+8+10s，覆盖约 30s 启动窗口） */
        private const val DEFAULT_SOURCE_MAX_RETRY = 5
    }

    private fun addLoadedSource(source: MediaSource, groupList: IptvGroupList) {
        val current = _uiState.value as? LeanbackMainUiState.Ready ?: return
        val enabled = SP.iptvSourceList.filter { it.enabled }
        val latest = enabled.firstOrNull { it.id == source.id && it.url == source.url } ?: return

        val map = current.iptvSources.associateBy { it.id }.toMutableMap()
        map[latest.id] = IptvSourceEntry(latest, groupList)
        val ordered = enabled.mapNotNull { map[it.id] }
        if (ordered.isEmpty()) return

        val newCurrentId = if (ordered.any { it.id == current.currentSourceId }) {
            current.currentSourceId
        } else {
            ordered.first().id
        }
        _uiState.value = current.copy(iptvSources = ordered, currentSourceId = newCurrentId)
        SP.iptvSourceUrlHistoryList += latest.url

        // 新源可能包含新的频道名，重新过滤合并节目单（后台进行）
        scheduleEpgRefresh(600)
    }

    private fun resolveCurrentSourceId(entries: List<IptvSourceEntry>): String {
        val saved = SP.iptvCurrentSourceId
        return if (entries.any { it.id == saved }) saved else entries.first().id
    }

    private suspend fun loadOneIptvWithTimeout(source: MediaSource): IptvGroupList? {
        return try {
            val isDefaultSource = source.id == SP.DEFAULT_IPTV_SOURCE_ID
            // 内置默认源读随包固化的 assets/default_all.m3u：完全本地、瞬时可读，
            // 不再等网关 8767 端口就绪，也不走网络 —— 从根上消除“加载默认源失败/超时”。
            // 播放地址仍指向本机网关的 /xxx.m3u8 与 /proxy.ts，网关在后台异步启动不影响列表展示。
            if (isDefaultSource) {
                return withTimeoutOrNull(Constants.IPTV_SOURCE_LOAD_TIMEOUT) {
                    IptvRepository().getBuiltinGroupList(
                        assetName = Constants.DEFAULT_IPTV_ASSET,
                        simplify = SP.iptvSourceSimplify,
                    )
                }?.takeIf { it.isNotEmpty() }
            }
            // 自定义源：每次加载与远端 hash 对比，仅远端非空且格式正确时更新缓存；
            withTimeoutOrNull(Constants.IPTV_SOURCE_LOAD_TIMEOUT + 3_000L) {
                IptvRepository(cacheKey = IptvRepository.cacheKeyFor(source.url)).getIptvGroupList(
                    sourceUrl = source.url,
                    cacheTime = SP.iptvSourceCacheTime,
                    simplify = SP.iptvSourceSimplify,
                    verifyRemoteHash = true,
                )
            }?.takeIf { it.isNotEmpty() }
        } catch (ex: CancellationException) {
            throw ex
        } catch (ex: Exception) {
            null
        }
    }

    private fun scheduleEpgRefresh(delayMs: Long) {
        epgJob?.cancel()
        epgJob = viewModelScope.launch {
            if (delayMs > 0) delay(delayMs)
            val ready = _uiState.value as? LeanbackMainUiState.Ready ?: return@launch
            refreshEpg(ready.iptvSources)
        }
    }

    /**
     * EPG 后台互补加载：
     * - 用户自定义源 + 内置默认源并发加载，各自独立超时，任一成功立即合并展示，不被失效源阻塞；
     * - 内置 4 个互补源随后逐个、错峰加载，结果合并进已有节目单；
     * - 全部在后台协程进行，不阻塞主界面与播放。
     */
    private suspend fun refreshEpg(iptvEntries: List<IptvSourceEntry>) {
        if (!SP.epgEnable) return
        if (_uiState.value !is LeanbackMainUiState.Ready) return

        // 当前所有直播源的频道名合集，用于过滤 EPG（节目单共用，不随源切换）
        val filteredChannels = iptvEntries.flatMap { it.groupList.iptvList.map { ch -> ch.channelName } }
            .distinct()

        val enabledCustom = SP.epgSourceList.filter { it.enabled && it.url.isNotBlank() }
        val customById = enabledCustom.associateBy { it.id }
        // 已停用/删除/改链接的失败记录清掉，便于重新启用或换链接后重试
        failedEpg.keys.removeAll { id -> customById[id]?.url != failedEpg[id] }
        val pendingCustom = enabledCustom.filter { failedEpg[it.id] != it.url }

        // 内置互补源可由 assets/InitialConfig.json 覆盖（内置源失效时改配置重装即可换源）
        val builtinExtraUrls = SP.epgBuiltinExtraUrls

        // 以当前已显示的节目单（含启动时读出的持久化合并缓存）为起点做增量合并，
        // 保证后台刷新只增不减：某个源本次刷新失败时，不会把上次已缓存的完整节目单
        // 覆盖成残缺结果。
        val currentEpg = (_uiState.value as? LeanbackMainUiState.Ready)?.epgList ?: EpgList()
        val merged = MutableListState(currentEpg)

        // 主源（用户自定义 + 默认）并发，各自独立超时
        val primaryTasks = mutableListOf<Pair<MediaSource?, String>>()
        val seenUrls = mutableSetOf<String>()
        pendingCustom.forEach { if (seenUrls.add(it.url)) primaryTasks += it to it.url }
        if (seenUrls.add(Constants.EPG_XML_URL)) primaryTasks += null to Constants.EPG_XML_URL

        if (primaryTasks.isNotEmpty()) {
            coroutineScope {
                val results = Channel<Pair<MediaSource?, EpgList?>>(Channel.UNLIMITED)
                val jobs = primaryTasks.map { (source, url) ->
                    launch {
                        results.send(source to loadOneEpg(url, filteredChannels, verifyAlways = source != null))
                    }
                }
                var firstPublished = false
                repeat(primaryTasks.size) {
                    val (source, list) = results.receive()
                    if (list != null && list.isNotEmpty()) {
                        merged.value = merged.value.mergeFrom(list)
                        // 只在第一个源成功时发布一次，尽快给用户看到节目单；
                        // 后续合并累积到末尾统一发布，避免每个源都触发一次全界面重组
                        // （每次重组都要遍历近 10 万条节目，低性能设备上会卡顿）。
                        if (!firstPublished) {
                            publishEpg(merged.value)
                            firstPublished = true
                        }
                    } else if (list == null && source != null) {
                        failedEpg[source.id] = source.url
                        emitToast(sourceFailureMessage(source, "节目单源"))
                    }
                }
                jobs.forEach { it.join() }
            }
        }

        // 互补源：内置互补接口后台错峰加载，边加载边合并
        // （用户自定义源已在主源阶段加载并合并，此处不重复下载）
        val loadedUrls = primaryTasks.map { it.second }.toSet()
        val extraUrls = builtinExtraUrls
            .filter { it !in loadedUrls }
            .distinct()
        extraUrls.forEach { url ->
            if (url.isBlank()) return@forEach
            delay(400) // 错峰，避免同时打满带宽拖慢正在播放的直播
            val list = loadOneEpg(url, filteredChannels, verifyAlways = false)
            if (list != null && list.isNotEmpty()) {
                merged.value = merged.value.mergeFrom(list)
            }
        }

        // 所有源合并完毕后，统一发布一次最终节目单（前面只在首个源到达时发布过一次）。
        publishEpg(merged.value)

        // 合并缓存落盘：整轮（主源 + 互补源）全部合并完只写一次，而不是每合并
        // 一个源就重写一遍几 MB 文件。旧逻辑在低性能设备上连续写 5 次
        // 8MB 文件 + 每轮对近 10 万条节目做全量去重排序，直接把主线程和 IO 拖满，
        // 表现为「按遥控器加载频道列表明显变迟缓」。
        val finalEpg = merged.value
        if (finalEpg.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                EpgRepository.writeMergedCache(finalEpg)
            }
        }
    }

    private fun publishEpg(epgList: EpgList) {
        val current = _uiState.value as? LeanbackMainUiState.Ready ?: return
        _uiState.value = current.copy(epgList = epgList)
    }

    /** 返回 null 表示该节目单源加载失败/超时；空 EpgList 表示加载成功但没有匹配频道 */
    private suspend fun loadOneEpg(
        url: String,
        filteredChannels: List<String>,
        verifyAlways: Boolean,
    ): EpgList? {
        return try {
            withTimeoutOrNull(Constants.EPG_SOURCE_LOAD_TIMEOUT + 8_000L) {
                EpgRepository(cacheKey = EpgRepository.cacheKeyFor(url)).getEpgList(
                    xmlUrl = url,
                    filteredChannels = filteredChannels,
                    refreshTimeThreshold = SP.epgRefreshTimeThreshold,
                    verifyAlways = verifyAlways,
                )
            }
        } catch (ex: CancellationException) {
            throw ex
        } catch (ex: Exception) {
            null
        }
    }

    private fun sourceFailureMessage(source: MediaSource, kind: String): String =
        "${source.name.ifBlank { "未命名" }}${kind}加载失败"

    private fun emitToast(message: String) {
        _toastMessages.tryEmit(message)
    }

    /** 切换当前直播源（仅影响频道列表与播放，节目单共用） */
    fun switchSource(id: String) {
        val current = _uiState.value as? LeanbackMainUiState.Ready ?: return
        if (id == current.currentSourceId) return
        if (!current.iptvSources.any { it.id == id }) return
        SP.iptvCurrentSourceId = id
        _uiState.value = current.copy(currentSourceId = id)
    }

    /** 简易可变包装，避免协程内闭包引用问题 */
    private class MutableListState(var value: EpgList)
}

sealed interface LeanbackMainUiState {
    data class Loading(val message: String? = null) : LeanbackMainUiState
    data class Error(val message: String? = null) : LeanbackMainUiState
    data class Ready(
        val iptvSources: List<IptvSourceEntry> = emptyList(),
        val currentSourceId: String = SP.DEFAULT_IPTV_SOURCE_ID,
        val epgList: EpgList = EpgList(),
    ) : LeanbackMainUiState {
        val currentSource: IptvSourceEntry
            get() = iptvSources.firstOrNull { it.id == currentSourceId } ?: iptvSources.first()

        val iptvGroupList: IptvGroupList get() = currentSource.groupList
    }
}
