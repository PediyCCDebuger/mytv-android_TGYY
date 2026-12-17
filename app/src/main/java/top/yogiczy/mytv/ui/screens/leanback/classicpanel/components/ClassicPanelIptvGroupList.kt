package top.yogiczy.mytv.ui.screens.leanback.classicpanel.components

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.tv.foundation.lazy.list.itemsIndexed
import androidx.tv.foundation.lazy.list.rememberTvLazyListState
import androidx.tv.material3.ListItemDefaults
import kotlinx.coroutines.launch
import top.yogiczy.mytv.data.entities.IptvGroup
import top.yogiczy.mytv.data.entities.IptvGroupList
import top.yogiczy.mytv.ui.theme.LeanbackTheme
import kotlin.math.max

/**
 * 频道分组列表。
 *
 * 与源栏、频道列表一致采用“焦点固定在容器上、上下移动光标”的方式：
 * 面板打开时焦点归频道列表，按左键才进入本列表，不会与频道列表抢初始焦点。
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LeanbackClassicPanelIptvGroupList(
    modifier: Modifier = Modifier,
    iptvGroupListProvider: () -> IptvGroupList = { IptvGroupList() },
    initialIptvGroupProvider: () -> IptvGroup = { IptvGroup() },
    exitFocusRequesterProvider: () -> FocusRequester = { FocusRequester.Default },
    sourceListExitFocusRequesterProvider: () -> FocusRequester = { FocusRequester.Default },
    onIptvGroupFocused: (IptvGroup) -> Unit = {},
    onUserAction: () -> Unit = {},
) {
    val iptvGroupList = iptvGroupListProvider()
    val initialIptvGroup = initialIptvGroupProvider()

    val initialIndex = max(0, iptvGroupList.indexOf(initialIptvGroup))
    val listState = rememberTvLazyListState(max(0, initialIndex - 2))
    val focusRequester = remember { FocusRequester() }
    var selectedIndex by remember(iptvGroupList) { mutableIntStateOf(initialIndex) }
    val coroutineScope = rememberCoroutineScope()
    var listHasFocus by remember { mutableStateOf(false) }

    LaunchedEffect(iptvGroupList, selectedIndex) {
        iptvGroupList.getOrNull(selectedIndex)?.let { onIptvGroupFocused(it) }
    }

    // 当前完整可见的索引区间：屏内上下移动只动光标、背景不动；
    // 只有目标移出可见范围才整屏翻页一次（与频道列表/节目单一致的观感）。
    fun cursorVisibleRange(): IntRange? {
        val visible = listState.layoutInfo.visibleItemsInfo
        if (visible.isEmpty()) return null
        // 去掉顶部/底部只露一部分的项，避免光标落在被裁切的项上
        val viewportStart = listState.layoutInfo.viewportStartOffset
        val viewportEnd = viewportStart + listState.layoutInfo.viewportSize.height
        val fully = visible.filter { it.offset >= viewportStart && it.offset + it.size <= viewportEnd }
        if (fully.isEmpty()) return null
        return fully.first().index..fully.last().index
    }

    fun moveCursor(delta: Int) {
        if (iptvGroupList.isEmpty()) return
        val target = selectedIndex + delta
        if (target !in iptvGroupList.indices) return

        val range = cursorVisibleRange()
        if (range == null || target in range) {
            selectedIndex = target
            return
        }

        selectedIndex = target
        coroutineScope.launch {
            val pageSize = (range?.let { it.last - it.first + 1 })?.coerceAtLeast(1) ?: 1
            if (delta > 0) {
                // 下翻：目标置顶
                listState.scrollToItem(target)
            } else {
                // 上翻：目标落到窗口底部，保留上方上下文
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
                }
                true
            }

            else -> false
        }
    }

    TvLazyColumn(
        state = listState,
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .width(140.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.background.copy(0.9f))
            .focusRequester(focusRequester)
            .onFocusChanged { listHasFocus = it.isFocused }
            .focusable()
            .onPreviewKeyEvent { handleKeyEvent(it) }
            .focusProperties {
                exit = {
                    when (it) {
                        FocusDirection.Left -> sourceListExitFocusRequesterProvider()
                        FocusDirection.Right -> exitFocusRequesterProvider()
                        else -> FocusRequester.Default
                    }
                }
            },
    ) {
        itemsIndexed(iptvGroupList) { index, iptvGroup ->
            LeanbackClassicPanelIptvGroupItem(
                iptvGroup = iptvGroup,
                isSelected = index == selectedIndex,
                isListFocused = listHasFocus,
                onClick = {
                    onUserAction()
                    runCatching { focusRequester.requestFocus() }
                    selectedIndex = index
                },
            )
        }
    }
}

@Composable
private fun LeanbackClassicPanelIptvGroupItem(
    modifier: Modifier = Modifier,
    iptvGroup: IptvGroup,
    isSelected: Boolean = false,
    isListFocused: Boolean = false,
    onClick: () -> Unit = {},
) {
    val currentOnClick by rememberUpdatedState(onClick)
    val selectedContainerColor = when {
        isSelected && isListFocused -> MaterialTheme.colorScheme.onBackground
        isSelected -> MaterialTheme.colorScheme.onBackground.copy(alpha = 0.22f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    CompositionLocalProvider(
        LocalContentColor provides if (isSelected && isListFocused)
            MaterialTheme.colorScheme.background
        else MaterialTheme.colorScheme.onBackground
    ) {
        Box(
            modifier = modifier
                .clip(ListItemDefaults.shape().shape)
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
                modifier = Modifier
                    .height(48.dp)
                    .fillMaxWidth()
                    .focusProperties { canFocus = false },
                colors = ListItemDefaults.colors(
                    focusedContainerColor = selectedContainerColor,
                    selectedContainerColor = selectedContainerColor,
                ),
                selected = isSelected,
                onClick = { },
                headlineContent = {
                    Text(
                        text = iptvGroup.name,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
            )
        }
    }
}

@Preview
@Composable
private fun LeanbackClassicPanelIptvGroupListPreview() {
    LeanbackTheme {
        LeanbackClassicPanelIptvGroupList(
            iptvGroupListProvider = { IptvGroupList.EXAMPLE },
        )
    }
}
