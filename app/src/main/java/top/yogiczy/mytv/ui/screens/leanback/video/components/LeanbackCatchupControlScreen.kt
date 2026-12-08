package top.yogiczy.mytv.ui.screens.leanback.video.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import kotlinx.coroutines.delay
import top.yogiczy.mytv.ui.screens.leanback.video.LeanbackVideoPlayerState
import java.util.Locale

/**
 * 回看控制条：快进/快退/暂停操作后，在屏幕下方弹出。
 * 图标行（快退 ◀ | 暂停/播放 | 快进 ▶）在进度条上方；
 * 播放中 4 秒无操作自动隐藏，暂停时保持显示。
 */
@Composable
fun LeanbackCatchupControlScreen(
    modifier: Modifier = Modifier,
    videoPlayerState: LeanbackVideoPlayerState,
) {
    var visible by remember { mutableStateOf(false) }
    // 拖动中的即时进度预览（null 表示未在拖动，显示真实播放进度）
    var dragFraction by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(
        videoPlayerState.controlSignal,
        videoPlayerState.paused,
        videoPlayerState.isCatchupEnded,
    ) {
        if (videoPlayerState.controlSignal == 0 || !videoPlayerState.isCatchup) {
            visible = false
            return@LaunchedEffect
        }
        visible = true
        // 回看已播完：保持显示，配合「按返回键返回直播」的提示
        if (videoPlayerState.isCatchupEnded) return@LaunchedEffect
        delay(4000)
        if (!videoPlayerState.paused) visible = false
    }

    AnimatedVisibility(
        visible = visible && videoPlayerState.isCatchup,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        val isPaused = videoPlayerState.paused
        val duration = videoPlayerState.durationMs.coerceAtLeast(1L)
        val fraction = if (videoPlayerState.positionMs < 0) 0f
        else (videoPlayerState.positionMs.toFloat() / duration).coerceIn(0f, 1f)
        // 拖动时显示预览位置，松手后显示真实播放位置
        val shownFraction = dragFraction ?: fraction
        val shownPositionMs = (shownFraction * duration).toLong()
        // 把指针横坐标换算成 0..1 的进度比例
        fun fractionOf(x: Float, width: Int): Float =
            (x / width.coerceAtLeast(1)).coerceIn(0f, 1f)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(horizontal = 48.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 图标行：快退 ◀◀ | 暂停(双竖条)/播放 | 快进 ▶▶
            Row(
                horizontalArrangement = Arrangement.spacedBy(64.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Default.FastRewind,
                    contentDescription = "快退",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp),
                )
                if (isPaused) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = "播放",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp),
                    )
                } else {
                    // 双竖条暂停图标
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(26.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White)
                        )
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(26.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White)
                        )
                    }
                }
                Icon(
                    Icons.Default.FastForward,
                    contentDescription = "快进",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp),
                )
            }

            // 进度条 + 时间
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = formatMs(shownPositionMs),
                    color = Color.White,
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                )
                // 进度条：触摸/鼠标可直接点击定位、按住拖动。
                // 外层加高到 32dp 扩大点击热区；显式 pointerInput 保证触摸模式下也可用，
                // 并消费事件，避免落到下层视频变成换台滑动。
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                videoPlayerState.seekTo((fractionOf(offset.x, size.width) * duration).toLong())
                            }
                        }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    dragFraction = fractionOf(offset.x, size.width)
                                    videoPlayerState.touchControl()
                                },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    dragFraction = fractionOf(change.position.x, size.width)
                                    videoPlayerState.touchControl()
                                },
                                onDragEnd = {
                                    dragFraction?.let {
                                        videoPlayerState.seekTo((it * duration).toLong())
                                    }
                                    dragFraction = null
                                },
                                onDragCancel = { dragFraction = null },
                            )
                        },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White.copy(alpha = 0.25f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(shownFraction)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White)
                    )
                }
                Text(
                    text = formatMs(videoPlayerState.durationMs),
                    color = Color.White,
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    if (ms < 0) return "--:--"
    val total = ms / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}
