package top.yogiczy.mytv.ui.screens.leanback.video.player

import android.view.SurfaceView
import androidx.media3.common.PlaybackException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yogiczy.mytv.ui.utils.SP
import top.yogiczy.mytv.utils.Loggable

abstract class LeanbackVideoPlayer(
    private val coroutineScope: CoroutineScope,
) : Loggable() {
    private var loadTimeoutJob: Job? = null
    // protected：子类 stop() 时需要撤销已布防的停更定时器，否则误触发 onCutoff 重放同一地址
    protected var cutoffTimeoutJob: Job? = null
    private var currentPosition = -1L

    /**
     * 「位置停更」断流检测的抑制开关：回看(VOD)暂停/播放位置本就不变化，
     * 用户暂停直播也一样，这些场景必须停用检测，否则 30 秒后被误判断流强制换源。
     */
    @Volatile
    protected var cutoffSuppressed: Boolean = false

    /**
     * 直播"位置停更"多久判定卡住并自动重载。
     * 播放器加载超时默认是 30s（要给冷启动留余量），但已经出画面后
     * 再停 30s 才恢复太慢；子类可给运行中停更单独设更短的窗口。
     */
    protected open val stallTimeoutMs: Long get() = SP.videoPlayerLoadTimeout

    protected var metadata = Metadata()

    open fun initialize() {
        clearAllListeners()
    }

    open fun release() {
        clearAllListeners()
    }

    abstract fun prepare(url: String)

    /** 停止当前媒体播放（切换到 WebView 网页源时调用，避免后台继续占资源/出声） */
    open fun stop() {}

    abstract fun play()

    abstract fun pause()

    abstract fun setVideoSurfaceView(surfaceView: SurfaceView)

    /** 跳转到指定位置（回看 VOD 用） */
    open fun seekTo(positionMs: Long) {}

    /** 当前媒体总时长（毫秒），未知返回 0 */
    open fun duration(): Long = 0L

    /** 当前播放位置（毫秒） */
    open fun currentPositionMs(): Long = 0L

    /** 是否正在播放 */
    open fun isPlaying(): Boolean = false

    private val onPositionListeners = mutableListOf<(Long) -> Unit>()

    protected fun triggerPosition(positionMs: Long) {
        onPositionListeners.forEach { it(positionMs) }
    }

    fun onPosition(listener: (Long) -> Unit) {
        onPositionListeners.add(listener)
    }

    private val onResolutionListeners = mutableListOf<(width: Int, height: Int) -> Unit>()
    private val onErrorListeners = mutableListOf<(error: PlaybackException?) -> Unit>()
    private val onReadyListeners = mutableListOf<() -> Unit>()
    private val onBufferingListeners = mutableListOf<(buffering: Boolean) -> Unit>()
    private val onPreparedListeners = mutableListOf<() -> Unit>()
    private val onMetadataListeners = mutableListOf<(metadata: Metadata) -> Unit>()
    private val onCutoffListeners = mutableListOf<() -> Unit>()
    private val onFirstFrameListeners = mutableListOf<() -> Unit>()
    private val onEndedListeners = mutableListOf<() -> Unit>()

    private fun clearAllListeners() {
        onResolutionListeners.clear()
        onErrorListeners.clear()
        onReadyListeners.clear()
        onBufferingListeners.clear()
        onPreparedListeners.clear()
        onMetadataListeners.clear()
        onCutoffListeners.clear()
        onFirstFrameListeners.clear()
        onPositionListeners.clear()
        onEndedListeners.clear()
    }

    protected fun triggerResolution(width: Int, height: Int) {
        onResolutionListeners.forEach { it(width, height) }
    }

    protected fun triggerError(error: PlaybackException?) {
        onErrorListeners.forEach { it(error) }
        if(error != PlaybackException.LOAD_TIMEOUT) {
            loadTimeoutJob?.cancel()
            loadTimeoutJob = null
        }
    }

    protected fun triggerReady() {
        onReadyListeners.forEach { it() }
        loadTimeoutJob?.cancel()
    }

    protected fun triggerBuffering(buffering: Boolean) {
        onBufferingListeners.forEach { it(buffering) }
    }

    protected fun triggerPrepared() {
        onPreparedListeners.forEach { it() }
        loadTimeoutJob?.cancel()
        loadTimeoutJob = coroutineScope.launch {
            delay(SP.videoPlayerLoadTimeout)
            triggerError(PlaybackException.LOAD_TIMEOUT)
        }
        cutoffTimeoutJob?.cancel()
        cutoffTimeoutJob = null
        // 新源的播放位置从 -1 开始。若不重置，上一次停更的位置恰好也是 -1 时
        // triggerCurrentPosition 会认为"位置没变化"而不布防，卡住后永远不会自愈。
        currentPosition = -1L
    }

    protected fun triggerMetadata(metadata: Metadata) {
        onMetadataListeners.forEach { it(metadata) }
    }

    protected fun triggerFirstFrame() {
        onFirstFrameListeners.forEach { it() }
    }

    protected fun triggerCurrentPosition(newPosition: Long) {
        if (cutoffSuppressed) {
            // 暂停/回看时位置本来就不动，必须撤掉已布防的停更定时器，
            // 否则恢复播放前的那一刻会误触发一次重载。
            cutoffTimeoutJob?.cancel()
            cutoffTimeoutJob = null
            currentPosition = newPosition
            return
        }
        if (currentPosition != newPosition) {
            cutoffTimeoutJob?.cancel()
            cutoffTimeoutJob = coroutineScope.launch {
                delay(stallTimeoutMs)
                onCutoffListeners.forEach { it() }
            }
        }
        currentPosition = newPosition
    }

    fun onResolution(listener: (width: Int, height: Int) -> Unit) {
        onResolutionListeners.add(listener)
    }

    fun onError(listener: (error: PlaybackException?) -> Unit) {
        onErrorListeners.add(listener)
    }

    fun onReady(listener: () -> Unit) {
        onReadyListeners.add(listener)
    }

    fun onBuffering(listener: (buffering: Boolean) -> Unit) {
        onBufferingListeners.add(listener)
    }

    fun onPrepared(listener: () -> Unit) {
        onPreparedListeners.add(listener)
    }

    fun onMetadata(listener: (metadata: Metadata) -> Unit) {
        onMetadataListeners.add(listener)
    }

    fun onCutoff(listener: () -> Unit) {
        onCutoffListeners.add(listener)
    }

    /** 首帧已渲染：用于区分「切换中还没画面」和「已在播」 */
    fun onFirstFrame(listener: () -> Unit) {
        onFirstFrameListeners.add(listener)
    }

    /** 播放到媒体末尾（回看 VOD 播完）：用于「回看结束」提示与返回键交互 */
    fun onEnded(listener: () -> Unit) {
        onEndedListeners.add(listener)
    }

    protected fun triggerEnded() {
        onEndedListeners.forEach { it() }
    }

    data class PlaybackException(
        val errorCodeName: String,
        val errorCode: Int,
    ) : Exception(errorCodeName) {
        companion object {
            val UNSUPPORTED_TYPE =
                PlaybackException("UNSUPPORTED_TYPE", 10002)
            val LOAD_TIMEOUT =
                PlaybackException("LOAD_TIMEOUT", 10003)
            val DECODER_UNSUPPORTED =
                PlaybackException("设备不支持该频道解码(4K/HEVC)", 10004)
        }
    }

    /** 元数据 */
    data class Metadata(
        /** 视频编码 */
        val videoMimeType: String = "",
        /** 视频宽度 */
        val videoWidth: Int = 0,
        /** 视频高度 */
        val videoHeight: Int = 0,
        /** 视频颜色 */
        val videoColor: String = "",
        /** 视频帧率 */
        val videoFrameRate: Float = 0f,
        /** 视频比特率 */
        val videoBitrate: Int = 0,
        /** 视频解码器 */
        val videoDecoder: String = "",

        /** 音频编码 */
        val audioMimeType: String = "",
        /** 音频通道 */
        val audioChannels: Int = 0,
        /** 音频采样率 */
        val audioSampleRate: Int = 0,
        /** 音频解码器 */
        val audioDecoder: String = "",
    )
}