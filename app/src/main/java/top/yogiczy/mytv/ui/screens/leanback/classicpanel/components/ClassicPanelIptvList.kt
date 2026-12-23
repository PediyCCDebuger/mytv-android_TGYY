package top.yogiczy.mytv.ui.screens.leanback.classicpanel.components

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.TvLazyListState
import androidx.tv.foundation.lazy.list.itemsIndexed
import androidx.tv.material3.ListItemDefaults
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import top.yogiczy.mytv.data.entities.EpgList
import top.yogiczy.mytv.data.entities.EpgList.Companion.currentProgrammes
import top.yogiczy.mytv.data.entities.EpgProgramme.Companion.progress
import top.yogiczy.mytv.data.entities.EpgProgrammeCurrent
import top.yogiczy.mytv.data.entities.FavoriteIptv
import top.yogiczy.mytv.data.entities.Iptv
import top.yogiczy.mytv.data.entities.IptvGroup
import top.yogiczy.mytv.data.entities.IptvList
import top.yogiczy.mytv.ui.theme.LeanbackTheme
import top.yogiczy.mytv.ui.utils.detectTapAndLongPress
import kotlin.math.max

@Composable
fun LeanbackClassicPanelIptvList(
    modifier: Modifier = Modifier,
    iptvGroupProvider: () -> IptvGroup = { IptvGroup() },
    iptvListProvider: () -> IptvList = { IptvList() },
    epgListProvider: () -> EpgList = { EpgList() },
    initialIptvProvider: () -> Iptv = { Iptv() },
    channelNoProvider: (Iptv) -> Int = { 0 },
    favoriteItemsProvider: () -> ImmutableList<FavoriteIptv> = { persistentListOf() },
    onIptvSelected: (Iptv) -> Unit = {},
    onFavoriteIptvSelected: (FavoriteIptv) -> Unit = {},
    onIptvFavoriteToggle: (Iptv) -> Unit = {},
    onFavoriteIptvToggle: (FavoriteIptv) -> Unit = {},
    onIptvFocused: (Iptv, FocusRequester) -> Unit = { _, _ -> },
    showProgrammeProgressProvider: () -> Boolean = { false },
    isFavoriteListProvider: () -> Boolean = { false },
    onUserAction: () -> Unit = {},
) {
    val isFavoriteList = isFavoriteListProvider()
    val favoriteItems = favoriteItemsProvider()
    val iptvList = iptvListProvider()
    val initialIptv = initialIptvProvider()

    var hasFocused by rememberSaveable { mutableStateOf(!iptvList.contains(initialIptv)) }

    val listState = remember(iptvGroupProvider()) {
        TvLazyListState(
            if (hasFocused) 0
            else max(0, iptvList.indexOf(initialIptv) - 2)
        )
    }

    // 光标位置由列表自己维护。焦点固定在列表容器上，所以移动光标不会触发
    // “焦点项带入视野”的自动滚动，背景列表可以保持不动。
    var selectedIndex by remember(iptvList) {
        mutableStateOf(if (hasFocused) 0 else max(0, iptvList.indexOf(initialIptv)))
    }

    val listFocusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    val longPressHandled = remember { mutableStateOf(false) }
    var listHasFocus by remember { mutableStateOf(false) }

    val density = LocalDensity.current
    // 底部渐隐区高度：光标项必须完整显示在渐隐线之上，
    // 否则即使几何上还在容器内，视觉上也是"被淡出截断"
    val fadeBottomPx = with(density) { 56.dp.toPx() }

    // 面板刚出现时焦点节点可能还没挂到窗口上，请求一次会失败，
    // 这里重试到真正拿到焦点为止，避免按键漏到下层视频界面。
    LaunchedEffect(Unit) {
        repeat(40) {
            if (listHasFocus) return@LaunchedEffect
            runCatching { listFocusRequester.requestFocus() }
            kotlinx.coroutines.delay(50)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .distinctUntilChanged()
            .collect { _ -> onUserAction() }
    }

    LaunchedEffect(iptvList, selectedIndex) {
        iptvList.getOrNull(selectedIndex)?.let { onIptvFocused(it, listFocusRequester) }
    }

    // 当前"完整显示在渐隐线之上"的索引区间；null 表示尚未完成布局。
    // 不能只按视口边界判断：容器底边之内的项仍可能落在渐隐区里被淡出，
    // 光标移进去就是"最后一个频道被遮挡"的观感
    fun cursorVisibleRange(): IntRange? {
        val info = listState.layoutInfo
        val visible = info.visibleItemsInfo
        if (visible.isEmpty()) return null

        val fadeLine = info.viewportSize.height - fadeBottomPx
        var first = -1
        var last = -1
        for (item in visible) {
            val aboveFade = item.offset >= info.viewportStartOffset &&
                    item.offset + item.size <= fadeLine
            if (aboveFade) {
                if (first < 0) first = item.index
                last = item.index
            }
        }

        return if (first >= 0 && last >= first) first..last else null
    }

    // 上翻后复核：若几何偏差使光标项仍压在渐隐线上，微调窗口使其底边贴线
    suspend fun ensureCursorAboveFade(target: Int) {
        val info = listState.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.index == target } ?: run {
            listState.scrollToItem(target)
            return
        }
        val fadeLine = info.viewportSize.height - fadeBottomPx
        val desiredTop = fadeLine - item.size
        if (item.offset + item.size > fadeLine && desiredTop > 0f) {
            listState.scrollToItem(target, scrollOffset = -desiredTop.toInt())
        }
    }

    /**
     * 上下键选台：
     * - 目标频道仍在渐隐线之上可见范围内：只移动光标，背景列表保持不动；
     * - 目标频道移出可见范围：整屏刷新一次，下移时目标频道落在窗口顶部，
     *   上移时目标频道落在渐隐线之上窗口的底部。
     */
    fun moveCursor(delta: Int) {
        if (iptvList.isEmpty()) return

        val target = selectedIndex + delta
        if (target !in iptvList.indices) return

        val range = cursorVisibleRange()
        if (range == null || target in range) {
            selectedIndex = target
            return
        }

        selectedIndex = target
        coroutineScope.launch {
            if (delta > 0) {
                // 下翻：光标项置于窗口顶部，必然完整可见
                listState.scrollToItem(target)
            } else {
                // 上翻：光标项置于渐隐线之上窗口的底部，保留上方频道上下文
                val pageSize = (cursorVisibleRange()
                    ?.let { it.last - it.first + 1 })?.coerceAtLeast(1) ?: 1
                listState.scrollToItem(max(0, target - pageSize + 1))
                ensureCursorAboveFade(target)
            }
        }
    }

    fun handleKeyEvent(event: androidx.compose.ui.input.key.KeyEvent): Boolean {
        val native = event.nativeKeyEvent

        return when (native.keyCode) {
            AndroidKeyEvent.KEYCODE_DPAD_UP,
            AndroidKeyEvent.KEYCODE_CHANNEL_UP -> {
                if (event.type == KeyEventType.KeyDown) {
                    onUserAction()
                    moveCursor(-1)
                }
                true
            }

            AndroidKeyEvent.KEYCODE_DPAD_DOWN,
            AndroidKeyEvent.KEYCODE_CHANNEL_DOWN -> {
                if (event.type == KeyEventType.KeyDown) {
                    onUserAction()
                    moveCursor(1)
                }
                true
            }

            AndroidKeyEvent.KEYCODE_DPAD_CENTER,
            AndroidKeyEvent.KEYCODE_ENTER,
            AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> when {
                native.action == AndroidKeyEvent.ACTION_DOWN && native.repeatCount == 0 -> true

                native.action == AndroidKeyEvent.ACTION_DOWN && native.repeatCount == 1 -> {
                    longPressHandled.value = true
                    onUserAction()
                    val fav = favoriteItems.getOrNull(selectedIndex)
                    if (isFavoriteList && fav != null) onFavoriteIptvToggle(fav)
                    else iptvList.getOrNull(selectedIndex)?.let { onIptvFavoriteToggle(it) }
                    true
                }

                native.action == AndroidKeyEvent.ACTION_UP -> {
                    if (!longPressHandled.value) {
                        onUserAction()
                        val fav = favoriteItems.getOrNull(selectedIndex)
                        if (isFavoriteList && fav != null) onFavoriteIptvSelected(fav)
                        else iptvList.getOrNull(selectedIndex)?.let { onIptvSelected(it) }
                    }
                    longPressHandled.value = false
                    true
                }

                else -> true
            }

            else -> false
        }
    }

    TvLazyColumn(
        state = listState,
        // 底部内边距与渐隐区等高：翻到列表末尾时最后一个频道停在渐隐区之上，
        // 与节目单列表保持一致，避免最后一项被淡出遮挡
        contentPadding = PaddingValues(top = 8.dp, bottom = 64.dp, start = 8.dp, end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .focusRequester(listFocusRequester)
            .onFocusChanged {
                listHasFocus = it.isFocused
                if (it.isFocused) hasFocused = true
            }
            .focusable()
            .onPreviewKeyEvent { handleKeyEvent(it) }
            .fillMaxHeight()
            .width(220.dp)
            // 视口底部总会有半露的下一项，直接裁切会让文字只剩一排笔画（像撒了粉）。
            // 这里用 DstIn 做底部渐隐，半露内容柔和淡出到画面里。
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                val h = size.height
                if (h > 0f) {
                    val fade = 56.dp.toPx().coerceAtMost(h)
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Black,
                            ((h - fade) / h).coerceIn(0.001f, 0.999f) to Color.Black,
                            1f to Color.Transparent,
                        ),
                        blendMode = BlendMode.DstIn,
                    )
                }
            }
            .background(MaterialTheme.colorScheme.background.copy(0.8f)),
    ) {
        itemsIndexed(
            iptvList,
            key = { index, iptv ->
                if (isFavoriteList) "fav_$index"
                else iptv.urlList.firstOrNull() ?: iptv.channelName
            },
        ) { index, iptv ->
            val favoriteItem = favoriteItems.getOrNull(index)
            LeanbackClassicPanelIptvItem(
                iptvProvider = { iptv },
                channelNoProvider = {
                    if (isFavoriteList && favoriteItem != null) favoriteItem.channelNo
                    else channelNoProvider(iptv)
                },
                // 收藏项标注所属直播源，多个源收藏同名频道时可直接区分
                sourceLabelProvider = {
                    if (isFavoriteList && favoriteItem != null) favoriteItem.sourceName else ""
                },
                epgProgrammeCurrentProvider = { epgListProvider().currentProgrammes(iptv) },
                isSelectedProvider = { index == selectedIndex },
                // 焦点在节目单那一侧时，这里的高亮要弱化，避免两处白底分不清焦点在哪
                isListFocusedProvider = { listHasFocus },
                showProgrammeProgressProvider = showProgrammeProgressProvider,
                // 鼠标点击选台：先落光标再切台，键盘与鼠标共用同一套选中状态
                onClick = {
                    onUserAction()
                    selectedIndex = index
                    if (isFavoriteList && favoriteItem != null)
                        onFavoriteIptvSelected(favoriteItem)
                    else
                        onIptvSelected(iptv)
                },
                // 触屏/鼠标左键长按收藏（与遥控器长按确认键等价）
                onLongClick = {
                    onUserAction()
                    selectedIndex = index
                    if (isFavoriteList && favoriteItem != null)
                        onFavoriteIptvToggle(favoriteItem)
                    else
                        onIptvFavoriteToggle(iptv)
                },
            )
        }
    }
}

@Composable
private fun LeanbackClassicPanelIptvItem(
    modifier: Modifier = Modifier,
    iptvProvider: () -> Iptv = { Iptv() },
    channelNoProvider: () -> Int = { 0 },
    sourceLabelProvider: () -> String = { "" },
    epgProgrammeCurrentProvider: () -> EpgProgrammeCurrent? = { null },
    isSelectedProvider: () -> Boolean = { false },
    isListFocusedProvider: () -> Boolean = { true },
    showProgrammeProgressProvider: () -> Boolean = { false },
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
) {
    val iptv = iptvProvider()
    val channelNo = channelNoProvider()
    val sourceLabel = sourceLabelProvider()
    val isSelected = isSelectedProvider()
    val listFocused = isListFocusedProvider()
    // 点击/长按回调随重组变化（索引会变），用最新引用，避免手势协程里拿到旧闭包
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLongClick by rememberUpdatedState(onLongClick)
    // 用“分钟桶”作为记忆键：避免每次重组都扫描 EPG（解决打开/滚动卡顿），
    // 同时每分钟刷新一次“正在播放”，兼顾流畅与实时
    val minuteBucket = System.currentTimeMillis() / 60_000L
    val currentProgramme = remember(iptv, minuteBucket) {
        epgProgrammeCurrentProvider()?.now
    }

    // 选中项在「本列表没有焦点」时只保留一层淡底，白底实心留给当前真正操作的一侧
    val selectedContainerColor = if (isSelected && !listFocused)
        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.22f)
    else MaterialTheme.colorScheme.onBackground

    CompositionLocalProvider(
        LocalContentColor provides if (isSelected && listFocused) MaterialTheme.colorScheme.background
        else MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = Modifier
                .clip(ListItemDefaults.shape().shape)
                // 点击选台 / 长按收藏由这一层在 Initial 阶段统一接管，
                // 不受列表项内部点击实现（以及 canFocus=false）影响；
                // 触屏、鼠标左键长按均等价遥控器长按确认键。
                .detectTapAndLongPress(
                    onTap = { currentOnClick() },
                    onLongPress = { currentOnLongClick() },
                ),
        ) {
            androidx.tv.material3.ListItem(
                modifier = modifier
                    .height(64.dp)
                    // 列表项不再自己持有焦点：光标由容器统一维护，避免自动滚动
                    .focusProperties { canFocus = false },
                colors = ListItemDefaults.colors(
                    focusedContainerColor = selectedContainerColor,
                    selectedContainerColor = selectedContainerColor,
                ),
                selected = isSelected,
                // 点击由外层 pointerInput 在 Initial 阶段接管，这里保持空实现，避免一次点击走两条路径
                onClick = { },
                headlineContent = {
                    Text(
                        text = if (channelNo > 0)
                            String.format("%02d  %s", channelNo, iptv.name)
                        else iptv.name,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                trailingContent = {
                    if (sourceLabel.isNotBlank()) {
                        Text(
                            text = sourceLabel,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            modifier = Modifier.alpha(0.75f),
                        )
                    }
                },
                supportingContent = {
                    // 节目单往往比列表宽度长，被截断后看不全。
                    // 只让「当前光标所在的频道」滚动：一次只读一条，不会满屏乱动；
                    // 滚到末尾会停留一会儿，此时最后几个字完整可见。
                    LeanbackMarqueeText(
                        text = currentProgramme?.title ?: "无节目",
                        style = MaterialTheme.typography.labelMedium,
                        enabled = isSelected,
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(0.8f),
                    )
                },
            )

            if (showProgrammeProgressProvider() && currentProgramme != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(currentProgramme.progress())
                        .height(3.dp)
                        .background(
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                        ),
                )
            }
        }
    }
}

@Preview
@Composable
private fun LeanbackClassicPanelIptvListPreview() {
    LeanbackTheme {
        LeanbackClassicPanelIptvList(
            modifier = Modifier.padding(20.dp),
            iptvListProvider = { IptvList.EXAMPLE },
        )
    }
}
