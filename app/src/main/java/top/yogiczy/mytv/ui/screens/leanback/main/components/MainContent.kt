package top.yogiczy.mytv.ui.screens.leanback.main.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yogiczy.mytv.AppGlobal
import top.yogiczy.mytv.data.entities.EpgList
import top.yogiczy.mytv.data.entities.EpgReservation
import top.yogiczy.mytv.data.entities.FavoriteIptv
import top.yogiczy.mytv.data.entities.FavoriteKey
import top.yogiczy.mytv.data.entities.EpgList.Companion.currentProgrammes
import top.yogiczy.mytv.data.entities.Iptv
import top.yogiczy.mytv.data.entities.IptvGroupList
import top.yogiczy.mytv.data.entities.IptvGroupList.Companion.iptvIdx
import top.yogiczy.mytv.data.entities.IptvGroupList.Companion.iptvList
import top.yogiczy.mytv.ui.screens.leanback.classicpanel.LeanbackClassicPanelScreen
import top.yogiczy.mytv.ui.screens.leanback.components.LeanbackVisible
import top.yogiczy.mytv.ui.screens.leanback.monitor.LeanbackMonitorScreen
import top.yogiczy.mytv.ui.screens.leanback.panel.LeanbackPanelChannelNoSelectScreen
import top.yogiczy.mytv.ui.screens.leanback.panel.LeanbackPanelDateTimeScreen
import top.yogiczy.mytv.ui.screens.leanback.panel.LeanbackPanelScreen
import top.yogiczy.mytv.ui.screens.leanback.panel.LeanbackPanelTempScreen
import top.yogiczy.mytv.ui.screens.leanback.panel.rememberLeanbackPanelChannelNoSelectState
import top.yogiczy.mytv.ui.screens.leanback.quickpanel.LeanbackQuickPanelScreen
import top.yogiczy.mytv.ui.screens.leanback.settings.LeanbackSettingsScreen
import top.yogiczy.mytv.ui.screens.leanback.settings.LeanbackSettingsViewModel
import top.yogiczy.mytv.ui.screens.leanback.toast.LeanbackToastState
import top.yogiczy.mytv.ui.screens.leanback.update.LeanbackUpdateScreen
import top.yogiczy.mytv.ui.screens.leanback.video.LeanbackVideoScreen
import top.yogiczy.mytv.ui.screens.leanback.video.components.LeanbackCatchupControlScreen
import top.yogiczy.mytv.ui.screens.leanback.video.rememberLeanbackVideoPlayerState
import top.yogiczy.mytv.ui.utils.CatchupSupport
import top.yogiczy.mytv.ui.utils.FavoriteStore
import top.yogiczy.mytv.ui.utils.ReservationStore
import top.yogiczy.mytv.ui.utils.SP
import top.yogiczy.mytv.ui.utils.handleLeanbackDragGestures
import top.yogiczy.mytv.ui.utils.handleLeanbackKeyEvents
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LeanbackMainContent(
    modifier: Modifier = Modifier,
    onBackPressed: () -> Unit = {},
    iptvGroupList: IptvGroupList = IptvGroupList(),
    epgList: EpgList = EpgList(),
    iptvSources: List<top.yogiczy.mytv.data.entities.IptvSourceEntry> = emptyList(),
    currentSourceId: String = SP.DEFAULT_IPTV_SOURCE_ID,
    onSwitchSource: (String) -> Unit = {},
    settingsViewModel: LeanbackSettingsViewModel = viewModel(),
) {
    val configuration = LocalConfiguration.current
    val coroutineScope = rememberCoroutineScope()

    val videoPlayerState = rememberLeanbackVideoPlayerState(
        defaultAspectRatioProvider = {
            when (settingsViewModel.videoPlayerAspectRatio) {
                SP.VideoPlayerAspectRatio.ORIGINAL -> null
                SP.VideoPlayerAspectRatio.SIXTEEN_NINE -> 16f / 9f
                SP.VideoPlayerAspectRatio.FOUR_THREE -> 4f / 3f
                SP.VideoPlayerAspectRatio.AUTO -> {
                    configuration.screenHeightDp.toFloat() / configuration.screenWidthDp.toFloat()
                }
            }
        }
    )
    val mainContentState = rememberLeanbackMainContentState(
        videoPlayerState = videoPlayerState,
        iptvGroupList = iptvGroupList,
    )


    // 切换直播源：只切换面板显示的频道列表与持久化选中项，不自动换台；
    // 用户在新源列表里选具体频道时才真正播放。
    val switchSource: (String) -> Unit = { id ->
        if (iptvSources.any { it.id == id }) onSwitchSource(id)
    }

    // 选中源变化 / 配置重载后同步当前源的频道列表引用（保持当前频道继续播放）
    LaunchedEffect(currentSourceId, iptvSources) {
        iptvSources.firstOrNull { it.id == currentSourceId }?.groupList?.let {
            mainContentState.updateGroupList(it)
        }
    }

    // 旧版按频道名收藏 → 按「源 + 频道名」一次性迁移
    LaunchedEffect(iptvSources) {
        FavoriteStore.migrateIfNeeded(iptvSources)
    }

    // 全局收藏列表：按源顺序展示，每条都带所属源名称与在该源中的频道序号
    FavoriteStore.version
    val favoriteKeys = settingsViewModel.iptvChannelFavoriteEntries
    val favoriteIptvs = remember(iptvSources, favoriteKeys) {
        FavoriteStore.buildFavorites(iptvSources, favoriteKeys)
    }

    // 点击收藏：切回收藏所在的直播源，并播放该源自己的频道地址
    val onFavoriteIptvSelected: (FavoriteIptv) -> Unit = { item ->
        val entry = iptvSources.firstOrNull { it.id == item.sourceId }
        if (entry == null) {
            LeanbackToastState.I.showToast("收藏所在直播源暂不可用：${item.sourceName}")
        } else {
            if (item.sourceId != currentSourceId) {
                onSwitchSource(item.sourceId)
                mainContentState.setGroupListWithoutPlaying(entry.groupList)
            }
            mainContentState.changeCurrentIptv(item.iptv)
        }
    }

    // 在当前源列表里长按收藏/取消收藏（记住源 id，避免跨源同名混淆）
    val onCurrentIptvFavoriteToggle: (Iptv) -> Unit = { iptv ->
        if (settingsViewModel.iptvChannelFavoriteEnable) {
            val added = FavoriteStore.toggle(FavoriteKey(currentSourceId, iptv.channelName))
            LeanbackToastState.I.showToast("${if (added) "已收藏" else "取消收藏"}: ${iptv.channelName}")
        }
    }

    // 在收藏列表里长按：只取消收藏对应源的那一条
    val onFavoriteIptvToggle: (FavoriteIptv) -> Unit = { item ->
        val added = FavoriteStore.toggle(item.key)
        LeanbackToastState.I.showToast("${if (added) "已收藏" else "取消收藏"}: ${item.iptv.channelName}（${item.sourceName}）")
    }
    val panelChannelNoSelectState = rememberLeanbackPanelChannelNoSelectState(
        onChannelNoConfirm = {
            val channelNo = it.toInt() - 1

            if (channelNo in iptvGroupList.iptvList.indices) {
                mainContentState.changeCurrentIptv(iptvGroupList.iptvList[channelNo])
            }
        }
    )

    // 经典面板打开时 WebView 不隐藏：按面板实际占据的左侧区域裁剪显示范围，
    // 右侧继续实时播放；打开节目单（右侧再占 240dp）时进一步收窄可见区域。
    // 面板实测占屏宽比例（含节目单）；用它精确裁剪网页源，避免硬编码留下黑带
    var classicPanelWidthFraction by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(mainContentState.isPanelVisible) {
        if (!mainContentState.isPanelVisible) classicPanelWidthFraction = 0f
    }
    val classicPanelVisible =
        settingsViewModel.uiUseClassicPanelScreen && mainContentState.isPanelVisible
    // 任何面板弹出都不再隐藏 WebView：把 WebView 设为 INVISIBLE 会让电视端
    // （Android 9 WebView）拆掉 <video> 的播放表面，面板关闭后画面永久黑屏，
    // 而默认播放源（Media3）在这些面板弹出时始终正常播放。
    // NonFocusableWebView 不抢焦点、不吃触摸；不透明的设置页本身会盖住 WebView，
    // 半透明的快捷面板/频道号面板/经典面板则透出背后继续播放的画面，与默认源一致。

    // 预约记录与「哪些频道支持回看」都依赖本机网关/本地存储，启动时先载入
    LaunchedEffect(Unit) {
        ReservationStore.load()
        CatchupSupport.ensureLoaded()
    }

    // 预约到点自动切台（15 秒粒度，足够贴住节目开始时间）
    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            ReservationStore.pruneExpired(now)

            val due = ReservationStore.list.firstOrNull { now >= it.startAt && now < it.endAt }
            if (due != null) {
                ReservationStore.remove(due)
                iptvGroupList.iptvList.firstOrNull { it.channelName == due.channelName }?.let {
                    mainContentState.changeCurrentIptv(it)
                    LeanbackToastState.I.showToast("预约节目开始：${due.title}")
                }
            }
            delay(15_000)
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        // 防止切换到其他界面时焦点丢失
        // TODO 换一个更好的解决方案
        while (true) {
            if (!mainContentState.isPanelVisible
                && !mainContentState.isSettingsVisible
                && !mainContentState.isQuickPanelVisible
            ) {
                focusRequester.requestFocus()
            }
            delay(100)
        }
    }

    // 焦点丢失时的返回键兜底：onPreviewKeyEvent 只在焦点位于本界面子树内时才触发，
    // 一旦焦点悬空（如从节目单点选回看后面板关闭、焦点尚未恢复），Back 键会绕过
    // Compose 直接走系统返回，导致一次返回就退出 APP。BackHandler 走
    // OnBackPressedDispatcher，与焦点无关；焦点正常时按键会先被下面的预览拦截消费，
    // 不会走到这里，两条路径互不冲突。
    BackHandler {
        if (mainContentState.isPanelVisible) mainContentState.isPanelVisible = false
        else if (mainContentState.isSettingsVisible) mainContentState.isSettingsVisible = false
        else if (mainContentState.isQuickPanelVisible) mainContentState.isQuickPanelVisible = false
        else if (!mainContentState.handleCatchupBackPress()) onBackPressed()
    }

    LeanbackBackPressHandledArea(
        modifier = modifier,
        onBackPressed = {
            if (mainContentState.isPanelVisible) mainContentState.isPanelVisible = false
            else if (mainContentState.isSettingsVisible) mainContentState.isSettingsVisible = false
            else if (mainContentState.isQuickPanelVisible) mainContentState.isQuickPanelVisible =
                false
            else if (!mainContentState.handleCatchupBackPress()) onBackPressed()
        },
    ) {
        LeanbackVideoScreen(
            state = videoPlayerState,
            showMetadataProvider = { settingsViewModel.debugShowVideoPlayerMetadata },
            webViewHidden = false,
            webViewClipStartFraction = if (classicPanelVisible) classicPanelWidthFraction else 0f,
            modifier = Modifier
                .focusRequester(focusRequester)
                .focusable()
                .handleLeanbackKeyEvents(
                    onUp = {
                        if (settingsViewModel.iptvChannelChangeFlip) mainContentState.changeCurrentIptvToNext()
                        else mainContentState.changeCurrentIptvToPrev()
                    },
                    onDown = {
                        if (settingsViewModel.iptvChannelChangeFlip) mainContentState.changeCurrentIptvToPrev()
                        else mainContentState.changeCurrentIptvToNext()
                    },
                    onLeft = {
                        // 回看：左右键快退/快进
                        if (videoPlayerState.isCatchup) {
                            videoPlayerState.seekBy(-SP.videoPlayerSeekStepMs)
                        }
                        // 默认源连续失败进入兜底态：左右键在默认/备用源间切换
                        else if (mainContentState.fallbackArmed) {
                            mainContentState.toggleFallbackSource()
                        } else if (mainContentState.currentIptv.urlList.size > 1) {
                            mainContentState.changeCurrentIptv(
                                iptv = mainContentState.currentIptv,
                                urlIdx = mainContentState.currentIptvUrlIdx - 1,
                            )
                        }
                    },
                    onRepeatLeft = {
                        // 按住不放连续快退（仅回看；直播不受影响）
                        if (videoPlayerState.isCatchup) {
                            videoPlayerState.seekBy(-SP.videoPlayerSeekStepMs)
                        }
                    },
                    onRight = {
                        if (videoPlayerState.isCatchup) {
                            videoPlayerState.seekBy(SP.videoPlayerSeekStepMs)
                        }
                        // 默认源连续失败进入兜底态：左右键在默认/备用源间切换
                        else if (mainContentState.fallbackArmed) {
                            mainContentState.toggleFallbackSource()
                        } else if (mainContentState.currentIptv.urlList.size > 1) {
                            mainContentState.changeCurrentIptv(
                                iptv = mainContentState.currentIptv,
                                urlIdx = mainContentState.currentIptvUrlIdx + 1,
                            )
                        }
                    },
                    onRepeatRight = {
                        // 按住不放连续快进（仅回看；直播不受影响）
                        if (videoPlayerState.isCatchup) {
                            videoPlayerState.seekBy(SP.videoPlayerSeekStepMs)
                        }
                    },
                    onSelect = {
                        // 回看：确认键暂停/恢复；直播仍是弹出频道列表
                        if (videoPlayerState.isCatchup) videoPlayerState.togglePause()
                        else mainContentState.isPanelVisible = true
                    },
                    onLongSelect = { mainContentState.isQuickPanelVisible = true },
                    onSettings = { mainContentState.isQuickPanelVisible = true },
                    onNumber = {
                        if (settingsViewModel.iptvChannelNoSelectEnable) {
                            panelChannelNoSelectState.input(it)
                        }
                    },
                    onLongDown = { mainContentState.isQuickPanelVisible = true },
                )
                .handleLeanbackDragGestures(
                    onSwipeDown = {
                        if (settingsViewModel.iptvChannelChangeFlip) mainContentState.changeCurrentIptvToNext()
                        else mainContentState.changeCurrentIptvToPrev()
                    },
                    onSwipeUp = {
                        if (settingsViewModel.iptvChannelChangeFlip) mainContentState.changeCurrentIptvToPrev()
                        else mainContentState.changeCurrentIptvToNext()
                    },
                    onSwipeRight = {
                        if (mainContentState.currentIptv.urlList.size > 1) {
                            mainContentState.changeCurrentIptv(
                                iptv = mainContentState.currentIptv,
                                urlIdx = mainContentState.currentIptvUrlIdx - 1,
                            )
                        }
                    },
                    onSwipeLeft = {
                        if (mainContentState.currentIptv.urlList.size > 1) {
                            mainContentState.changeCurrentIptv(
                                iptv = mainContentState.currentIptv,
                                urlIdx = mainContentState.currentIptvUrlIdx + 1,
                            )
                        }
                    },
                ),
        )

        CompositionLocalProvider(
            LocalDensity provides Density(
                density = LocalDensity.current.density * settingsViewModel.uiDensityScaleRatio,
                fontScale = LocalDensity.current.fontScale * settingsViewModel.uiFontScaleRatio,
            )
        ) {
            LeanbackVisible({
                !mainContentState.isTempPanelVisible
                        && !mainContentState.isSettingsVisible
                        && !mainContentState.isPanelVisible
                        && !mainContentState.isQuickPanelVisible
                        && panelChannelNoSelectState.channelNo.isEmpty()
            }) {
                LeanbackPanelDateTimeScreen(
                    showModeProvider = { settingsViewModel.uiTimeShowMode }
                )
            }

            LeanbackPanelChannelNoSelectScreen(
                channelNoProvider = { panelChannelNoSelectState.channelNo }
            )

            LeanbackVisible({
                mainContentState.isTempPanelVisible
                        && !mainContentState.isSettingsVisible
                        && !mainContentState.isPanelVisible
                        && !mainContentState.isQuickPanelVisible
                        && panelChannelNoSelectState.channelNo.isEmpty()
            }) {
                LeanbackPanelTempScreen(
                    channelNoProvider = { iptvGroupList.iptvIdx(mainContentState.currentIptv) + 1 },
                    currentIptvProvider = { mainContentState.currentIptv },
                    currentIptvUrlIdxProvider = { mainContentState.currentIptvUrlIdx },
                    currentProgrammesProvider = { epgList.currentProgrammes(mainContentState.currentIptv) },
                    showProgrammeProgressProvider = { settingsViewModel.uiShowEpgProgrammeProgress },
                )
            }

            LeanbackVisible({ !settingsViewModel.uiUseClassicPanelScreen && mainContentState.isPanelVisible }) {
                LeanbackPanelScreen(
                    iptvGroupListProvider = { iptvGroupList },
                    epgListProvider = { epgList },
                    currentIptvProvider = { mainContentState.currentIptv },
                    currentIptvUrlIdxProvider = { mainContentState.currentIptvUrlIdx },
                    videoPlayerMetadataProvider = { videoPlayerState.metadata },
                    showProgrammeProgressProvider = { settingsViewModel.uiShowEpgProgrammeProgress },
                    onIptvSelected = { mainContentState.changeCurrentIptv(it) },
                    onIptvFavoriteToggle = onCurrentIptvFavoriteToggle,
                    favoriteIptvListProvider = { favoriteIptvs.toImmutableList() },
                    onFavoriteIptvSelected = onFavoriteIptvSelected,
                    onFavoriteIptvToggle = onFavoriteIptvToggle,
                    iptvFavoriteListVisibleProvider = { settingsViewModel.iptvChannelFavoriteListVisible },
                    onIptvFavoriteListVisibleChange = {
                        settingsViewModel.iptvChannelFavoriteListVisible = it
                    },
                    onClose = { mainContentState.isPanelVisible = false },
                )
            }

            LeanbackVisible({ settingsViewModel.uiUseClassicPanelScreen && mainContentState.isPanelVisible }) {
                LeanbackClassicPanelScreen(
                    iptvGroupListProvider = { iptvGroupList },
                    epgListProvider = { epgList },
                    iptvSourcesProvider = { iptvSources },
                    currentSourceIdProvider = { currentSourceId },
                    onSwitchSource = switchSource,
                    currentIptvProvider = { mainContentState.currentIptv },
                    showProgrammeProgressProvider = { settingsViewModel.uiShowEpgProgrammeProgress },
                    onIptvSelected = { mainContentState.changeCurrentIptv(it) },
                    onIptvFavoriteToggle = onCurrentIptvFavoriteToggle,
                    favoriteIptvListProvider = { favoriteIptvs.toImmutableList() },
                    onFavoriteIptvSelected = onFavoriteIptvSelected,
                    onFavoriteIptvToggle = onFavoriteIptvToggle,
                    iptvFavoriteListVisibleProvider = { settingsViewModel.iptvChannelFavoriteListVisible },
                    onIptvFavoriteListVisibleChange = {
                        settingsViewModel.iptvChannelFavoriteListVisible = it
                    },
                    onProgrammeSelected = { iptv, programme ->
                        val now = System.currentTimeMillis()
                        when {
                            // 未开播：预约 / 取消预约
                            now < programme.startAt -> {
                                val added = ReservationStore.toggle(
                                    EpgReservation(
                                        channelName = iptv.channelName,
                                        title = programme.title,
                                        startAt = programme.startAt,
                                        endAt = programme.endAt,
                                    )
                                )
                                val time = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
                                    .format(Date(programme.startAt))
                                LeanbackToastState.I.showToast(
                                    if (added) "已预约：${programme.title}（$time）"
                                    else "已取消预约：${programme.title}"
                                )
                                mainContentState.isPanelVisible = false
                            }
                            // 已播完：回看（先探一次上游是否真能给出该时段的流）
                            now >= programme.endAt -> {
                                mainContentState.isPanelVisible = false
                                coroutineScope.launch {
                                    CatchupSupport.ensureLoaded()
                                    val usable = CatchupSupport.isSupported(iptv) &&
                                            CatchupSupport.probe(
                                                iptv,
                                                programme.startAt,
                                                programme.endAt,
                                            )
                                    if (usable) {
                                        mainContentState.playCatchup(
                                            iptv,
                                            programme.startAt,
                                            programme.endAt,
                                        )
                                        LeanbackToastState.I.showToast("回看：${programme.title}")
                                    } else {
                                        // 频道根本不支持回看与探测瞬时失败分开提示，
                                        // 后者稍后重试即可，不该说成"不支持"
                                        LeanbackToastState.I.showToast(
                                            if (CatchupSupport.isSupported(iptv)) "回看探测失败，请稍后重试"
                                            else "当前源暂不支持回看"
                                        )
                                    }
                                }
                            }
                            // 正在播出：切台
                            else -> mainContentState.changeCurrentIptv(iptv)
                        }
                    },
                    onEpgListVisibleChange = {},
                    onPanelWidthFraction = { classicPanelWidthFraction = it },
                    onClose = { mainContentState.isPanelVisible = false },
                    iptvFavoriteEnableProvider = { settingsViewModel.iptvChannelFavoriteEnable }
                )
            }
        }

        // 回看播完：提示一次，控制条保持显示（窗口内按一次返回键直接回直播）
        LaunchedEffect(videoPlayerState.isCatchupEnded) {
            if (videoPlayerState.isCatchupEnded) {
                LeanbackToastState.I.showToast("回看结束，按返回键返回直播")
            }
        }

        // 回看控制条：快进/快退/暂停后弹出，屏幕下方
        LeanbackCatchupControlScreen(
            videoPlayerState = videoPlayerState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        LeanbackVisible({ mainContentState.isQuickPanelVisible && !mainContentState.isSettingsVisible }) {
            LeanbackQuickPanelScreen(
                currentIptvProvider = { mainContentState.currentIptv },
                currentIptvUrlIdxProvider = { mainContentState.currentIptvUrlIdx },
                currentProgrammesProvider = { epgList.currentProgrammes(mainContentState.currentIptv) },
                currentIptvChannelNoProvider = {
                    (iptvGroupList.iptvIdx(mainContentState.currentIptv) + 1).toString()
                        .padStart(2, '0')
                },
                videoPlayerMetadataProvider = { videoPlayerState.metadata },
                videoPlayerAspectRatioProvider = { videoPlayerState.aspectRatio },
                onChangeVideoPlayerAspectRatio = { videoPlayerState.aspectRatio = it },
                onIptvUrlIdxChange = {
                    mainContentState.changeCurrentIptv(
                        iptv = mainContentState.currentIptv,
                        urlIdx = it,
                    )
                },
                onClearCache = {
                    settingsViewModel.iptvPlayableHostList = emptySet()
                    coroutineScope.launch {
                        AppGlobal.cacheDir.deleteRecursively()
                    }
                    LeanbackToastState.I.showToast("缓存已清除，请重启应用")
                },
                onMoreSettings = { mainContentState.isSettingsVisible = true },
                onClose = { mainContentState.isQuickPanelVisible = false },
            )
        }

        LeanbackVisible({ mainContentState.isSettingsVisible }) {
            LeanbackSettingsScreen()
        }

        LeanbackVisible({ settingsViewModel.debugShowFps }) {
            LeanbackMonitorScreen()
        }

        LeanbackUpdateScreen()
    }
}

@Composable
fun LeanbackBackPressHandledArea(
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) = Box(
    modifier = Modifier
        .onPreviewKeyEvent {
            if (it.key == Key.Back && it.type == KeyEventType.KeyUp) {
                onBackPressed()
                true
            } else {
                false
            }
        }
        .then(modifier),
    content = content,
)