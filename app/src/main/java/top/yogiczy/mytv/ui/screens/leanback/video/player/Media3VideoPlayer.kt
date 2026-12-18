package top.yogiczy.mytv.ui.screens.leanback.video.player

import android.content.Context
import android.net.Uri
import android.view.SurfaceView
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.util.Util
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DecoderReuseEvaluation
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.rtsp.RtspMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.exoplayer.util.EventLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yogiczy.mytv.ui.utils.SP
import androidx.media3.common.PlaybackException as Media3PlaybackException

@OptIn(UnstableApi::class)
class LeanbackMedia3VideoPlayer(
    private val context: Context,
    private val coroutineScope: CoroutineScope,
) : LeanbackVideoPlayer(coroutineScope) {
    companion object {
        // 内核在播放列表被上游拒绝时会进入阶梯退避（12/25/45/90 秒），
        // 所以重试间隔要能跨过第一个退避窗口：0/3/6/9/12 秒，
        // 最后一次正好落在网关放行之后，短暂拒绝窗口有机会自己恢复，
        // 用户不用手动换台。总等待仍约 12 秒，和原来"十来秒"的体感一致。
        private const val IO_RETRY_MAX = 4
        private const val IO_RETRY_DELAY_MS = 3000L

        // 解码错误自恢复重试上限：坏分片/解码器抖动通常重载即可恢复，
        // 连续两次仍失败才认为设备确实不支持该编码格式
        private const val DECODE_RETRY_MAX = 2
    }

    private val videoPlayer = ExoPlayer.Builder(
        context,
        DefaultRenderersFactory(context).setExtensionRendererMode(EXTENSION_RENDERER_MODE_ON)
    ).build().apply {
        playWhenReady = true
    }

    // 已经出画面后的停更自动重载，不必等满 30s 的加载超时。
    // 窗口要容纳上游抖动：内置网关偶发凭证切换（数秒）与分片续传（数秒）
    // 会叠加，原来的 12s 正好被顶穿，导致正常直播频繁误判卡住、整源重载。
    override val stallTimeoutMs: Long get() = minOf(SP.videoPlayerLoadTimeout, 22_000L)

    private val contentTypeAttempts = mutableMapOf<Int, Boolean>()
    private var updatePositionJob: Job? = null
    // 本机内核启动初期可能短暂返回 403/500（播放列表尚未就绪），
    // 此时内核会在数秒内自行恢复；播放器需要有限次重试而不是直接卡在失败画面。
    private var ioRetryCount = 0
    private var ioRetryJob: Job? = null
    // 解码错误自恢复：计数在换台（prepare countRetry=true）时归零
    private var decodeRetryCount = 0
    private var decodeRetryJob: Job? = null
    // 重试后要从直播边缘起播，避免重播窗口里的旧分片（表现为「播一下又重复一遍」）。
    // 注意：这条规则只对直播成立；回看是 VOD，seekToDefaultPosition 会跳回列表
    // 第一片，正是「回看开头播一下又重播一遍」的原因。
    private var seekLiveOnReady = false
    private var resumePositionMs = 0L

    private fun isCatchupUri(uri: Uri?): Boolean =
        uri?.toString()?.contains("playseek=") == true    @OptIn(UnstableApi::class)
    private fun prepare(
        uri: Uri,
        contentType: Int? = null,
        countRetry: Boolean = true,
        seekLive: Boolean = false,
        resumeAtMs: Long = 0L,
    ) {
        if (countRetry) {
            ioRetryJob?.cancel()
            ioRetryCount = 0
            decodeRetryJob?.cancel()
            decodeRetryCount = 0
            seekLiveOnReady = false
            resumePositionMs = 0L
        }
        seekLiveOnReady = seekLive && !isCatchupUri(uri)
        // 回看(VOD)与暂停场景停用「位置停更重载」检测，防止 30 秒后被误判断流
        cutoffSuppressed = isCatchupUri(uri)
        // 回看重试时保留出错前的播放位置，恢复到原进度而不是从节目开头重播。
        resumePositionMs = if (isCatchupUri(uri) && resumeAtMs > 0L) resumeAtMs else 0L
        val dataSourceFactory =
            DefaultDataSource.Factory(context, DefaultHttpDataSource.Factory().apply {
                setUserAgent(SP.videoPlayerUserAgent)
                setConnectTimeoutMs(SP.videoPlayerLoadTimeout.toInt())
                setReadTimeoutMs(SP.videoPlayerLoadTimeout.toInt())
                setKeepPostFor302Redirects(true)
                setAllowCrossProtocolRedirects(true)
            })

        val mediaItem = MediaItem.fromUri(uri)

        val mediaSource = when (val type = contentType ?: Util.inferContentType(uri)) {
            C.CONTENT_TYPE_HLS -> {
                HlsMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
            }

            C.CONTENT_TYPE_RTSP -> {
                RtspMediaSource.Factory().createMediaSource(mediaItem)
            }

            C.CONTENT_TYPE_OTHER -> {
                ProgressiveMediaSource.Factory(dataSourceFactory).createMediaSource(mediaItem)
            }

            else -> {
                triggerError(
                    PlaybackException.UNSUPPORTED_TYPE.copy(
                        errorCodeName = "${PlaybackException.UNSUPPORTED_TYPE.message}_$type"
                    )
                )
                null
            }
        }

        if (mediaSource != null) {
            contentTypeAttempts[contentType ?: Util.inferContentType(uri)] = true
            // 每次换源都恢复播放状态：回看里暂停过（playWhenReady=false）后
            // 切台/退回直播若不重置，新频道会继承暂停态，画面静止直到重启
            videoPlayer.playWhenReady = true
            videoPlayer.setMediaSource(mediaSource)
            videoPlayer.prepare()
            triggerPrepared()
        }
        updatePositionJob?.cancel()
        updatePositionJob = null
    }

    private val playerListener = object : Player.Listener {
        override fun onVideoSizeChanged(videoSize: VideoSize) {
            triggerResolution(videoSize.width, videoSize.height)
        }

        override fun onRenderedFirstFrame() {
            // 首个画面已上屏：切台/加载提示据此收起
            triggerFirstFrame()
        }

        override fun onPlayerError(ex: Media3PlaybackException) {
            // 直播位置落后：只把播放位置挪到直播边缘即可。
            // 原来这里在 seek 之后又调 prepare() 重建 MediaSource，播放器会从新列表
            // 的第一个分片重新加载，表现为「刚播了几秒又从头播一遍」（首次进频道时
            // 取址较慢、列表已滚动，最容易触发）。同一个 source 不需要 prepare，
            // seekToDefaultPosition 内部会自行刷新时间轴。
            if (ex.errorCode == Media3PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) {
                // 回看列表带 ENDLIST，不是直播窗口；对 VOD 调 seekToDefaultPosition
                // 会回到第一片，把用户选的节目开头重播一遍。
                if (!isCatchupUri(videoPlayer.currentMediaItem?.localConfiguration?.uri)) {
                    videoPlayer.seekToDefaultPosition()
                }
            }
            // 当解析容器不支持时，尝试使用其他解析容器
            else if (ex.errorCode == Media3PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED) {
                val uri = videoPlayer.currentMediaItem?.localConfiguration?.uri
                if (uri != null) {
                    if (contentTypeAttempts[C.CONTENT_TYPE_HLS] != true) {
                        prepare(uri, C.CONTENT_TYPE_HLS)
                    } else if (contentTypeAttempts[C.CONTENT_TYPE_OTHER] != true) {
                        prepare(uri, C.CONTENT_TYPE_OTHER)
                    } else if (contentTypeAttempts[C.CONTENT_TYPE_OTHER] != true) {
                        prepare(uri, C.CONTENT_TYPE_OTHER)
                    } else {
                        triggerError(PlaybackException.UNSUPPORTED_TYPE)
                    }
                }
            } else if (isDecodingError(ex.errorCode)) {
                // 播放中的瞬时解码失败（上游坏分片、解码器抖动）先重载自恢复：
                // 换台再切回能正常看，说明流本身没问题，不该停在错误画面。
                val uri = videoPlayer.currentMediaItem?.localConfiguration?.uri
                if (uri != null && decodeRetryCount < DECODE_RETRY_MAX) {
                    val failedAt = videoPlayer.currentPosition
                    decodeRetryCount += 1
                    decodeRetryJob?.cancel()
                    decodeRetryJob = coroutineScope.launch {
                        delay(IO_RETRY_DELAY_MS * decodeRetryCount)
                        prepare(
                            uri,
                            countRetry = false,
                            seekLive = true,
                            resumeAtMs = failedAt,
                        )
                    }
                    triggerError(null)
                    triggerBuffering(true)
                    return
                }
                // 4K/HEVC/10bit 频道在不支持硬解的设备（如 x86 模拟器）上会解码失败黑屏。
                // 连续重试仍失败才给出明确提示，避免用户误以为是无信号或网络问题。
                triggerError(PlaybackException.DECODER_UNSUPPORTED)
            } else if (isRecoverableIoError(ex.errorCode) && ioRetryCount < IO_RETRY_MAX) {
                // 403/500/连接失败多为内核瞬时未就绪或上游抖动，等内核刷新后重拉播放列表。
                val uri = videoPlayer.currentMediaItem?.localConfiguration?.uri
                if (uri != null) {
                    val failedAt = videoPlayer.currentPosition
                    ioRetryCount += 1
                    ioRetryJob?.cancel()
                    ioRetryJob = coroutineScope.launch {
                        delay(IO_RETRY_DELAY_MS * ioRetryCount)
                        prepare(
                            uri,
                            countRetry = false,
                            seekLive = true,
                            resumeAtMs = failedAt,
                        )
                    }
                    triggerError(null)
                    triggerBuffering(true)
                    return
                }
                triggerError(PlaybackException(ex.errorCodeName, ex.errorCode))
            } else {
                triggerError(
                    PlaybackException(ex.errorCodeName, ex.errorCode)
                )
            }
        }

        private fun isRecoverableIoError(code: Int): Boolean = when (code) {
            Media3PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
            Media3PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            Media3PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
            Media3PlaybackException.ERROR_CODE_IO_UNSPECIFIED -> true

            else -> false
        }

        private fun isDecodingError(code: Int): Boolean = when (code) {
            Media3PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
            Media3PlaybackException.ERROR_CODE_DECODING_FAILED,
            Media3PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
            Media3PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED -> true

            else -> false
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_BUFFERING) {
                triggerError(null)
                triggerBuffering(true)
            } else if (playbackState == Player.STATE_READY) {
                // IO 重试后 source 是从列表开头建立的：直播挪到边缘，
                // 回看恢复到出错前的进度，两者都不能从第一片重播。
                if (resumePositionMs > 0L) {
                    val target = resumePositionMs
                    resumePositionMs = 0L
                    videoPlayer.seekTo(target)
                } else if (seekLiveOnReady) {
                    seekLiveOnReady = false
                    videoPlayer.seekToDefaultPosition()
                }
                triggerReady()

                updatePositionJob?.cancel()
                updatePositionJob = coroutineScope.launch {
                    triggerCurrentPosition(-1)
                    while (true) {
                        val pos = videoPlayer.currentPosition
                        triggerPosition(pos)
                        // 回看(VOD)与用户暂停时位置本就不变化，「停更重载」检测只对
                        // 正在播放的直播有意义，否则回看/暂停 30 秒后被误判断流换源。
                        cutoffSuppressed = isCatchupUri(
                            videoPlayer.currentMediaItem?.localConfiguration?.uri
                        ) || !videoPlayer.playWhenReady
                        triggerCurrentPosition(pos)
                        delay(500)
                    }
                }
            }

            if (playbackState != Player.STATE_BUFFERING) {
                triggerBuffering(false)
            }

            if (playbackState == Player.STATE_ENDED) {
                // VOD 播放到末尾（回看播完，画面停在最后一帧）：通知上层做结束提示
                triggerEnded()
            }
        }
    }

    private val metadataListener = @UnstableApi object : AnalyticsListener {
        override fun onVideoInputFormatChanged(
            eventTime: AnalyticsListener.EventTime,
            format: Format,
            decoderReuseEvaluation: DecoderReuseEvaluation?,
        ) {
            metadata = metadata.copy(
                videoMimeType = format.sampleMimeType ?: "",
                videoWidth = format.width,
                videoHeight = format.height,
                videoColor = format.colorInfo?.toLogString() ?: "",
                // TODO 帧率、比特率目前是从tag中获取，有的返回空，后续需要实时计算
                videoFrameRate = format.frameRate,
                videoBitrate = format.bitrate,
            )
            triggerMetadata(metadata)
        }

        override fun onVideoDecoderInitialized(
            eventTime: AnalyticsListener.EventTime,
            decoderName: String,
            initializedTimestampMs: Long,
            initializationDurationMs: Long,
        ) {
            metadata = metadata.copy(videoDecoder = decoderName)
            triggerMetadata(metadata)
        }

        override fun onAudioInputFormatChanged(
            eventTime: AnalyticsListener.EventTime,
            format: Format,
            decoderReuseEvaluation: DecoderReuseEvaluation?,
        ) {
            metadata = metadata.copy(
                audioMimeType = format.sampleMimeType ?: "",
                audioChannels = format.channelCount,
                audioSampleRate = format.sampleRate,
            )
            triggerMetadata(metadata)
        }

        override fun onAudioDecoderInitialized(
            eventTime: AnalyticsListener.EventTime,
            decoderName: String,
            initializedTimestampMs: Long,
            initializationDurationMs: Long,
        ) {
            metadata = metadata.copy(audioDecoder = decoderName)
            triggerMetadata(metadata)
        }
    }

    private val eventLogger = EventLogger()

    override fun initialize() {
        super.initialize()
        videoPlayer.addListener(playerListener)
        videoPlayer.addAnalyticsListener(metadataListener)
        videoPlayer.addAnalyticsListener(eventLogger)
    }

    override fun release() {
        videoPlayer.removeListener(playerListener)
        videoPlayer.removeAnalyticsListener(metadataListener)
        videoPlayer.removeAnalyticsListener(eventLogger)
        videoPlayer.release()
        super.release()
    }

    @UnstableApi
    override fun prepare(url: String) {
        contentTypeAttempts.clear()
        prepare(Uri.parse(url))
    }

    override fun stop() {
        ioRetryJob?.cancel()
        ioRetryJob = null
        ioRetryCount = 0
        updatePositionJob?.cancel()
        updatePositionJob = null
        // 播放中切走时最后一次布防的「停更重载」定时器还在跑：stop 后位置不再变化，
        // 定时器会在 stallTimeout 后误触发 onCutoff，上层重放同一地址——
        // 网页源(webview://)表现为“加载完播放后又重新加载一次”。必须一并撤销。
        cutoffTimeoutJob?.cancel()
        cutoffTimeoutJob = null
        runCatching {
            videoPlayer.stop()
            videoPlayer.clearMediaItems()
        }
        triggerError(null)
        triggerBuffering(false)
    }

    override fun play() {
        videoPlayer.play()
    }

    override fun pause() {
        videoPlayer.pause()
    }

    override fun seekTo(positionMs: Long) {
        videoPlayer.seekTo(positionMs)
        triggerPosition(positionMs)
    }

    override fun duration(): Long =
        videoPlayer.duration.takeIf { it > 0 && it != C.TIME_UNSET } ?: 0L

    override fun currentPositionMs(): Long =
        videoPlayer.currentPosition.takeIf { it >= 0 } ?: 0L

    override fun isPlaying(): Boolean = videoPlayer.isPlaying

    override fun setVideoSurfaceView(surfaceView: SurfaceView) {
        videoPlayer.setVideoSurfaceView(surfaceView)
    }
}