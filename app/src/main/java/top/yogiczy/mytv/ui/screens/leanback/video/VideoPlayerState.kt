package top.yogiczy.mytv.ui.screens.leanback.video

import android.view.SurfaceView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import top.yogiczy.mytv.ui.screens.leanback.video.player.LeanbackMedia3VideoPlayer
import top.yogiczy.mytv.ui.screens.leanback.video.player.LeanbackVideoPlayer

/**
 * 播放器状态
 */
@Stable
class LeanbackVideoPlayerState(
    private val instance: LeanbackVideoPlayer,
    private val defaultAspectRatioProvider: () -> Float? = { null },
) {
    /** 视频宽高比 */
    var aspectRatio by mutableFloatStateOf(16f / 9f)

    /** 错误 */
    var error by mutableStateOf<String?>(null)

    /** 是否已出首帧（切台后到新画面出现前为 false，用于显示加载提示） */
    var hasFirstFrame by mutableStateOf(false)
        private set

    /** 本次切换开始时间：界面据此判断「等了多久还没画面」 */
    var prepareStartedAt by mutableLongStateOf(0L)
        private set

    /** 元数据 */
    var metadata by mutableStateOf(LeanbackVideoPlayer.Metadata())

    /** 当前是否处于回看（VOD）播放：播放地址带 playseek 参数 */
    var isCatchup by mutableStateOf(false)
        private set

    /** 回看是否已播放到结尾（画面停在最后一帧） */
    var isCatchupEnded by mutableStateOf(false)
        private set

    /** 回看播完的时刻：返回键「按一次直接回直播」窗口的起点 */
    var catchupEndedAt by mutableLongStateOf(0L)
        private set

    /** 当前播放位置（毫秒） */
    var positionMs by mutableLongStateOf(-1L)
        private set

    /** 媒体总时长（毫秒），回看时为节目时长 */
    var durationMs by mutableLongStateOf(0L)
        private set

    /** 回看是否处于暂停状态 */
    var paused by mutableStateOf(false)
        private set

    /** 控制条显示信号：seek/暂停等操作 +1，控制条据此弹出并刷新自动隐藏计时 */
    var controlSignal by mutableIntStateOf(0)
        private set

    /** 当前播放的是 webview:// 网页源时，这里是去掉协议前缀后的网页地址 */
    var webViewUrl by mutableStateOf<String?>(null)
        private set

    /** 每次准备网页源递增，确保重复切换到同一地址也会重新加载 */
    var webViewReloadKey by mutableIntStateOf(0)
        private set

    private fun parseWebViewTarget(url: String): String? {
        val trimmed = url.trim()
        if (!trimmed.startsWith("webview://", ignoreCase = true)) return null
        return trimmed.substring("webview://".length).trim().ifBlank { null }
    }

    fun prepare(url: String) {
        error = null
        hasFirstFrame = false
        prepareStartedAt = System.currentTimeMillis()
        isCatchupEnded = false
        catchupEndedAt = 0L
        paused = false
        positionMs = -1L
        durationMs = 0L

        // webview:// 网页源：交给 VideoScreen 里的 WebView 加载，停止 Media3
        if (url.trim().startsWith("webview://", ignoreCase = true)) {
            val target = parseWebViewTarget(url)
            if (target == null) {
                webViewUrl = null
                isCatchup = false
                error = "网页地址为空"
                return
            }
            isCatchup = false
            hasFirstFrame = true
            webViewUrl = target
            webViewReloadKey += 1
            // 清掉上一个 Media3 频道残留的元数据：否则菜单面板在网页源上
            // 显示的是旧频道的分辨率。真实尺寸由 WebView 的 JS 桥上报。
            metadata = LeanbackVideoPlayer.Metadata()
            instance.stop()
            // 网页源不走 Media3 的 onReady，需要手动通知：
            // 否则切台后临时频道信息面板会一直认为「加载完成」未触发而残留，
            // 并且依赖展示完成的逻辑（如隐藏覆盖 WebView）不会退出。
            onReadyListeners.forEach { it.invoke() }
            return
        }

        webViewUrl = null
        isCatchup = url.contains("playseek=")
        instance.prepare(url)
    }

    fun play() {
        instance.play()
    }

    fun pause() {
        instance.pause()
    }

    /** 回看 暂停/恢复（切换播放状态） */
    fun togglePause() {
        if (!isCatchup) return
        if (paused) {
            instance.play()
            paused = false
        } else {
            instance.pause()
            paused = true
        }
        controlSignal += 1
    }

    /** 回看 快进/快退：相对当前位置跳转 [deltaMs]（负数后退） */
    fun seekBy(deltaMs: Long) {
        if (!isCatchup) return
        val duration = instance.duration()
        val max = if (duration > 0) duration else Long.MAX_VALUE
        val target = (instance.currentPositionMs() + deltaMs).coerceIn(0L, max)
        instance.seekTo(target)
        positionMs = target
        controlSignal += 1
    }

    /** 回看 绝对定位：进度条点击/拖动跳转到指定毫秒位置 */
    fun seekTo(positionMs: Long) {
        if (!isCatchup) return
        val duration = instance.duration()
        val max = if (duration > 0) duration else Long.MAX_VALUE
        val target = positionMs.coerceIn(0L, max)
        instance.seekTo(target)
        this.positionMs = target
        controlSignal += 1
    }

    /** 回看 控制条交互：刷新自动隐藏计时（拖动过程中保持可见） */
    fun touchControl() {
        if (!isCatchup) return
        controlSignal += 1
    }

    fun setVideoSurfaceView(surfaceView: SurfaceView) {
        instance.setVideoSurfaceView(surfaceView)
    }

    private val onReadyListeners = mutableListOf<() -> Unit>()
    private val onErrorListeners = mutableListOf<() -> Unit>()
    private val onCutoffListeners = mutableListOf<() -> Unit>()

    fun onReady(listener: () -> Unit) {
        onReadyListeners.add(listener)
    }

    fun onError(listener: () -> Unit) {
        onErrorListeners.add(listener)
    }

    fun onCutoff(listener: () -> Unit) {
        onCutoffListeners.add(listener)
    }

    fun initialize() {
        instance.initialize()
        instance.onResolution { width, height ->
            val defaultAspectRatio = defaultAspectRatioProvider()

            if (defaultAspectRatio == null) {
                if (width > 0 && height > 0) aspectRatio = width.toFloat() / height
            } else {
                aspectRatio = defaultAspectRatio
            }
        }
        instance.onError { ex ->
            error = if (ex != null) "${ex.errorCodeName}(${ex.errorCode})"
            else null

            if (error != null) onErrorListeners.forEach { it.invoke() }

        }
        instance.onReady { onReadyListeners.forEach { it.invoke() } }
        instance.onBuffering { if (it) error = null }
        instance.onFirstFrame { hasFirstFrame = true }
        instance.onPrepared { }
        instance.onMetadata { metadata = it }
        instance.onCutoff { onCutoffListeners.forEach { it.invoke() } }
        instance.onEnded {
            // 只对回看有意义（直播理论上不会走到媒体末尾）
            if (isCatchup && !isCatchupEnded) {
                isCatchupEnded = true
                catchupEndedAt = System.currentTimeMillis()
            }
        }
        instance.onPosition { pos ->
            positionMs = pos
            durationMs = instance.duration()
        }
    }

    fun release() {
        onReadyListeners.clear()
        onErrorListeners.clear()
        instance.release()
    }
}

@Composable
fun rememberLeanbackVideoPlayerState(
    defaultAspectRatioProvider: () -> Float? = { null },
): LeanbackVideoPlayerState {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val state = remember {
        LeanbackVideoPlayerState(
            LeanbackMedia3VideoPlayer(context, coroutineScope),
            defaultAspectRatioProvider = defaultAspectRatioProvider,
        )
    }

    DisposableEffect(Unit) {
        state.initialize()

        onDispose {
            state.release()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                state.play()
            } else if (event == Lifecycle.Event.ON_STOP) {
                state.pause()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    return state
}
