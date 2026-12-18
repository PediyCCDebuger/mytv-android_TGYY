package top.yogiczy.mytv.ui.screens.leanback.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.ListItemDefaults
import top.yogiczy.mytv.ui.screens.leanback.components.LeanbackQrcodeDialog
import top.yogiczy.mytv.ui.utils.HttpServer
import top.yogiczy.mytv.ui.utils.handleLeanbackKeyEvents

@Composable
fun LeanbackSettingsCategoryListItem(
    modifier: Modifier = Modifier,
    headlineContent: String,
    supportingContent: String? = null,
    trailingContent: @Composable () -> Unit = {},
    onSelected: (() -> Unit)? = null,
    onLongSelected: () -> Unit = {},
    locK: Boolean = false,
    remoteConfig: Boolean = false,
    // 翻页模式：>=0 时列表项不再持有焦点（光标由 LeanbackSettingsPagedColumn 维护），
    // 动作注册到容器，由容器 OK 键/鼠标点击分发；selected 控制光标高亮。
    pagedIndex: Int = -1,
    selected: Boolean = false,
) {
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    var showServerUrlDialog by remember { mutableStateOf(false) }

    val pagedActions = LocalSettingsPagedActions.current
    val inPagedMode = pagedIndex >= 0 && pagedActions != null

    if (inPagedMode) {
        // 每次重组刷新注册的动作（闭包捕获最新状态）
        SideEffect {
            pagedActions.onSelect[pagedIndex] = {
                if (onSelected != null) onSelected()
                else if (remoteConfig) showServerUrlDialog = true
            }
            pagedActions.onLongSelect[pagedIndex] = onLongSelected
        }
    }

    androidx.tv.material3.ListItem(
        selected = if (inPagedMode) selected else false,
        onClick = if (inPagedMode) {
            { pagedActions?.onItemClicked(pagedIndex) }
        } else {
            {}
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp),
            // 翻页模式用 selected 高亮（经典面板同款：白底黑字，主题自适应）
            selectedContainerColor = MaterialTheme.colorScheme.onBackground,
            selectedContentColor = MaterialTheme.colorScheme.background,
            focusedContainerColor = MaterialTheme.colorScheme.onBackground,
            focusedContentColor = MaterialTheme.colorScheme.background,
        ),
        headlineContent = {
            androidx.tv.material3.Text(text = headlineContent)
        },
        trailingContent = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                trailingContent()
                if (locK) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }

                if (remoteConfig) {
                    Icon(
                        Icons.AutoMirrored.Default.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        },
        supportingContent = { supportingContent?.let { androidx.tv.material3.Text(it) } },
        modifier = if (inPagedMode) {
            modifier
                // tv-material 的 clickable 只响应按键，鼠标/触摸点击靠这里的
                // foundation clickable（不参与焦点，不影响翻页式光标）
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { pagedActions?.onItemClicked(pagedIndex) },
                )
                .focusProperties { canFocus = false }
        } else {
            modifier
                .focusRequester(focusRequester)
                .onFocusChanged { isFocused = it.isFocused || it.hasFocus }
                .handleLeanbackKeyEvents(
                    onSelect = {
                        if (isFocused) {
                            if (onSelected != null) onSelected()
                            else if (remoteConfig) showServerUrlDialog = true
                        } else focusRequester.requestFocus()
                    },
                    onLongSelect = {
                        if (isFocused) onLongSelected()
                        else focusRequester.requestFocus()
                    },
                )
        },
    )

    LeanbackQrcodeDialog(
        text = HttpServer.serverUrl,
        description = "扫码前往设置页面",
        showDialogProvider = { showServerUrlDialog },
        onDismissRequest = { showServerUrlDialog = false },
        openInBrowser = true,
    )
}

@Composable
fun LeanbackSettingsCategoryListItem(
    modifier: Modifier = Modifier,
    headlineContent: String,
    supportingContent: String? = null,
    trailingContent: String,
    onSelected: () -> Unit = {},
    onLongSelected: () -> Unit = {},
    locK: Boolean = false,
    remoteConfig: Boolean = false,
    pagedIndex: Int = -1,
    selected: Boolean = false,
) {
    LeanbackSettingsCategoryListItem(
        modifier = modifier,
        headlineContent = headlineContent,
        supportingContent = supportingContent,
        trailingContent = { androidx.tv.material3.Text(trailingContent) },
        onSelected = onSelected,
        onLongSelected = onLongSelected,
        locK = locK,
        remoteConfig = remoteConfig,
        pagedIndex = pagedIndex,
        selected = selected,
    )
}
