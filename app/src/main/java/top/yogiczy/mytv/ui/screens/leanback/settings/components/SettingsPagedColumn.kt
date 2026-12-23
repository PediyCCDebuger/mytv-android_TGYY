package top.yogiczy.mytv.ui.screens.leanback.settings.components

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.TvLazyListState
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import kotlin.math.max

/**
 * 翻页式光标列表（与经典面板频道列表/节目单同一交互）：
 * - 焦点固定在列表容器上，列表项不再自己持有焦点（canFocus=false 由列表项自己处理），
 *   因此可见范围内按上下只移动光标、背景列表不动；
 * - 目标项越出可见范围时整页滚动一次（下移目标项到最前、上移到最后一项）。
 *
 * 动作分发：
 * - OK 短按/长按：优先取 [LeanbackSettingsPagedActions] 中由列表项注册的动作
 *   （LeanbackSettingsCategoryListItem 在翻页模式下自动注册），
 *   未注册时回退到 [onSelectItem]/[onLongSelectItem]。
 * - 鼠标点击列表项：由列表项通过 actions.onItemClicked 触发，先落光标再执行动作。
 * - 左/右键：交给 [onLeft]/[onRight]，返回 true 表示已消费（如跳转另一侧列表）。
 */
class LeanbackSettingsPagedActions {
    val onSelect = mutableMapOf<Int, () -> Unit>()
    val onLongSelect = mutableMapOf<Int, () -> Unit>()
    var onItemClicked: (Int) -> Unit = {}
}

val LocalSettingsPagedActions = compositionLocalOf<LeanbackSettingsPagedActions?> { null }

@Composable
fun LeanbackSettingsPagedColumn(
    modifier: Modifier = Modifier,
    itemCount: () -> Int,
    contentPadding: PaddingValues = PaddingValues(vertical = 10.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(10.dp),
    containerFocusRequester: FocusRequester? = null,
    autoFocus: Boolean = false,
    onSelectItem: (Int) -> Unit = {},
    onLongSelectItem: (Int) -> Unit = {},
    // 鼠标点击列表项时是否执行选中动作：右列表 true（点击=执行该项动作），
    // 左分类列表 false（点击只落光标切分类，不触发「进入内容」）
    itemClickSelects: Boolean = true,
    onCursorChange: (Int) -> Unit = {},
    onLeft: (Int) -> Boolean = { false },
    onRight: (Int) -> Boolean = { false },
    onUserAction: () -> Unit = {},
    itemContent: @Composable (index: Int, isSelected: Boolean) -> Unit,
) {
    val listState = remember { TvLazyListState() }
    val actions = remember { LeanbackSettingsPagedActions() }
    val focusRequester = containerFocusRequester ?: remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    val longPressHandled = remember { mutableStateOf(false) }

    var selectedIndex by remember { mutableStateOf(0) }
    var listHasFocus by remember { mutableStateOf(false) }
    var everFocused by remember { mutableStateOf(false) }

    actions.onItemClicked = { index ->
        selectedIndex = index
        onCursorChange(index)
        if (itemClickSelects) {
            actions.onSelect[index]?.invoke() ?: onSelectItem(index)
        }
    }

    if (autoFocus) {
        // 页面打开时左列表容器必须拿到焦点：入场动画期间节点可能尚未挂到窗口，
        // 固定窗口的有限重试会全部落空，这里一直重试直到真正拿到焦点
        LaunchedEffect(Unit) {
            while (!everFocused) {
                if (listHasFocus) break
                runCatching { focusRequester.requestFocus() }
                kotlinx.coroutines.delay(100)
            }
        }
    }

    fun fullyVisibleRange(): IntRange? {
        val info = listState.layoutInfo
        val visible = info.visibleItemsInfo
        if (visible.isEmpty()) return null

        var first = -1
        var last = -1
        for (item in visible) {
            val fullyVisible = item.offset >= info.viewportStartOffset &&
                    item.offset + item.size <= info.viewportEndOffset
            if (fullyVisible) {
                if (first < 0) first = item.index
                last = item.index
            }
        }

        return if (first >= 0 && last >= first) first..last else null
    }

    fun moveCursor(delta: Int) {
        val count = itemCount()
        if (count <= 0) return

        val target = selectedIndex + delta
        if (target !in 0 until count) return

        val range = fullyVisibleRange()
        if (range == null || target in range) {
            selectedIndex = target
            onCursorChange(target)
            return
        }

        // 一页 = 当前完整显示的项数 + 底部露出的那一项（与经典面板一致），
        // 上移翻页后光标项正好落在列表最后一项的位置
        val pageSize = max(1, range.last - range.first + 2)
        if (count <= pageSize) {
            selectedIndex = target
            onCursorChange(target)
            return
        }

        selectedIndex = target
        onCursorChange(target)
        coroutineScope.launch {
            if (delta > 0) {
                // 下翻：目标项置于窗口顶部。到列表末尾时交给 LazyColumn 自动钳制到
                // 最大滚动位置，保证最后一项完整可见。
                // 此前用 (count - pageSize) 限制起始项会少滚一项，末尾项只露出一条白边
                // （「更多设置」看不见即由此而来，与经典面板列表的修复保持一致）。
                listState.scrollToItem(target)
            } else {
                val newFirst = (target - pageSize + 1)
                    .coerceIn(0, max(0, count - pageSize))
                listState.scrollToItem(newFirst)
            }
        }
    }

    fun handleKeyEvent(event: androidx.compose.ui.input.key.KeyEvent): Boolean {
        // 焦点不在容器上（如进入 ± 按钮的两段式焦点）时放行，交给焦点节点处理
        if (!listHasFocus) return false

        val native = event.nativeKeyEvent

        return when (native.keyCode) {
            AndroidKeyEvent.KEYCODE_DPAD_UP -> {
                if (event.type == KeyEventType.KeyDown) {
                    onUserAction()
                    moveCursor(-1)
                }
                true
            }

            AndroidKeyEvent.KEYCODE_DPAD_DOWN -> {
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
                    actions.onLongSelect[selectedIndex]?.invoke()
                        ?: onLongSelectItem(selectedIndex)
                    true
                }

                native.action == AndroidKeyEvent.ACTION_UP -> {
                    if (!longPressHandled.value) {
                        onUserAction()
                        actions.onSelect[selectedIndex]?.invoke()
                            ?: onSelectItem(selectedIndex)
                    }
                    longPressHandled.value = false
                    true
                }

                else -> true
            }

            AndroidKeyEvent.KEYCODE_DPAD_LEFT -> {
                if (event.type == KeyEventType.KeyDown) onLeft(selectedIndex)
                true
            }

            AndroidKeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (event.type == KeyEventType.KeyDown) onRight(selectedIndex)
                true
            }

            else -> false
        }
    }

    CompositionLocalProvider(LocalSettingsPagedActions provides actions) {
        TvLazyColumn(
            state = listState,
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
            modifier = modifier
                .focusRequester(focusRequester)
                .onFocusChanged {
                    listHasFocus = it.isFocused
                    if (it.isFocused) everFocused = true
                }
                .focusable()
                .onPreviewKeyEvent { handleKeyEvent(it) },
        ) {
            items(
                count = itemCount(),
                key = { it },
            ) { index ->
                itemContent(index, index == selectedIndex)
            }
        }
    }
}
