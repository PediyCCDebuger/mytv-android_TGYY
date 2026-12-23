package top.yogiczy.mytv.ui.screens.leanback.classicpanel

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import top.yogiczy.mytv.data.entities.Epg
import top.yogiczy.mytv.data.entities.EpgList
import top.yogiczy.mytv.data.entities.EpgList.Companion.firstForIptv
import top.yogiczy.mytv.data.entities.EpgProgramme
import top.yogiczy.mytv.data.entities.EpgProgrammeList
import top.yogiczy.mytv.data.entities.FavoriteIptv
import top.yogiczy.mytv.data.entities.Iptv
import top.yogiczy.mytv.data.entities.IptvGroup
import top.yogiczy.mytv.data.entities.IptvGroupList
import top.yogiczy.mytv.data.entities.IptvGroupList.Companion.iptvGroupIdx
import top.yogiczy.mytv.data.entities.IptvGroupList.Companion.iptvList
import top.yogiczy.mytv.data.entities.IptvList
import top.yogiczy.mytv.data.entities.IptvSourceEntry
import top.yogiczy.mytv.data.utils.Constants
import top.yogiczy.mytv.ui.rememberLeanbackChildPadding
import top.yogiczy.mytv.ui.screens.leanback.classicpanel.components.LeanbackClassicPanelEpgList
import top.yogiczy.mytv.ui.screens.leanback.classicpanel.components.LeanbackClassicPanelIptvGroupList
import top.yogiczy.mytv.ui.screens.leanback.classicpanel.components.LeanbackClassicPanelSourceList
import top.yogiczy.mytv.ui.screens.leanback.classicpanel.components.LeanbackClassicPanelIptvList
import top.yogiczy.mytv.ui.screens.leanback.components.LeanbackVisible
import top.yogiczy.mytv.ui.screens.leanback.panel.PanelAutoCloseState
import top.yogiczy.mytv.ui.screens.leanback.panel.rememberPanelAutoCloseState
import top.yogiczy.mytv.ui.theme.LeanbackTheme
import top.yogiczy.mytv.ui.utils.ReservationStore
import top.yogiczy.mytv.ui.utils.handleLeanbackKeyEvents
import kotlin.math.max

@Composable
fun LeanbackClassicPanelScreen(
    modifier: Modifier = Modifier,
    iptvGroupListProvider: () -> IptvGroupList = { IptvGroupList() },
    epgListProvider: () -> EpgList = { EpgList() },
    iptvSourcesProvider: () -> List<IptvSourceEntry> = { emptyList() },
    currentSourceIdProvider: () -> String = { "" },
    onSwitchSource: (String) -> Unit = {},
    currentIptvProvider: () -> Iptv = { Iptv() },
    showProgrammeProgressProvider: () -> Boolean = { false },
    onIptvSelected: (Iptv) -> Unit = {},
    iptvFavoriteEnableProvider: () -> Boolean = { true },
    favoriteIptvListProvider: () -> ImmutableList<FavoriteIptv> = { persistentListOf() },
    iptvFavoriteListVisibleProvider: () -> Boolean = { false },
    onIptvFavoriteListVisibleChange: (Boolean) -> Unit = {},
    onFavoriteIptvSelected: (FavoriteIptv) -> Unit = {},
    onIptvFavoriteToggle: (Iptv) -> Unit = {},
    onFavoriteIptvToggle: (FavoriteIptv) -> Unit = {},
    onProgrammeSelected: (Iptv, EpgProgramme) -> Unit = { _, _ -> },
    onEpgListVisibleChange: (Boolean) -> Unit = {},
    /** 面板实际占屏宽比例（含节目单），供网页源按真实宽度裁剪，避免硬编码留下黑块 */
    onPanelWidthFraction: (Float) -> Unit = {},
    onClose: () -> Unit = {},
    autoCloseState: PanelAutoCloseState = rememberPanelAutoCloseState(
        timeout = Constants.UI_SCREEN_AUTO_CLOSE_DELAY,
        onTimeout = onClose,
    ),
) {
    LaunchedEffect(Unit) {
        autoCloseState.active()
    }

    LeanbackClassicPanelScreenWrapper(
        modifier = modifier,
        onClose = onClose,
    ) {
        LeanbackClassicPanelScreenContent(
            iptvGroupListProvider = iptvGroupListProvider,
            epgListProvider = epgListProvider,
            iptvSourcesProvider = iptvSourcesProvider,
            currentSourceIdProvider = currentSourceIdProvider,
            onSwitchSource = onSwitchSource,
            currentIptvProvider = currentIptvProvider,
            showProgrammeProgressProvider = showProgrammeProgressProvider,
            onIptvSelected = onIptvSelected,
            iptvFavoriteEnableProvider = iptvFavoriteEnableProvider,
            favoriteIptvListProvider = favoriteIptvListProvider,
            iptvFavoriteListVisibleProvider = iptvFavoriteListVisibleProvider,
            onIptvFavoriteListVisibleChange = onIptvFavoriteListVisibleChange,
            onFavoriteIptvSelected = onFavoriteIptvSelected,
            onIptvFavoriteToggle = onIptvFavoriteToggle,
            onFavoriteIptvToggle = onFavoriteIptvToggle,
            onProgrammeSelected = onProgrammeSelected,
            onEpgListVisibleChange = onEpgListVisibleChange,
            onPanelWidthFraction = onPanelWidthFraction,
            onUserAction = { autoCloseState.active() },
        )
    }
}

@Composable
private fun LeanbackClassicPanelScreenWrapper(
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val childPadding = rememberLeanbackChildPadding()
    // 面板实际占据的区域：点它之外才关闭面板
    var panelBounds by remember { mutableStateOf(Rect.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            // 原来在内层再盖一层 detectTapGestures 把点击「吃掉」，避免点面板空白误关闭。
            // 但那一层会把子内容（频道项）的点击一起吞掉——列表项不再持有焦点后尤其明显，
            // 表现为鼠标点频道没反应。改为按坐标判断：只有点在面板之外才关闭。
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (!panelBounds.contains(offset)) onClose()
                }
            }
    ) {
        Box(
            modifier = Modifier
                .onGloballyPositioned { panelBounds = it.boundsInParent() }
                .padding(
                    top = childPadding.top,
                    start = childPadding.start,
                    bottom = childPadding.bottom,
                    end = childPadding.end,
                )
                .clip(MaterialTheme.shapes.small),
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LeanbackClassicPanelScreenContent(
    modifier: Modifier = Modifier,
    iptvGroupListProvider: () -> IptvGroupList = { IptvGroupList() },
    epgListProvider: () -> EpgList = { EpgList() },
    iptvSourcesProvider: () -> List<IptvSourceEntry> = { emptyList() },
    currentSourceIdProvider: () -> String = { "" },
    onSwitchSource: (String) -> Unit = {},
    currentIptvProvider: () -> Iptv = { Iptv() },
    showProgrammeProgressProvider: () -> Boolean = { false },
    onIptvSelected: (Iptv) -> Unit = {},
    iptvFavoriteEnableProvider: () -> Boolean = { true },
    favoriteIptvListProvider: () -> ImmutableList<FavoriteIptv> = { persistentListOf() },
    iptvFavoriteListVisibleProvider: () -> Boolean = { false },
    onIptvFavoriteListVisibleChange: (Boolean) -> Unit = {},
    onFavoriteIptvSelected: (FavoriteIptv) -> Unit = {},
    onIptvFavoriteToggle: (Iptv) -> Unit = {},
    onFavoriteIptvToggle: (FavoriteIptv) -> Unit = {},
    onProgrammeSelected: (Iptv, EpgProgramme) -> Unit = { _, _ -> },
    onEpgListVisibleChange: (Boolean) -> Unit = {},
    onPanelWidthFraction: (Float) -> Unit = {},
    onUserAction: () -> Unit = {},
) {
    val iptvGroupList = iptvGroupListProvider()

    var focusedIptvGroup by remember {
        mutableStateOf(
            if (iptvFavoriteListVisibleProvider())
                LeanbackClassicPanelScreenFavoriteIptvGroup
            else
                iptvGroupList[max(0, iptvGroupList.iptvGroupIdx(currentIptvProvider()))]
        )
    }

    var focusedIptv by remember { mutableStateOf(currentIptvProvider()) }
    var focusedIptvFocusRequester by remember { mutableStateOf(FocusRequester.Default) }

    // 全局频道编号（扁平总列表序号），与“数字选台”(iptvGroupList.iptvList[N-1]) 保持一致，
    // 这样列表里显示的数字即为遥控器数字键可直达的频道号
    // 必须随当前源频道列表重算：此前 remember 无 key，切源后仍缓存旧源的
    // 「频道→序号」映射，新源频道（含收藏列表中的频道）查不到编号，序号全部消失
    val channelNoMap = remember(iptvGroupList) {
        iptvGroupList.iptvList.mapIndexed { index, iptv -> iptv to (index + 1) }.toMap()
    }

    var epgListVisible by remember { mutableStateOf(false) }
    LaunchedEffect(epgListVisible) {
        onEpgListVisibleChange(epgListVisible)
    }

    val sourceListFocusRequester = remember { FocusRequester() }
    val groupListFocusRequester = remember { FocusRequester() }
    val sources = iptvSourcesProvider()
    val hasSourceSelector = sources.size > 1
    // 在左侧切换直播源后，分组默认定位到新源的第一个真实分类（而不是“我的收藏”）
    var sourceJustSwitched by remember { mutableStateOf(false) }
    LaunchedEffect(iptvGroupList) {
        if (sourceJustSwitched) sourceJustSwitched = false
    }

    // 测量面板真实占屏宽度（含节目单展开后的宽度），用于网页源精确裁剪：
    // 之前硬编码 0.5/0.72 与实际面板宽度不符，节目单展开后裁剪线落在面板右侧
    // 却没贴住面板边缘，中间露出一条黑带。这里改为按实测宽度计算裁剪比例。
    val density = LocalDensity.current
    val config = LocalConfiguration.current
    DisposableEffect(Unit) { onDispose { onPanelWidthFraction(0f) } }
    Row(
        modifier = modifier.onGloballyPositioned { coords ->
            val screenWidthPx = with(density) { config.screenWidthDp.dp.toPx() }
            // boundsInParent 的右边缘已含面板左侧 childPadding 偏移
            val rightPx = coords.boundsInParent().right
            if (screenWidthPx > 0f) {
                onPanelWidthFraction((rightPx / screenWidthPx).coerceIn(0f, 1f))
            }
        }
    ) {
        // 多个直播源时，最左侧显示源选择栏：遥控左键 / 鼠标可切换，
        // 右侧频道列表随之变化；节目单全源共用。
        if (hasSourceSelector) {
            LeanbackClassicPanelSourceList(
                sourcesProvider = { sources },
                currentSourceIdProvider = currentSourceIdProvider,
                exitFocusRequesterProvider = { groupListFocusRequester },
                exitRightFocusRequesterProvider = { groupListFocusRequester },
                onSourceSelected = { id ->
                    if (id != currentSourceIdProvider()) {
                        sourceJustSwitched = true
                        onIptvFavoriteListVisibleChange(false)
                        onSwitchSource(id)
                    }
                },
                onUserAction = onUserAction,
                modifier = Modifier.focusRequester(sourceListFocusRequester),
            )
        }

        LeanbackClassicPanelIptvGroupList(
            modifier = Modifier.focusRequester(groupListFocusRequester),
            sourceListExitFocusRequesterProvider = { if (hasSourceSelector) sourceListFocusRequester else FocusRequester.Default },
            iptvGroupListProvider = {
                if (iptvFavoriteEnableProvider())
                    IptvGroupList(listOf(LeanbackClassicPanelScreenFavoriteIptvGroup) + iptvGroupList)
                else
                    iptvGroupList
            },
            initialIptvGroupProvider = {
                if (sourceJustSwitched)
                    iptvGroupList.firstOrNull() ?: IptvGroup()
                else if (iptvFavoriteListVisibleProvider())
                    LeanbackClassicPanelScreenFavoriteIptvGroup
                else
                    iptvGroupList.find { it.iptvList.contains(currentIptvProvider()) }
                        ?: iptvGroupList.firstOrNull() ?: IptvGroup()
            },
            onIptvGroupFocused = {
                focusedIptvGroup = it
                onIptvFavoriteListVisibleChange(it == LeanbackClassicPanelScreenFavoriteIptvGroup)
            },
            exitFocusRequesterProvider = { focusedIptvFocusRequester },
            onUserAction = onUserAction,
        )

        LeanbackClassicPanelIptvList(
            modifier = Modifier
                .handleLeanbackKeyEvents(
                    onRight = { epgListVisible = true },
                    onLeft = { epgListVisible = false }
                )
                .focusProperties {
                    exit = {
                        if (epgListVisible && it == FocusDirection.Left) {
                            epgListVisible = false
                            FocusRequester.Cancel
                        } else if (it == FocusDirection.Left) {
                            // 左键退回频道分组列表
                            groupListFocusRequester
                        } else {
                            FocusRequester.Default
                        }
                    }
                },
            iptvGroupProvider = { focusedIptvGroup },
            iptvListProvider = {
                if (focusedIptvGroup == LeanbackClassicPanelScreenFavoriteIptvGroup)
                    IptvList(favoriteIptvListProvider().map { it.iptv })
                else
                    focusedIptvGroup.iptvList
            },
            epgListProvider = epgListProvider,
            initialIptvProvider = currentIptvProvider,
            channelNoProvider = { channelNoMap[it] ?: 0 },
            favoriteItemsProvider = favoriteIptvListProvider,
            onIptvSelected = onIptvSelected,
            onFavoriteIptvSelected = onFavoriteIptvSelected,
            onIptvFavoriteToggle = onIptvFavoriteToggle,
            onFavoriteIptvToggle = onFavoriteIptvToggle,
            onIptvFocused = { iptv, focusRequester ->
                focusedIptv = iptv
                focusedIptvFocusRequester = focusRequester
            },
            showProgrammeProgressProvider = showProgrammeProgressProvider,
            onUserAction = onUserAction,
            isFavoriteListProvider = { focusedIptvGroup == LeanbackClassicPanelScreenFavoriteIptvGroup },
        )

        LeanbackVisible({ epgListVisible }) {
            LeanbackClassicPanelEpgList(
                epgProvider = { epgListProvider().firstForIptv(focusedIptv) ?: Epg() },
                exitFocusRequesterProvider = { focusedIptvFocusRequester },
                onProgrammeAction = { programme ->
                    onProgrammeSelected(focusedIptv, programme)
                },
                isReservedProvider = { programme ->
                    ReservationStore.isReserved(focusedIptv.channelName, programme.startAt)
                },
                // 左键退回频道列表：连同面板一起收起
                onExitLeft = {
                    epgListVisible = false
                    runCatching { focusedIptvFocusRequester.requestFocus() }
                },
                onUserAction = onUserAction,
            )
        }
        LeanbackVisible({ !epgListVisible }) {
            LeanbackClassicPanelVerticalTip(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background.copy(0.7f))
                    .padding(horizontal = 4.dp),
                text = "向右查看节目单",
                onTap = { epgListVisible = true },
            )
        }
    }
}

@Composable
private fun LeanbackClassicPanelVerticalTip(
    modifier: Modifier = Modifier,
    text: String,
    onTap: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onTap() })
            },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        text.map {
            Text(text = it.toString(), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Preview(device = "id:Android TV (720p)")
@Composable
private fun LeanbackClassicPanelScreenPreview() {
    LeanbackTheme {
        LeanbackClassicPanelScreen(
            iptvGroupListProvider = { IptvGroupList.EXAMPLE },
            epgListProvider = {
                EpgList(IptvGroupList.EXAMPLE.iptvList.map {
                    Epg(
                        channel = it.channelName,
                        programmes = EpgProgrammeList(List(5) { idx ->
                            EpgProgramme(
                                startAt = System.currentTimeMillis() + idx * 60 * 60 * 1000L,
                                endAt = System.currentTimeMillis() + (idx + 1) * 60 * 60 * 1000L,
                                title = "${it.channelName}节目${idx + 1}",
                            )
                        })
                    )
                })
            },
        )
    }
}

val LeanbackClassicPanelScreenFavoriteIptvGroup = IptvGroup(name = "我的收藏")