package top.yogiczy.mytv.ui.screens.leanback.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.tv.foundation.lazy.list.TvLazyColumn
import androidx.tv.foundation.lazy.list.TvLazyListState
import androidx.tv.foundation.lazy.list.itemsIndexed
import kotlin.math.max
import top.yogiczy.mytv.data.entities.MediaSource
import top.yogiczy.mytv.ui.screens.leanback.components.LeanbackQrcodeDialog
import top.yogiczy.mytv.ui.utils.HttpServer
import top.yogiczy.mytv.ui.utils.handleLeanbackKeyEvents

/**
 * 通用多源管理对话框（TV 端）。
 *
 * - 短按 OK：切换启用/停用
 * - 长按 OK：上移 / 下移（多次长按循环）
 * - 内置默认源不可停用、不可移动、不可删除
 * - 删除：在停用后长按两次进入删除（简化为：停用项长按循环到“删除”档）
 * - 通过二维码到网页端新增源、编辑名称与链接
 */
@Composable
fun SourceListDialog(
    title: String,
    showDialogProvider: () -> Boolean,
    onDismissRequest: () -> Unit,
    sourcesProvider: () -> List<MediaSource>,
    lockFirstProvider: () -> Boolean = { false },
    onToggleEnabled: (Int) -> Unit = {},
    onMove: (Int, Int) -> Unit = { _, _ -> },
    onRemove: (Int) -> Unit = {},
    addHint: String = "",
) {
    if (!showDialogProvider()) return

    val sources = sourcesProvider()
    var hasFocused by remember { mutableStateOf(false) }
    var showQr by remember { mutableStateOf(false) }

    AlertDialog(
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismissRequest,
        confirmButton = { Text(text = "短按切换启用；长按切换操作") },
        title = { Text(title) },
        text = {
            TvLazyColumn(
                state = TvLazyListState(0),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(sources) { index, source ->
                    SourceItem(
                        index = index,
                        source = source,
                        locked = lockFirstProvider() && index == 0,
                        total = sources.size,
                        initialFocused = index == 0,
                        hasFocused = hasFocused,
                        onFocused = { hasFocused = true },
                        onToggle = { onToggleEnabled(index) },
                        onAction = { step -> onMove(index, step) },
                        onRemove = { onRemove(index) },
                    )
                }

                item {
                    val focusRequester = remember { FocusRequester() }
                    var isFocused by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        if (hasFocused) runCatching { focusRequester.requestFocus() }
                    }
                    androidx.tv.material3.ListItem(
                        modifier = Modifier
                            .focusRequester(focusRequester)
                            .onFocusChanged { isFocused = it.isFocused || it.hasFocus }
                            .handleLeanbackKeyEvents(onSelect = {
                                if (isFocused) showQr = true else focusRequester.requestFocus()
                            }),
                        selected = false,
                        onClick = {},
                        headlineContent = { androidx.tv.material3.Text(addHint.ifBlank { "扫码到网页添加/改名" }) },
                    )
                    LeanbackQrcodeDialog(
                        text = HttpServer.serverUrl,
                        description = "扫码前往设置页面",
                        showDialogProvider = { showQr },
                        onDismissRequest = { showQr = false },
                        openInBrowser = true,
                    )
                }
            }
        },
    )
}

@Composable
private fun SourceItem(
    index: Int,
    source: MediaSource,
    locked: Boolean,
    total: Int,
    initialFocused: Boolean,
    hasFocused: Boolean,
    onFocused: () -> Unit,
    onToggle: () -> Unit,
    onAction: (Int) -> Unit,
    onRemove: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (initialFocused && !hasFocused) runCatching { focusRequester.requestFocus() }
    }

    var longStep by remember { mutableStateOf(0) }

    androidx.tv.material3.ListItem(
        modifier = Modifier
            .focusRequester(focusRequester)
            .onFocusChanged {
                isFocused = it.isFocused || it.hasFocus
                if (isFocused) onFocused()
            }
            .handleLeanbackKeyEvents(
                onSelect = {
                    if (isFocused) {
                        if (!locked) onToggle()
                    } else focusRequester.requestFocus()
                },
                onLongSelect = {
                    if (isFocused && !locked) {
                        // 第一次：上移；第二次：下移；第三次：删除
                        longStep = (longStep + 1) % 3
                        when (longStep) {
                            1 -> if (index > 0) onAction(-1)
                            2 -> if (index < total - 1) onAction(1)
                            0 -> onRemove()
                        }
                    } else focusRequester.requestFocus()
                },
            ),
        // 与底部“扫码到网页添加…”保持一致：聚焦只反白背景，文字颜色随主题自动反转，避免白底浅字看不清
        selected = false,
        onClick = {},
        headlineContent = {
            // 用 TV 主题 Text，聚焦反白时文字色随主题反转，和底部扫码行保持一致
            androidx.tv.material3.Text(
                text = source.name.ifBlank { "未命名" },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            androidx.tv.material3.Text(
                text = (if (locked) "内置默认 · " else "") +
                        (if (source.enabled) "已启用" else "已停用") + " · " + source.url,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        trailingContent = {
            when {
                source.enabled && locked -> androidx.tv.material3.Icon(
                    Icons.Default.CheckCircle, contentDescription = "内置"
                )
                source.enabled -> androidx.tv.material3.Icon(
                    Icons.Default.CheckCircle, contentDescription = "已启用"
                )
                else -> androidx.tv.material3.Icon(
                    Icons.Default.Close, contentDescription = "已停用"
                )
            }
        },
    )
}
