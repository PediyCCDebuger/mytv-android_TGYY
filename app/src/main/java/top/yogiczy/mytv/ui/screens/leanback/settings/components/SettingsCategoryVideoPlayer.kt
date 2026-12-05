@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package top.yogiczy.mytv.ui.screens.leanback.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.foundation.lazy.list.TvLazyColumn
import top.yogiczy.mytv.data.utils.Constants
import top.yogiczy.mytv.ui.screens.leanback.settings.LeanbackSettingsViewModel
import top.yogiczy.mytv.ui.theme.LeanbackTheme
import top.yogiczy.mytv.ui.utils.SP
import top.yogiczy.mytv.utils.humanizeMs
import kotlin.math.max

@Composable
fun LeanbackSettingsCategoryVideoPlayer(
    modifier: Modifier = Modifier,
    settingsViewModel: LeanbackSettingsViewModel = viewModel(),
) {
    TvLazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
    ) {
        item {
            LeanbackSettingsCategoryListItem(
                headlineContent = "全局画面比例",
                trailingContent = when (settingsViewModel.videoPlayerAspectRatio) {
                    SP.VideoPlayerAspectRatio.ORIGINAL -> "原始"
                    SP.VideoPlayerAspectRatio.SIXTEEN_NINE -> "16:9"
                    SP.VideoPlayerAspectRatio.FOUR_THREE -> "4:3"
                    SP.VideoPlayerAspectRatio.AUTO -> "自动拉伸"
                },
                onSelected = {
                    settingsViewModel.videoPlayerAspectRatio =
                        SP.VideoPlayerAspectRatio.entries.let {
                            it[(it.indexOf(settingsViewModel.videoPlayerAspectRatio) + 1) % it.size]
                        }
                },
            )
        }


        item {
            val min = 1000 * 5L
            val max = 1000 * 30L
            val step = 1000 * 5L

            LeanbackSettingsCategoryListItem(
                headlineContent = "播放器加载超时",
                supportingContent = "影响超时换源、断线重连",
                trailingContent = settingsViewModel.videoPlayerLoadTimeout.humanizeMs(),
                onSelected = {
                    settingsViewModel.videoPlayerLoadTimeout =
                        max(min, (settingsViewModel.videoPlayerLoadTimeout + step) % (max + step))
                },
            )
        }

        item {
            LeanbackSettingsCategoryListItem(
                headlineContent = "播放器自定义UA",
                supportingContent = settingsViewModel.videoPlayerUserAgent,
                remoteConfig = true,
            )
        }

        item {
            // 回看快退/快进步长：右侧 −/+ 为两个独立可聚焦的大按钮，
            // 遥控器方向键可直接定位；− 只减、+ 只增（到头循环）。
            // 方向焦点搜索找不到「完全包含在当前焦点框内部」的候选，
            // 条目↔按钮之间用 focusProperties 显式接好路径。
            val options = Constants.VIDEO_PLAYER_SEEK_STEP_OPTIONS
            val current = settingsViewModel.videoPlayerSeekStepMs
            val idx = options.indexOf(current).let { if (it < 0) options.indexOf(3000L) else it }
            val rowFocus = remember { FocusRequester() }
            val minusFocus = remember { FocusRequester() }
            val plusFocus = remember { FocusRequester() }

            androidx.tv.material3.ListItem(
                selected = false,
                onClick = { },
                colors = androidx.tv.material3.ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp),
                ),
                headlineContent = { androidx.tv.material3.Text("快进快退时间跨度") },
                supportingContent = {
                    androidx.tv.material3.Text("回看时按左右键快退/快进的步长")
                },
                trailingContent = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SeekStepButton(
                            symbol = "−",
                            description = "减小时间跨度",
                            modifier = Modifier
                                .focusRequester(minusFocus)
                                .focusProperties { right = plusFocus; left = rowFocus },
                        ) {
                            settingsViewModel.videoPlayerSeekStepMs =
                                options[(idx - 1 + options.size) % options.size]
                        }
                        androidx.tv.material3.Text(
                            text = "${options[idx] / 1000} 秒",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        SeekStepButton(
                            symbol = "+",
                            description = "增大时间跨度",
                            modifier = Modifier
                                .focusRequester(plusFocus)
                                .focusProperties { right = FocusRequester.Cancel; left = minusFocus },
                        ) {
                            settingsViewModel.videoPlayerSeekStepMs =
                                options[(idx + 1) % options.size]
                        }
                    }
                },
                modifier = Modifier
                    .focusRequester(rowFocus)
                    .focusProperties { right = minusFocus },
            )
        }
    }
}

@Composable
private fun SeekStepButton(
    symbol: String,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 44.dp)
            .clip(shape)
            .background(
                if (focused) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                else MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp)
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = shape,
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(onClickLabel = description) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        androidx.tv.material3.Text(
            text = symbol,
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

@Preview
@Composable
private fun LeanbackSettingsCategoryHttpPreview() {
    SP.init(LocalContext.current)
    LeanbackTheme {
        LeanbackSettingsCategoryVideoPlayer(
            modifier = Modifier.padding(20.dp),
        )
    }
}
