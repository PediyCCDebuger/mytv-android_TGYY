package top.yogiczy.mytv.ui.screens.leanback.main.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yogiczy.mytv.data.entities.Iptv
import top.yogiczy.mytv.data.entities.IptvGroupList
import top.yogiczy.mytv.data.entities.IptvGroupList.Companion.iptvIdx
import top.yogiczy.mytv.data.entities.IptvGroupList.Companion.iptvList
import top.yogiczy.mytv.data.repositories.iptv.IptvRepository
import top.yogiczy.mytv.data.utils.Constants
import top.yogiczy.mytv.ui.screens.leanback.toast.LeanbackToastState
import top.yogiczy.mytv.ui.screens.leanback.video.LeanbackVideoPlayerState
import top.yogiczy.mytv.ui.screens.leanback.video.rememberLeanbackVideoPlayerState
import top.yogiczy.mytv.ui.utils.SP
import top.yogiczy.mytv.utils.Loggable
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

@Stable
class LeanbackMainContentState(
    private val coroutineScope: CoroutineScope,
    private val videoPlayerState: LeanbackVideoPlayerState,
    private var iptvGroupList: IptvGroupList,
) : Loggable() {
    private var _currentIptv by mutableStateOf(Iptv())
    val currentIptv get() = _currentIptv

    private var _currentIptvUrlIdx by mutableIntStateOf(0)
    val currentIptvUrlIdx get() = _currentIptvUrlIdx

    /** ==================== 备用源（央视频 webview）兜底 ==================== */
    /** 从 assets 加载的备用频道列表；仅内存中，不写入用户源列表、不持久化 */
    private var fallbackGroupList: IptvGroupList = IptvGroupList()
    /** 当前是否正在播放备用源 */
    private var usingFallback by mutableStateOf(false)
    /** 是否已进入“默认源连续失败”兜底态：此状态下左右键用于切换默认/备用源 */
    private var _fallbackArmed by mutableStateOf(false)
    val fallbackArmed get() = _fallbackArmed
    /** 连续失败计数（首帧到达会清零） */
    private var consecutiveFailures = 0
    private var lastFailureAt = 0L

    private var _isPanelVisible by mutableStateOf(false)
    var isPanelVisible
        get() = _isPanelVisible
        set(value) {
            _isPanelVisible = value
        }

    private var _isSettingsVisible by mutableStateOf(false)
    var isSettingsVisible
        get() = _isSettingsVisible
        set(value) {
            _isSettingsVisible = value
        }

    private var _isTempPanelVisible by mutableStateOf(false)
    var isTempPanelVisible
        get() = _isTempPanelVisible
        set(value) {
            _isTempPanelVisible = value
        }

    /** 临时频道面板的自动隐藏任务。由点亮面板的地方统一布防，
     *  不再单点依赖播放器 onReady（首次启动监听未注册、1.5s 内换源都会让它丢失）。 */
    private var tempPanelHideJob: Job? = null

    /**
     * 点亮左下角临时频道面板后调用：延迟 [Constants.UI_TEMP_PANEL_SCREEN_SHOW_DURATION] 自动收起。
     * 每次调用都取消上一次任务，以最后一次点亮为准；若期间频道被再次切换（名字或地址序号变化），
     * 旧任务放弃隐藏，由新频道自己的点亮流程重新布防，避免把正在显示的新频道面板误关掉。
     */
    private fun scheduleHideTempPanel() {
        tempPanelHideJob?.cancel()
        val name = _currentIptv.name
        val urlIdx = _currentIptvUrlIdx
        tempPanelHideJob = coroutineScope.launch {
            delay(Constants.UI_TEMP_PANEL_SCREEN_SHOW_DURATION)
            if (name == _currentIptv.name && urlIdx == _currentIptvUrlIdx) {
                _isTempPanelVisible = false
            }
        }
    }

    private var _isQuickPanelVisible by mutableStateOf(false)
    var isQuickPanelVisible
        get() = _isQuickPanelVisible
        set(value) {
            _isQuickPanelVisible = value
        }

    init {
        changeCurrentIptv(iptvGroupList.iptvList.getOrElse(SP.iptvLastIptvIdx) {
            iptvGroupList.firstOrNull()?.iptvList?.firstOrNull() ?: Iptv()
        })

        // 异步加载 assets 内置的央视频 webview 备用源：不占网络主链路、不写缓存、
        // 也不加入用户源列表。加载完成前兜底能力不可用，不影响正常播放。
        coroutineScope.launch {
            val fb = runCatching {
                withContext(Dispatchers.IO) {
                    IptvRepository().getBuiltinGroupList(Constants.FALLBACK_IPTV_ASSET)
                }
            }.getOrNull()
            if (fb != null && fb.isNotEmpty()) fallbackGroupList = fb
        }

        videoPlayerState.onReady {
            // 面板真正出画面后再统一布防隐藏（首帧到达是更稳定的计时起点）
            scheduleHideTempPanel()

            // 记忆可播放的域名
            val url = _currentIptv.urlList.getOrNull(_currentIptvUrlIdx)
            if (!url.isNullOrBlank() && !url.trim().startsWith("webview://", ignoreCase = true)) {
                SP.iptvPlayableHostList += getUrlHost(url)
            }
            // 成功出画面：清零连续失败，兜底态自然解除（用户又能正常看了）
            consecutiveFailures = 0
            if (_fallbackArmed && usingFallback) _fallbackArmed = false
        }

        videoPlayerState.onError {
            // 回看播放中出错不换源：换源会静默切回直播（isCatchup 变 false），
            // 用户按一次返回键就会直接退出 APP；回看的错误由播放器 IO 重试自愈。
            if (videoPlayerState.isCatchup) return@onError
            // 备用源(webview)的错误不计入默认源失败，也不触发换源
            val curUrl = _currentIptv.urlList.getOrNull(_currentIptvUrlIdx) ?: ""
            if (curUrl.trim().startsWith("webview://", ignoreCase = true)) return@onError

            // 连续失败计数：2 秒内多次错误只算一次，避免同一次停更的连锁回调
            val now = System.currentTimeMillis()
            if (now - lastFailureAt > 2_000L) consecutiveFailures++
            lastFailureAt = now

            if (_currentIptvUrlIdx < _currentIptv.urlList.size - 1) {
                changeCurrentIptv(_currentIptv, _currentIptvUrlIdx + 1)
            }

            // 从记忆中删除不可播放的域名
            SP.iptvPlayableHostList -= getUrlHost(curUrl)

            // 默认源连续失败达到阈值 → 进入兜底态，提示可切换备用源（只提示一次）
            if (!usingFallback && fallbackGroupList.isNotEmpty() && consecutiveFailures >= FALLBACK_FAILURE_THRESHOLD && !_fallbackArmed) {
                _fallbackArmed = true
                LeanbackToastState.I.showToast("默认源播放异常，可按遥控器左右键切换到备用源（央视频）")
                log.w("默认源连续失败 $consecutiveFailures 次，已进入备用源兜底态")
            }
        }

        videoPlayerState.onCutoff {
            // 网页源(webview://)不经 Media3 解码，位置/停更检测对它无意义；
            // 停更定时器若对网页源触发，会重放同一网页地址，
            // 表现为「加载完播放后又重新加载一次」。直接忽略。
            val currentUrl = _currentIptv.urlList.getOrNull(_currentIptvUrlIdx) ?: ""
            if (currentUrl.trim().startsWith("webview://", ignoreCase = true)) return@onCutoff
            // 自动恢复重载不是用户换台：静默进行，不再弹左下角临时频道信息，
            // 否则会看起来像"自己又切了一次台"。
            changeCurrentIptv(_currentIptv, _currentIptvUrlIdx, silent = true)
        }
    }

    private fun getPrevIptv(): Iptv {
        val currentIndex = iptvGroupList.iptvIdx(_currentIptv)
        return iptvGroupList.iptvList.getOrElse(currentIndex - 1) {
            iptvGroupList.lastOrNull()?.iptvList?.lastOrNull() ?: Iptv()
        }
    }

    private fun getNextIptv(): Iptv {
        val currentIndex = iptvGroupList.iptvIdx(_currentIptv)
        return iptvGroupList.iptvList.getOrElse(currentIndex + 1) {
            iptvGroupList.firstOrNull()?.iptvList?.firstOrNull() ?: Iptv()
        }
    }

    fun changeCurrentIptv(iptv: Iptv, urlIdx: Int? = null, silent: Boolean = false) {
        _isPanelVisible = false

        if (iptv == _currentIptv && urlIdx == null) return

        if (iptv == _currentIptv && urlIdx != _currentIptvUrlIdx) {
            SP.iptvPlayableHostList -= getUrlHost(_currentIptv.urlList[_currentIptvUrlIdx])
        }

        if (!silent) _isTempPanelVisible = true

        _currentIptv = iptv
        // 备用源频道的下标不写入“上次观看频道”，避免污染默认源的下次启动选择
        if (!usingFallback) SP.iptvLastIptvIdx = iptvGroupList.iptvIdx(_currentIptv)

        _currentIptvUrlIdx = if (urlIdx == null) {
            // 优先从记忆中选择可播放的域名
            max(0, _currentIptv.urlList.indexOfFirst {
                SP.iptvPlayableHostList.contains(getUrlHost(it))
            })
        } else {
            (urlIdx + _currentIptv.urlList.size) % _currentIptv.urlList.size
        }

        if (iptv.urlList.isEmpty()) {
            log.w("频道 ${iptv.name} 没有可用的播放地址，跳过播放")
            return
        }

        val url = iptv.urlList[_currentIptvUrlIdx]
        log.d("播放${iptv.name}（${_currentIptvUrlIdx + 1}/${_currentIptv.urlList.size}）: $url")

        videoPlayerState.prepare(url)

        // 兜底：即便播放器始终不触发 onReady（首次启动监听未注册、网页源同步 ready 丢失、
        // 或反复换源让校验失败），面板也一定会在这里布防的定时器到期后自动收起。
        scheduleHideTempPanel()
    }

    /**
     * 切换直播源：更新当前分组列表，并播放新源的第一个频道。
     * 节目单不随源切换（全源共用）。
     */
    fun switchIptvSource(newGroupList: IptvGroupList) {
        iptvGroupList = newGroupList
        val first = newGroupList.firstOrNull()?.iptvList?.firstOrNull()
        if (first != null) {
            changeCurrentIptv(first)
        } else {
            _isPanelVisible = false
            log.w("切换到的直播源没有频道")
        }
    }

    /** 配置重载后刷新分组列表引用（保持当前频道不变） */
    fun updateIptvGroupList(newGroupList: IptvGroupList) {
        if (usingFallback) {
            defaultGroupListRef = newGroupList
            return
        }
        iptvGroupList = newGroupList
    }

    /**
     * 兜底态下切换播放源：在“当前默认源频道列表”与“备用源频道列表”之间往返。
     * 尽量保持当前频道名一致（按 channelName/name 匹配），匹配不到则回到第一个频道。
     * 仅切换内存中的 iptvGroupList 引用，不改 SP、不写入用户源列表，重启即回到默认源。
     */
    fun toggleFallbackSource() {
        val fb = fallbackGroupList
        if (fb.isEmpty()) return
        val currentName = _currentIptv.channelName.ifBlank { _currentIptv.name }
        if (!usingFallback) {
            // 记住默认源列表引用，切回时恢复
            defaultGroupListRef = iptvGroupList
            usingFallback = true
            iptvGroupList = fb
            val target = fb.iptvList.firstOrNull { it.channelName == currentName || it.name == currentName }
                ?: fb.iptvList.firstOrNull()
            if (target != null) changeCurrentIptv(target)
            LeanbackToastState.I.showToast("已切换到备用源（央视频）")
        } else {
            usingFallback = false
            iptvGroupList = defaultGroupListRef ?: iptvGroupList
            val target = iptvGroupList.iptvList.firstOrNull { it.channelName == currentName || it.name == currentName }
                ?: iptvGroupList.iptvList.firstOrNull()
            if (target != null) changeCurrentIptv(target)
            // 回到默认源后解除兜底态；若仍持续失败，onError 会重新布防一次
            _fallbackArmed = false
            consecutiveFailures = 0
            LeanbackToastState.I.showToast("已切回默认源")
        }
    }

    /** 默认源列表引用（进入备用源前的快照） */
    private var defaultGroupListRef: IptvGroupList? = null

    /**
     * 切换直播源：替换当前频道列表并播放该源第一个频道。
     * 节目单共用，不随源切换。
     */
    fun switchSource(newGroupList: IptvGroupList) {
        if (newGroupList.isEmpty()) return
        usingFallback = false
        defaultGroupListRef = null
        _fallbackArmed = false
        consecutiveFailures = 0
        iptvGroupList = newGroupList
        val first = newGroupList.iptvList.firstOrNull() ?: return
        changeCurrentIptv(first)
    }

    /**
     * 仅切换内存中的频道列表引用，不立即播放。
     * 供「从收藏切到对应直播源」使用：先切列表，再 changeCurrentIptv 播放收藏项本身的地址，
     * 避免先播新源第一个频道造成闪一下。
     */
    fun setGroupListWithoutPlaying(newGroupList: IptvGroupList) {
        if (newGroupList.isEmpty()) return
        usingFallback = false
        defaultGroupListRef = null
        _fallbackArmed = false
        consecutiveFailures = 0
        iptvGroupList = newGroupList
    }

    /** 配置重载后同步频道列表引用；若当前频道已不在新列表中则回到第一个 */
    fun updateGroupList(newGroupList: IptvGroupList) {
        if (newGroupList.isEmpty()) return
        // 正在使用备用源时，后台源刷新不得把列表引用切回默认源
        if (usingFallback) {
            defaultGroupListRef = newGroupList
            return
        }
        iptvGroupList = newGroupList
        if (!newGroupList.iptvList.contains(_currentIptv)) {
            // keep playing current channel even if not in new list
        }
    }

    fun changeCurrentIptvToPrev() {
        changeCurrentIptv(getPrevIptv())
    }

    fun changeCurrentIptvToNext() {
        changeCurrentIptv(getNextIptv())
    }

    /**
     * 回看某个已播完的节目：在直播地址上追加时移参数，由本机网关裁出对应时段的流。
     * 失败时由播放器的错误回调退回直播地址，不会卡死。
     */
    fun playCatchup(iptv: Iptv, startAt: Long, endAt: Long) {
        _isPanelVisible = false

        if (iptv.urlList.isEmpty()) {
            log.w("频道 ${iptv.name} 没有可用的播放地址，无法回看")
            return
        }

        // 防重复触发：遥控器偶尔会把一次确认派发成两次事件，2.5s 内
        // 对同一时段的重复请求直接忽略（否则提示/播放列表都会来两遍）
        val now = System.currentTimeMillis()
        if (videoPlayerState.isCatchup && _lastCatchupKey == "${iptv.channelName}@$startAt-$endAt"
            && now - _lastCatchupAt < 2500
        ) {
            log.d("回看重复触发，已忽略: ${iptv.name} $startAt-$endAt")
            return
        }
        _lastCatchupKey = "${iptv.channelName}@$startAt-$endAt"
        _lastCatchupAt = now

        _currentIptv = iptv
        SP.iptvLastIptvIdx = iptvGroupList.iptvIdx(_currentIptv)
        _currentIptvUrlIdx = max(0, _currentIptv.urlList.indexOfFirst {
            SP.iptvPlayableHostList.contains(getUrlHost(it))
        })
        // 进入回看不弹左下角临时频道面板：它显示的是直播 EPG（「正在播放：xxx」
        // 与实际回看内容对不上），且与「回看：xxx」提示同时出现造成重复提示观感；
        // 回看场景只保留一条提示
        _isTempPanelVisible = false

        val formatter = SimpleDateFormat("yyyyMMddHHmmss", Locale.CHINA)
        val base = iptv.urlList[_currentIptvUrlIdx]
        val separator = if (base.contains("?")) "&" else "?"
        val url = base + separator +
                "playseek=" + formatter.format(Date(startAt)) +
                "-" + formatter.format(Date(endAt))

        log.d("回看${iptv.name}: $url")
        videoPlayerState.prepare(url)
    }

    /** 退出回看，回到当前频道的直播 */
    fun exitCatchup() {
        LeanbackToastState.I.showToast("已退出回放")
        changeCurrentIptv(_currentIptv, _currentIptvUrlIdx)
    }

    /** 上一次按返回键的时间：用于回看的「再按一次返回」确认 */
    private var catchupBackAt = 0L

    /** 上一次进入回看的时段标识与时间：防止同一次确认被派发两次 */
    private var _lastCatchupKey = ""
    private var _lastCatchupAt = 0L

    /**
     * 回看模式下按返回键：
     * - 回看已播完：提示窗口内按一次返回直接回直播，超时后恢复「两次返回」确认；
     * - 播放中：第一次提示，确认窗口内再按一次才退出回直播。
     * 返回 true 表示已消费（处于回看模式），false 则交给上层正常处理。
     */
    fun handleCatchupBackPress(): Boolean {
        if (!videoPlayerState.isCatchup) return false
        val now = System.currentTimeMillis()
        if (videoPlayerState.isCatchupEnded &&
            now - videoPlayerState.catchupEndedAt < Constants.CATCHUP_ENDED_EXIT_WINDOW
        ) {
            exitCatchup()
            return true
        }
        if (now - catchupBackAt < Constants.CATCHUP_EXIT_CONFIRM_WINDOW) {
            catchupBackAt = 0L
            exitCatchup()
        } else {
            catchupBackAt = now
            LeanbackToastState.I.showToast("再按一次返回键退出回放")
        }
        return true
    }

    companion object {
        /** 默认源连续失败多少次后进入备用源兜底态 */
        private const val FALLBACK_FAILURE_THRESHOLD = 3
    }
}

@Composable
fun rememberLeanbackMainContentState(
    coroutineScope: CoroutineScope = rememberCoroutineScope(),
    videoPlayerState: LeanbackVideoPlayerState = rememberLeanbackVideoPlayerState(),
    iptvGroupList: IptvGroupList = IptvGroupList(),
) = remember {
    LeanbackMainContentState(
        coroutineScope = coroutineScope,
        videoPlayerState = videoPlayerState,
        iptvGroupList = iptvGroupList,
    )
}

private fun getUrlHost(url: String): String {
    return url.split("://").getOrElse(1) { "" }.split("/").firstOrNull() ?: url
}