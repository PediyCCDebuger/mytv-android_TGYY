package top.yogiczy.mytv.ui.screens.leanback.classicpanel.components

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusDirection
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
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.foundation.ExperimentalTvFoundationApi
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.TvLazyListState
import androidx.tv.foundation.lazy.list.items
import androidx.tv.foundation.lazy.list.itemsIndexed
import androidx.tv.material3.ListItemDefaults
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yogiczy.mytv.data.entities.Epg
import top.yogiczy.mytv.data.entities.EpgProgramme
import top.yogiczy.mytv.data.entities.EpgProgramme.Companion.isLive
import top.yogiczy.mytv.data.entities.EpgProgrammeList
import top.yogiczy.mytv.ui.theme.LeanbackTheme
import top.yogiczy.mytv.ui.utils.handleLeanbackKeyEvents
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.max

/**
 * 节目单面板。
 *
 * 交互与频道列表保持一致：焦点固定在列表容器上，屏内上下移动只移动光标，
 * 越界才整页刷新；确认键对光标所在节目执行操作（直播 / 回看 / 预约）。
 */
@OptIn(ExperimentalComposeUiApi::class, ExperimentalTvFoundationApi::class)
@Composable
fun LeanbackClassicPanelEpgList(
    modifier: Modifier = Modifier,
    epgProvider: () -> Epg? = { Epg() },
    exitFocusRequesterProvider: () -> FocusRequester = { FocusRequester.Default },
    onProgrammeAction: (EpgProgramme) -> Unit = {},
    isReservedProvider: (EpgProgramme) -> Boolean = { false },
    onExitLeft: () -> Unit = {},
    onUserAction: () -> Unit = {},
) {
    val dateFormat = SimpleDateFormat("E MM-dd", Locale.getDefault())
    val epg = epgProvider()

    if (epg != null && epg.programmes.isNotEmpty()) {
        val programmesGroup = remember(epg) {
            epg.programmes.groupBy { dateFormat.format(it.startAt) }
        }
        var currentDay by remember(programmesGroup) {
            mutableStateOf(dateFormat.format(System.currentTimeMillis()))
        }
        val programmes = remember(currentDay, programmesGroup) {
            programmesGroup.getOrElse(currentDay) { emptyList() }
        }

        val initialIndex = remember(programmes) {
            max(0, programmes.indexOfFirst { it.isLive() })
        }
        val listState = remember(programmes) {
            TvLazyListState(max(0, initialIndex - 2))
        }
        var selectedIndex by remember(programmes) { mutableIntStateOf(initialIndex) }

        val daysListState = remember(programmesGroup) {
            TvLazyListState(max(0, programmesGroup.keys.indexOf(currentDay) - 2))
        }

        val listFocusRequester = remember { FocusRequester() }
        val coroutineScope = rememberCoroutineScope()
        var listHasFocus by remember { mutableStateOf(false) }

        val density = LocalDensity.current
        // 底部渐隐区高度：光标项必须完整显示在渐隐线之上，
        // 否则即使几何上还在容器内，视觉上也是"被淡出截断"
        val fadeBottomPx = with(density) { 56.dp.toPx() }

        // 面板刚显示时焦点节点可能还没挂到窗口上，重试到真正拿到焦点为止
        LaunchedEffect(Unit) {
            repeat(40) {
                if (listHasFocus) return@LaunchedEffect
                runCatching { listFocusRequester.requestFocus() }
                delay(50)
            }
        }

        // 当前"完整显示在渐隐线之上"的索引区间；null 表示尚未完成布局。
        // 不能只按视口边界判断：容器底边之内的项仍可能落在渐隐区里被淡出，
        // 光标移进去就是"最后一项被遮挡"的观感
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
         * 上下键移动光标：屏内只移光标，越界整页刷新。
         * 下移翻页后光标项落在窗口顶部；上移翻页后落在渐隐线之上窗口的底部。
         */
        fun moveCursor(delta: Int) {
            if (programmes.isEmpty()) return

            val target = selectedIndex + delta
            if (target !in programmes.indices) return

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
                    // 上翻：光标项置于渐隐线之上窗口的底部，保留上方节目上下文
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
                AndroidKeyEvent.KEYCODE_NUMPAD_ENTER -> {
                    if (native.action == AndroidKeyEvent.ACTION_UP) {
                        onUserAction()
                        programmes.getOrNull(selectedIndex)?.let(onProgrammeAction)
                    }
                    true
                }

                AndroidKeyEvent.KEYCODE_DPAD_LEFT -> {
                    if (event.type == KeyEventType.KeyDown) {
                        onUserAction()
                        onExitLeft()
                    }
                    true
                }

                else -> false
            }
        }

        Row {
            TvLazyColumn(
                state = listState,
                // 底部内边距与渐隐区等高：滚动到列表末尾时，最后一个节目
                // 停在渐隐区之上而不是被淡出遮挡（各日节目高度不同，此前
                // 部分日期的最后一项会正好落进渐隐区）
                contentPadding = PaddingValues(top = 8.dp, bottom = 64.dp, start = 12.dp, end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = modifier
                    .focusRequester(listFocusRequester)
                    .onFocusChanged { listHasFocus = it.isFocused }
                    .focusable()
                    .onPreviewKeyEvent { handleKeyEvent(it) }
                    .fillMaxHeight()
                    .width(240.dp)
                    // 视口底部会露出下一项的半截文字，直接裁切只剩半排笔画。
                    // 与频道列表保持一致：56dp 底部渐隐，半露项连同列表底色柔和淡出。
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
                    .background(MaterialTheme.colorScheme.background.copy(0.7f))
                    .focusProperties {
                        exit = {
                            if (it == FocusDirection.Left) exitFocusRequesterProvider()
                            else FocusRequester.Default
                        }
                    },
            ) {
                itemsIndexed(programmes) { index, programme ->
                    LeanbackClassicPanelEpgItem(
                        programmeProvider = { programme },
                        isSelectedProvider = { index == selectedIndex },
                        // 焦点在频道列表那一侧时弱化高亮，避免两处白底分不清焦点
                        isListFocusedProvider = { listHasFocus },
                        isReservedProvider = { isReservedProvider(programme) },
                        // 滚动前的等待时间与频道列表一致（只有光标项滚动，不需要错开）
                        marqueeStartHoldMillis = 900L,
                        onClick = {
                            onUserAction()
                            selectedIndex = index
                            onProgrammeAction(programme)
                        },
                    )
                }
            }

            if (programmesGroup.size > 1) {
                TvLazyColumn(
                    state = daysListState,
                    contentPadding = PaddingValues(vertical = 8.dp, horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = modifier
                        .fillMaxHeight()
                        .width(100.dp)
                        .background(MaterialTheme.colorScheme.background.copy(0.7f))
                ) {

                    items(programmesGroup.keys.toList()) {
                        LeanbackClassicPanelEpgDayItem(
                            dayProvider = { it },
                            currentDayProvider = { currentDay },
                            onChangeCurrentDay = { currentDay = it },
                        )
                    }
                }
            }
        }
    } else {
        // 没有节目数据时也要绘制一个可聚焦的占位面板：
        // 之前整个区域空白且没有可聚焦节点，焦点会悬空，右键打开节目单后
        // 按键漏到下层播放界面，看起来像“面板退出/回到播放”。
        LeanbackClassicPanelEpgEmpty(
            exitFocusRequesterProvider = exitFocusRequesterProvider,
            onExitLeft = onExitLeft,
            onUserAction = onUserAction,
            modifier = modifier,
        )
    }
}

@Composable
private fun LeanbackClassicPanelEpgEmpty(
    modifier: Modifier = Modifier,
    exitFocusRequesterProvider: () -> FocusRequester = { FocusRequester.Default },
    onExitLeft: () -> Unit = {},
    onUserAction: () -> Unit = {},
) {
    val focusRequester = remember { FocusRequester() }
    var hasFocus by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        repeat(40) {
            if (hasFocus) return@LaunchedEffect
            runCatching { focusRequester.requestFocus() }
            delay(50)
        }
    }

    Box(
        modifier = modifier
            .focusRequester(focusRequester)
            .onFocusChanged { hasFocus = it.isFocused }
            .focusable()
            .onPreviewKeyEvent { event ->
                when (event.nativeKeyEvent.keyCode) {
                    AndroidKeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (event.type == KeyEventType.KeyDown) {
                            onUserAction()
                            onExitLeft()
                        }
                        true
                    }
                    else -> false
                }
            }
            .fillMaxHeight()
            .width(240.dp)
            .background(MaterialTheme.colorScheme.background.copy(0.7f)),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        ) {
            Text(
                text = "暂无节目数据",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LeanbackClassicPanelEpgItem(
    modifier: Modifier = Modifier,
    programmeProvider: () -> EpgProgramme = { EpgProgramme() },
    isSelectedProvider: () -> Boolean = { false },
    isListFocusedProvider: () -> Boolean = { true },
    isReservedProvider: () -> Boolean = { false },
    marqueeStartHoldMillis: Long = 900L,
    onClick: () -> Unit = {},
) {
    val programme = programmeProvider()
    val isSelected = isSelectedProvider()
    val listFocused = isListFocusedProvider()
    val isReserved = isReservedProvider()
    val isLive = programme.isLive()
    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    // 点击回调随重组变化（索引会变），用最新引用，避免手势协程里拿到旧闭包
    val currentOnClick by rememberUpdatedState(onClick)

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
                // 正在播出的节目给一层浅底，便于和普通条目区分（光标选中时用白底）
                .background(
                    if (!isSelected && isLive) MaterialTheme.colorScheme.surfaceVariant.copy(0.45f)
                    else Color.Transparent
                )
                // 点击由这一层统一接管：Initial 阶段拿事件，不受列表项 canFocus=false 影响
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(
                            requireUnconsumed = false,
                            pass = PointerEventPass.Initial,
                        )
                        val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                        if (up != null) {
                            up.consume()
                            currentOnClick()
                        }
                    }
                },
        ) {
            androidx.tv.material3.ListItem(
                modifier = modifier
                    // 光标由容器统一维护，列表项不再自己持有焦点
                    .focusProperties { canFocus = false },
                colors = ListItemDefaults.colors(
                    focusedContainerColor = selectedContainerColor,
                    selectedContainerColor = selectedContainerColor,
                ),
                selected = isSelected,
                onClick = { },
                headlineContent = {
                    // 放得下的条目保持静止；放不下的长标题全部自动滚动，
                    // 否则非光标条目的超长节目名永远看不全。
                    LeanbackMarqueeText(
                        text = programme.title,
                        enabled = true,
                        startHoldMillis = marqueeStartHoldMillis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                overlineContent = {
                    val start = timeFormat.format(programme.startAt)
                    val end = timeFormat.format(programme.endAt)
                    Text(
                        text = "$start  ~  $end",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.alpha(0.8f),
                    )
                },
                trailingContent = {
                    when {
                        isReserved -> Icon(Icons.Default.Notifications, contentDescription = "已预约")
                        isLive -> Icon(Icons.Default.PlayArrow, contentDescription = "playing")
                    }
                },
            )
        }
    }
}

@Composable
private fun LeanbackClassicPanelEpgDayItem(
    modifier: Modifier = Modifier,
    dayProvider: () -> String = { "" },
    currentDayProvider: () -> String = { "" },
    onChangeCurrentDay: () -> Unit = {},
) {
    val day = dayProvider()

    val dateFormat = SimpleDateFormat("E MM-dd", Locale.getDefault())
    val today = dateFormat.format(System.currentTimeMillis())
    val tomorrow = dateFormat.format(System.currentTimeMillis() + 24 * 3600 * 1000)
    val dayAfterTomorrow =
        dateFormat.format(System.currentTimeMillis() + 48 * 3600 * 1000)

    val focusRequester = remember { FocusRequester() }
    val isSelected by remember(currentDayProvider()) {
        derivedStateOf { day == currentDayProvider() }
    }
    var isFocused by remember { mutableStateOf(false) }

    CompositionLocalProvider(
        LocalContentColor provides if (isFocused) MaterialTheme.colorScheme.background
        else MaterialTheme.colorScheme.onBackground
    ) {
        androidx.tv.material3.ListItem(
            modifier = modifier
                .focusRequester(focusRequester)
                .onFocusChanged {
                    isFocused = it.isFocused || it.hasFocus
                }
                .handleLeanbackKeyEvents(
                    onSelect = {
                        if (isFocused) onChangeCurrentDay()
                        else focusRequester.requestFocus()
                    }
                ),
            colors = ListItemDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.onBackground,
                selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                    alpha = 0.5f
                ),
            ),
            selected = isSelected,
            onClick = {},
            headlineContent = {
                Column {
                    val key = day.split(" ")

                    Text(
                        text = when (day) {
                            today -> "今天"
                            tomorrow -> "明天"
                            dayAfterTomorrow -> "后天"
                            else -> key[0]
                        },
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )

                    Text(
                        text = key[1],
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                }
            },
        )
    }
}

@Preview
@Composable
private fun LeanbackClassicPanelEpgListPreview() {
    LeanbackTheme {
        LeanbackClassicPanelEpgList(
            epgProvider = {
                Epg(
                    channel = "CCTV1", programmes = EpgProgrammeList(
                        List(200) { index ->
                            EpgProgramme(
                                title = "节目$index",
                                startAt = System.currentTimeMillis() - 3600 * 1000 * 24 * 5 + index * 3600 * 1000,
                                endAt = System.currentTimeMillis() - 3600 * 1000 * 24 * 5 + index * 3600 * 1000 + 3600 * 1000
                            )
                        }
                    )
                )
            }
        )
    }
}
