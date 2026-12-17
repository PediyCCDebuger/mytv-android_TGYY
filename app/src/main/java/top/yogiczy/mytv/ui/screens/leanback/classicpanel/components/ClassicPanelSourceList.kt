package top.yogiczy.mytv.ui.screens.leanback.classicpanel.components

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.TvLazyListState
import androidx.tv.foundation.lazy.list.itemsIndexed
import androidx.tv.material3.ListItemDefaults
import kotlinx.coroutines.launch
import top.yogiczy.mytv.data.entities.IptvSourceEntry
import top.yogiczy.mytv.ui.theme.LeanbackTheme
import kotlin.math.max

/**
 * 直播源选择栏（经典面板最左侧）。
 *
 * 与频道列表一致采用“翻页式光标”：焦点固定在容器上，屏内上下只移动光标，
 * 越界才整屏滚动；左键退出到面板外，右键进入频道分组列表。
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LeanbackClassicPanelSourceList(
    modifier: Modifier = Modifier,
    sourcesProvider: () -> List<IptvSourceEntry> = { emptyList() },
    currentSourceIdProvider: () -> String = { "" },
    exitFocusRequesterProvider: () -> FocusRequester = { FocusRequester.Default },
    exitRightFocusRequesterProvider: () -> FocusRequester = { FocusRequester.Default },
    onSourceSelected: (String) -> Unit = {},
    onUserAction: () -> Unit = {},
) {
    val sources = sourcesProvider()
    val currentId = currentSourceIdProvider()

    val initialIndex = max(0, sources.indexOfFirst { it.id == currentId })
    val listState = remember(sources) { TvLazyListState(max(0, initialIndex - 2)) }
    var selectedIndex by remember(sources) { mutableIntStateOf(initialIndex) }

    val focusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    var listHasFocus by remember { mutableStateOf(false) }

    // 当前完整可见的索引区间：屏内上下移动只动光标、背景不动；
    // 只有目标移出可见范围才整屏翻页一次（与频道列表/节目单一致的观感）。
    fun cursorVisibleRange(): IntRange? {
        val info = listState.layoutInfo
        val visible = info.visibleItemsInfo
        if (visible.isEmpty()) return null
        val viewportStart = info.viewportStartOffset
        val viewportEnd = viewportStart + info.viewportSize.height
        val fully = visible.filter { it.offset >= viewportStart && it.offset + it.size <= viewportEnd }
        if (fully.isEmpty()) return null
        return fully.first().index..fully.last().index
    }

    fun moveCursor(delta: Int) {
        if (sources.isEmpty()) return
        val target = selectedIndex + delta
        if (target !in sources.indices) return

        val range = cursorVisibleRange()
        if (range == null || target in range) {
            selectedIndex = target
            onSourceSelected(sources[target].id)
            return
        }

        selectedIndex = target
        onSourceSelected(sources[target].id)
        coroutineScope.launch {
            val pageSize = (range?.let { it.last - it.first + 1 })?.coerceAtLeast(1) ?: 1
            if (delta > 0) {
                listState.scrollToItem(target)
            } else {
                listState.scrollToItem(max(0, target - pageSize + 1))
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
                    sources.getOrNull(selectedIndex)?.let { onSourceSelected(it.id) }
                }
                true
            }

            else -> false
        }
    }

    TvLazyColumn(
        state = listState,
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .width(120.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.background.copy(0.9f))
            .focusRequester(focusRequester)
            .onFocusChanged { listHasFocus = it.isFocused }
            .focusable()
            .onPreviewKeyEvent { handleKeyEvent(it) }
            .focusProperties {
                exit = {
                    when (it) {
                        FocusDirection.Right -> exitRightFocusRequesterProvider()
                        FocusDirection.Left -> exitFocusRequesterProvider()
                        else -> FocusRequester.Default
                    }
                }
            },
    ) {
        itemsIndexed(sources) { index, entry ->
            val currentOnSelect by rememberUpdatedState(onSourceSelected)
            CompositionLocalProvider(
                LocalContentColor provides if (index == selectedIndex && listHasFocus)
                    MaterialTheme.colorScheme.background
                else MaterialTheme.colorScheme.onBackground
            ) {
                androidx.tv.material3.ListItem(
                    modifier = Modifier
                        .clip(ListItemDefaults.shape().shape)
                        .focusProperties { canFocus = false }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(
                                    requireUnconsumed = false,
                                    pass = PointerEventPass.Initial,
                                )
                                val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                                if (up != null) {
                                    up.consume()
                                    onUserAction()
                                    selectedIndex = index
                                    currentOnSelect(entry.id)
                                }
                            }
                        },
                    colors = ListItemDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.onBackground,
                        selectedContainerColor = if (index == selectedIndex)
                            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    ),
                    selected = index == selectedIndex,
                    onClick = {},
                    headlineContent = {
                        Text(
                            text = entry.name,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun LeanbackClassicPanelSourceListPreview() {
    LeanbackTheme {
        LeanbackClassicPanelSourceList(
            sourcesProvider = {
                listOf(
                    IptvSourceEntry(top.yogiczy.mytv.data.entities.MediaSource.EXAMPLE.copy(name = "默认")),
                    IptvSourceEntry(top.yogiczy.mytv.data.entities.MediaSource.EXAMPLE.copy(id = "2", name = "电信源")),
                )
            },
        )
    }
}
