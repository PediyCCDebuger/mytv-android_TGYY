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
import androidx.compose.runtime.key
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
import top.yogiczy.mytv.ui.screens.leanback.video.components.LeanbackWebViewPlayer

@Composable
fun LeanbackVideoScreen(
    modifier: Modifier = Modifier,
    state: LeanbackVideoPlayerState = rememberLeanbackVideoPlayerState(),
    showMetadataProvider: () -> Boolean = { false },
    webViewHidden: Boolean = false,
    webViewClipStartFraction: Float = 0f,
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

        // webview:// 网页源：用 WebView 覆盖在视频层上方加载网页。
        // key 只用 reloadKey：换台（url 变化）通过 update 复用同一个 WebView
        // 直接 loadUrl，省去重建 WebView 进程/内核的开销，换台明显更快；
        // 只有显式重载（reloadKey++）才整体重建。
        if (state.webViewUrl != null) {
            key(state.webViewReloadKey) {
                LeanbackWebViewPlayer(
                    url = state.webViewUrl ?: "",
                    modifier = Modifier.fillMaxSize(),
                    hidden = webViewHidden,
                    clipStartFraction = webViewClipStartFraction,
                    onVideoInfo = { w, h ->
                        // 网页源不经 Media3，菜单面板的分辨率用网页视频真实尺寸
                        state.metadata = state.metadata.copy(videoWidth = w, videoHeight = h)
                    },
                )
            }
        }

        // 正常切台时保持静默，不在画面中央叠提示，避免影响观看。
        // 只有超过 10 秒仍没有首帧（说明这次取址/拉流可能出了问题）才提示一次。
        var slowLoading by remember { mutableStateOf(false) }
        LaunchedEffect(state.hasFirstFrame, state.prepareStartedAt, state.error) {
            if (state.hasFirstFrame || state.error != null) {
                slowLoading = false
                return@LaunchedEffect
            }
            delay(10_000)
            slowLoading = true
        }

        if (slowLoading && state.error == null) {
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
                    text = "响应较慢，正在重试…",
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalContentColor.current.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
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
