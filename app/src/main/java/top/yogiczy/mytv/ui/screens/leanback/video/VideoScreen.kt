package top.yogiczy.mytv.ui.screens.leanback.video

import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import top.yogiczy.mytv.ui.rememberLeanbackChildPadding
import top.yogiczy.mytv.ui.screens.leanback.video.components.LeanbackVideoPlayerMetadata

@Composable
fun LeanbackVideoScreen(
    modifier: Modifier = Modifier,
    state: LeanbackVideoPlayerState = rememberLeanbackVideoPlayerState(),
    showMetadataProvider: () -> Boolean = { false },
    loadingTitleProvider: () -> String = { "" },
) {
    val context = LocalContext.current
    val childPadding = rememberLeanbackChildPadding()

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier
                .align(Alignment.Center)
                .aspectRatio(state.aspectRatio),
            factory = {
                // PlayerView 切换视频时黑屏闪烁，使用 SurfaceView 代替
                SurfaceView(context)
            },
            update = { surfaceView ->
                state.setVideoSurfaceView(surfaceView)
            },
        )

        // 切台后到首帧出现之间，屏幕原本完全没有反馈：
        // 画面停在上一频道最后一帧，等多久都不知道发生了什么。
        // 这里给出「正在加载 + 频道名」，超过 10 秒再补一句「响应较慢」，
        // 让等待是可见的；真正的失败仍由错误屏接管。
        var showLoading by remember { mutableStateOf(false) }
        var slowLoading by remember { mutableStateOf(false) }
        LaunchedEffect(state.hasFirstFrame, state.prepareStartedAt, state.error) {
            if (state.hasFirstFrame || state.error != null) {
                showLoading = false
                slowLoading = false
                return@LaunchedEffect
            }
            delay(900)
            showLoading = true
            delay(9_000)
            slowLoading = true
        }

        if (showLoading && state.error == null) {
            val title = loadingTitleProvider()
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                        shape = MaterialTheme.shapes.medium,
                    )
                    .padding(horizontal = 28.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(34.dp),
                    strokeWidth = 3.dp,
                )
                Text(
                    text = if (title.isNotBlank()) "正在加载 $title" else "正在加载",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                if (slowLoading) {
                    Text(
                        text = "该频道响应较慢，正在重试…",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalContentColor.current.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        LeanbackVideoPlayerErrorScreen(
            errorProvider = { state.error },
        )

        if (showMetadataProvider()) {
            LeanbackVideoPlayerMetadata(
                modifier = Modifier.padding(start = childPadding.start, top = childPadding.top),
                metadata = state.metadata,
            )
        }
    }
}
