package top.yogiczy.mytv.ui.screens.leanback.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import top.yogiczy.mytv.ui.screens.leanback.components.LeanbackQrcode
import top.yogiczy.mytv.ui.screens.leanback.components.openLocalSettingsInBrowser
import top.yogiczy.mytv.ui.theme.LeanbackTheme
import top.yogiczy.mytv.ui.utils.HttpServer

@Composable
fun LeanbackSettingsCategoryMore(
    modifier: Modifier = Modifier,
    containerFocusRequester: FocusRequester? = null,
    onExitContent: () -> Unit = {},
    serverUrl: String = HttpServer.serverUrl,
) {
    val context = LocalContext.current

    LeanbackSettingsPagedColumn(
        modifier = modifier,
        containerFocusRequester = containerFocusRequester,
        itemCount = { 2 },
        onLeft = { _ ->
            onExitContent()
            true
        },
    ) { index, isSelected ->
        when (index) {
            0 -> LeanbackSettingsCategoryListItem(
                pagedIndex = 0,
                selected = isSelected,
                headlineContent = "设置页面",
                trailingContent = serverUrl,
                remoteConfig = true,
                // 本机直接打开 127.0.0.1:10481，不依赖扫码；装在手机上时同样可用
                onSelected = { openLocalSettingsInBrowser(context) },
            )

            else -> {
            var show by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                delay(100)
                show = true
            }

            if (show) {
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    LeanbackQrcode(
                        modifier = Modifier
                            .width(200.dp)
                            .height(200.dp),
                        text = serverUrl,
                    )
                }
            }
            }
        }
    }
}

@Preview
@Composable
private fun LeanbackSettingsMorePreview() {
    LeanbackTheme {
        LeanbackSettingsCategoryMore(
            serverUrl = "http://127.0.0.1:10481",
        )
    }
}
