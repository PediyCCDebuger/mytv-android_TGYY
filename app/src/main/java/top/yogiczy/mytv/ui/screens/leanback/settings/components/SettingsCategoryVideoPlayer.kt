@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package top.yogiczy.mytv.ui.screens.leanback.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.ListItemDefaults
import top.yogiczy.mytv.data.utils.Constants
import top.yogiczy.mytv.ui.screens.leanback.settings.LeanbackSettingsViewModel
import top.yogiczy.mytv.ui.theme.LeanbackTheme
import top.yogiczy.mytv.ui.utils.SP
import top.yogiczy.mytv.utils.humanizeMs
import kotlin.math.max

@Composable
fun LeanbackSettingsCategoryVideoPlayer(
    modifier: Modifier = Modifier,
    containerFocusRequester: FocusRequester? = null,
    onExitContent: () -> Unit = {},
    settingsViewModel: LeanbackSettingsViewModel = viewModel(),
) {
    // ± 按钮的两段式焦点：光标行按右键进入按钮区，按钮区按上/下/左退出回光标。
    // 容器必须用页面传入的 FocusRequester（页面的「右键进入内容」依赖它），
    // 之前误用自建的 rowFocus 导致进入「播放」分类按右键必闪退
    // （FocusRequester 未挂载时 requestFocus 抛 IllegalStateException）。
    val containerFr = containerFocusRequester ?: remember { FocusRequester() }
    val minusFocus = remember { FocusRequester() }
    val plusFocus = remember { FocusRequester() }
    val seekStepIndex = 3
    val options = Constants.VIDEO_PLAYER_SEEK_STEP_OPTIONS

    LeanbackSettingsPagedColumn(
        modifier = modifier,
        itemCount = { 4 },
        containerFocusRequester = containerFr,
        onLeft = { _ ->
            onExitContent()
            true
        },
        onRight = { index ->
            // 光标停在「快进快退时间跨度」行时，右键进入 − 按钮的两段式焦点
            if (index == seekStepIndex) {
                minusFocus.requestFocus()
                true
            } else false
        },
    ) { index, isSelected ->
        when (index) {
            0 -> LeanbackSettingsCategoryListItem(
                pagedIndex = 0,
                selected = isSelected,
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

            1 -> {
                val min = 1000 * 5L
                val max = 1000 * 30L
                val step = 1000 * 5L

                LeanbackSettingsCategoryListItem(
                    pagedIndex = 1,
                    selected = isSelected,
                    headlineContent = "播放器加载超时",
                    supportingContent = "影响超时换源、断线重连",
                    trailingContent = settingsViewModel.videoPlayerLoadTimeout.humanizeMs(),
                    onSelected = {
                        settingsViewModel.videoPlayerLoadTimeout =
                            max(min, (settingsViewModel.videoPlayerLoadTimeout + step) % (max + step))
                    },
                )
            }

            2 -> LeanbackSettingsCategoryListItem(
                pagedIndex = 2,
                selected = isSelected,
                headlineContent = "播放器自定义UA",
                supportingContent = settingsViewModel.videoPlayerUserAgent,
                remoteConfig = true,
            )

            else -> {
                // 回看快退/快进步长：右侧 −/+ 为两个独立可聚焦的大按钮。
                // 光标模式下整行高亮由容器维护；按右键进入按钮区，
                // − 只减、+ 只增（到头循环），行本身点击 = 落光标 + 增加一档（与其他选项一致）。
                val current = settingsViewModel.videoPlayerSeekStepMs
                val idx = options.indexOf(current).let { if (it < 0) options.indexOf(3000L) else it }
                val pagedActions = LocalSettingsPagedActions.current

                // OK 键 = 增加一档（与其他选项的循环切换一致；旧版行可聚焦时即此行为）
                DisposableEffect(pagedActions) {
                    pagedActions?.onSelect?.put(seekStepIndex) {
                        val cur = settingsViewModel.videoPlayerSeekStepMs
                        val i = options.indexOf(cur).let { if (it < 0) options.indexOf(3000L) else it }
                        settingsViewModel.videoPlayerSeekStepMs = options[(i + 1) % options.size]
                    }
                    onDispose { pagedActions?.onSelect?.remove(seekStepIndex) }
                }

                androidx.tv.material3.ListItem(
                    selected = isSelected,
                    onClick = {
                        // 与其他选项完全一致：点击先落光标（行变白色选中态），再增加一档。
                        // 此前行点击只加档位、不走光标机制，行背景不变白（与其他选项观感不一致）
                        pagedActions?.onItemClicked(seekStepIndex)
                        settingsViewModel.videoPlayerSeekStepMs =
                            options[(idx + 1) % options.size]
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp),
                        selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                        selectedContentColor = MaterialTheme.colorScheme.background,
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
                                    .focusProperties { left = containerFr; right = plusFocus },
                                onExit = { containerFr.requestFocus() },
                                onNeighbor = { plusFocus.requestFocus() },
                                onExitLeft = true,
                                focusRequester = minusFocus,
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
                                    .focusProperties { left = minusFocus; right = containerFr },
                                onExit = { containerFr.requestFocus() },
                                onNeighbor = { minusFocus.requestFocus() },
                                onExitLeft = false,
                                focusRequester = plusFocus,
                            ) {
                                settingsViewModel.videoPlayerSeekStepMs =
                                    options[(idx + 1) % options.size]
                            }
                        }
                    },
                    modifier = Modifier
                        // 触摸模式（鼠标点击）下 tv-material ListItem 的 onClick 不响应指针，
                        // 真正收到鼠标点击的是这个外挂 clickable：必须与其他选项一致——
                        // 先落光标（行变白色选中态）再增加一档；± 按钮自身的点击不会穿透到行
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            pagedActions?.onItemClicked(seekStepIndex)
                            settingsViewModel.videoPlayerSeekStepMs =
                                options[(idx + 1) % options.size]
                        }
                        .focusProperties { canFocus = false },
                )
            }
        }
    }
}

@Composable
private fun SeekStepButton(
    symbol: String,
    description: String,
    modifier: Modifier = Modifier,
    onExit: () -> Unit = {},        // 上/下/越过边界 → 退出按钮区回光标模式
    onNeighbor: (() -> Unit)? = null, // 按向邻居按钮的方向时切换到邻居；null 表示退出
    onExitLeft: Boolean = false,    // 左键行为：true=退出回光标，false=切到邻居
    focusRequester: FocusRequester? = null, // 鼠标点击时同步聚焦（高亮落点 + 方向键可用）
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    // pointerInput(Unit) 不会随重组重启，直接在其中引用 onClick/focusRequester 参数
    // 会捕获首次组合时的旧值（表现为：点 − 永远执行打开页面那一刻的减档逻辑）。
    // 必须经 rememberUpdatedState 间接读取，保证每次点击拿到最新回调。
    val currentOnClick by rememberUpdatedState(onClick)
    val currentFocusRequester by rememberUpdatedState(focusRequester)
    // 按钮底色/内容色跟随所在行的内容色：光标行白底黑字时按钮浅灰底黑字，
    // 普通行深底浅字时按钮深灰底浅字，两种状态下都清晰可读。
    // 注意必须读 tv-material 的 LocalContentColor——tv ListItem 用的是它自己的
    // CompositionLocal，读 compose.material3 的拿不到选中态的黑字色，
    // 会在白底光标行上白上加白完全隐形（踩过）。
    val contentColor = androidx.tv.material3.LocalContentColor.current

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 44.dp)
            .clip(shape)
            .background(
                if (focused) MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
                else contentColor.copy(alpha = 0.12f)
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) MaterialTheme.colorScheme.primary
                else contentColor.copy(alpha = 0.45f),
                shape = shape,
            )
            .onFocusChanged { focused = it.isFocused }
            // 两段式焦点下的按键全部在本按钮消费，避免同一次按键
            // 在焦点移回容器后被容器的键处理再次触发。
            // 方向键在 KeyDown 触发：若在 KeyUp 触发，光标行右键进入按钮区的
            // 同一次按键的 KeyUp 会落到刚聚焦的按钮上，立刻又跳到邻居按钮
            .onPreviewKeyEvent { ev ->
                when (ev.nativeKeyEvent.keyCode) {
                    android.view.KeyEvent.KEYCODE_DPAD_UP,
                    android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                        if (ev.type == KeyEventType.KeyDown) onExit()
                        true
                    }

                    android.view.KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (ev.type == KeyEventType.KeyDown) {
                            if (onExitLeft) onExit() else onNeighbor?.invoke() ?: onExit()
                        }
                        true
                    }

                    android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (ev.type == KeyEventType.KeyDown) {
                            onNeighbor?.invoke() ?: onExit()
                        }
                        true
                    }

                    else -> false
                }
            }
            // 必须用显式 focusable 而非 foundation clickable：clickable 内部是
            // focusableInNonTouchMode，触摸模式（鼠标点击）下会强制 canFocus=false，
            // requestFocus 被静默忽略 → 鼠标点击按钮永远无法聚焦。
            .focusable()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    // 鼠标点击 = 聚焦到本按钮（高亮、方向键可继续操作）+ 执行增减；
                    // 节点可能在重组间隙未挂载，requestFocus 需容错
                    runCatching { currentFocusRequester?.requestFocus() }
                    currentOnClick()
                })
            },
        contentAlignment = Alignment.Center,
    ) {
        androidx.tv.material3.Text(
            text = symbol,
            style = MaterialTheme.typography.headlineSmall,
            color = contentColor,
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
