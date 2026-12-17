package top.yogiczy.mytv.ui.screens.leanback.video.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.graphics.Rect
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import java.io.ByteArrayInputStream
import org.json.JSONObject

/**
 * webview:// 网页播放：把网页当作视频源加载。
 *
 * - 使用不可获取焦点的 WebView，遥控器方向键/确定键/返回键始终留在 Compose 主界面，
 *   保证频道列表、换台、设置等操作正常；
 * - 注入脚本把页面里的 video 强制铺满整个屏幕（全屏、隐藏页面其他区域），
 *   不依赖网页自身的全屏按钮，也不使用系统自定义全屏 View（避免盖住应用内面板）；
 * - 面板/设置等覆盖层显示时隐藏 WebView，避免真实 View 盖住 Compose 面板；
 * - 退出页面（切台/销毁）时释放 WebView。
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LeanbackWebViewPlayer(
    url: String,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
    clipStartFraction: Float = 0f,
    /** 网页视频真实尺寸上报（宽、高）：网页源不经 Media3，菜单面板用它显示当前分辨率 */
    onVideoInfo: (width: Int, height: Int) -> Unit = { _, _ -> },
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            NonFocusableWebView(ctx).apply {
                setBackgroundColor(Color.BLACK)
                isFocusable = false
                isFocusableInTouchMode = false
                descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS

                CookieManager.getInstance().let { cookieManager ->
                    cookieManager.setAcceptCookie(true)
                    cookieManager.setAcceptThirdPartyCookies(this, true)
                }

                settings.apply {
                    // 使用桌面浏览器 UA，避免 yangshipin.cn/tv 等电视版网页被重定向到手机首页
                    userAgentString = DESKTOP_UA
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    setSupportZoom(false)
                    builtInZoomControls = false
                    cacheMode = WebSettings.LOAD_DEFAULT
                    // 不加载网页图片：播放页里的图片（海报/缩略图/广告位）只会和
                    // 视频流抢带宽，低带宽下自适应码率会掉到 360P 且起播更慢；
                    // 页面本身已被全屏视频/黑屏遮罩盖住，图片毫无用处。
                    loadsImagesAutomatically = false
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                        // 尽早在页面脚本执行前注入： hls.js 构造器挂钩必须赶在
                        // 播放器初始化(new Hls(...))之前生效，晚了只能管到下次重建
                        runCatching { view?.evaluateJavascript(FULLSCREEN_AUTOPLAY_JS, null) }
                        // 新一次页面加载：清掉上次的 m3u8 捕获，重排无信号自播检查
                        (view as? NonFocusableWebView)?.resetForNewPage()
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        view?.clearFocus()
                        runCatching { view?.evaluateJavascript(FULLSCREEN_AUTOPLAY_JS, null) }
                    }

                    override fun onPageCommitVisible(view: WebView?, url: String?) {
                        super.onPageCommitVisible(view, url)
                        runCatching { view?.evaluateJavascript(FULLSCREEN_AUTOPLAY_JS, null) }
                    }

                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?,
                    ): WebResourceResponse? {
                        // 参考轻量网页电视的做法：拦截常见的统计/广告脚本域名，
                        // 这类请求对播放页面无用却拖慢加载与换台速度。
                        val host = request?.url?.host?.lowercase() ?: return null
                        if (AD_BLOCK_HOSTS.any { host == it || host.endsWith(".$it") }) {
                            return WebResourceResponse(
                                "text/plain", "utf-8", ByteArrayInputStream(ByteArray(0))
                            )
                        }
                        // 顺带捕获页面自己请求的首个 m3u8（主清单先于媒体清单到达）：
                        // 部分频道（实测 CCTV8）页面播放器初始化失败永远不起播，
                        // 但流地址本身有效，30s 无画面时用页面 Hls 构造器自播兜底。
                        val u = request.url.toString()
                        if (pendingM3u8Url == null &&
                            u.startsWith("http") && u.contains(".m3u8")
                        ) {
                            pendingM3u8Url = u
                        }
                        return null
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?,
                    ): Boolean = false
                }
                // 网页自己请求的全屏不交给系统 View，统一由注入脚本在页面内铺满，
                // 否则系统全屏 View 会挂在 Activity 顶层，压住频道列表/设置面板。
                webChromeClient = object : WebChromeClient() {
                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                        runCatching { callback?.onCustomViewHidden() }
                    }
                }
                infoBridge.callback = onVideoInfo
                tag = url
                setOverlayHidden(hidden)
                setClipStartFraction(clipStartFraction)
                loadUrl(url)
            }
        },
        update = { webView ->
            val loaded = webView.tag as? String
            if (loaded != url) {
                webView.tag = url
                webView.loadUrl(url)
            }
            webView.infoBridge.callback = onVideoInfo
            webView.setOverlayHidden(hidden)
            webView.setClipStartFraction(clipStartFraction)
        },
        onRelease = { webView ->
            runCatching {
                webView.stopLoading()
                (webView.parent as? ViewGroup)?.removeView(webView)
                webView.destroy()
            }
        },
    )
}

/** 网页 → 原生 的轻量桥：只上报视频尺寸，无任何可被页面调用的控制能力 */
private class WebInfoBridge : Handler(Looper.getMainLooper()) {
    var callback: (width: Int, height: Int) -> Unit = { _, _ -> }

    @JavascriptInterface
    fun onVideoInfo(width: Int, height: Int) {
        post { callback(width, height) }
    }
}

/** 常见统计/广告域名：只做拦截加快加载，不影响播放器页面核心资源 */
private val AD_BLOCK_HOSTS = arrayOf(
    "doubleclick.net",
    "googlesyndication.com",
    "googleadservices.com",
    "google-analytics.com",
    "googletagmanager.com",
    "scorecardresearch.com",
    "cnzz.com",
    "hm.baidu.com",
    "pos.baidu.com",
    "mmstat.com",
    "aldwx.com",
)

/** 永不抢占焦点、不消费触摸的 WebView：遥控器按键与鼠标点击全部交给 Compose 主界面处理 */
private class NonFocusableWebView(context: Context) : WebView(context) {
    private var clipStartFraction: Float = 0f

    /**
     * 页面本次加载中捕获的首个 m3u8 地址（主清单）。shouldInterceptRequest 在
     * IO 线程写、主线程读，用 @Volatile。部分频道页面播放器初始化失败不起播，
     * 这个地址就是自播兜底的流来源。
     */
    @Volatile
    var pendingM3u8Url: String? = null

    /** 页面加载代次：换台后旧的自播检查回调作废 */
    private var pageGen = 0

    fun resetForNewPage() {
        pendingM3u8Url = null
        pageGen++
        val gen = pageGen
        postDelayed({
            if (gen == pageGen && isAttachedToWindow) trySelfPlay()
        }, SELF_PLAY_DELAY_MS)
    }

    /** 起播 30s 仍无画面且页面请求过 m3u8 → 调用页面内自播兜底 */
    private fun trySelfPlay() {
        val u = pendingM3u8Url ?: return
        val js = "(function(){try{return window.__mytvSelfPlay ? " +
            "window.__mytvSelfPlay(${JSONObject.quote(u)}) : 'no-fn';}catch(e){return 'err';}})()"
        runCatching { evaluateJavascript(js, null) }
    }

    /** 网页视频尺寸上报桥：构造时注册，页面 JS 可通过 window.__mytvNative 调用 */
    val infoBridge = WebInfoBridge().also {
        runCatching { addJavascriptInterface(it, "__mytvNative") }
    }

    fun setClipStartFraction(fraction: Float) {
        clipStartFraction = fraction.coerceIn(0f, 1f)
        applyClipBounds()
    }

    fun applyClipBounds() {
        if (width <= 0 || height <= 0) return
        clipBounds = if (clipStartFraction <= 0f) null
        else Rect((width * clipStartFraction).toInt(), 0, width, height)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        applyClipBounds()
    }

    override fun requestFocus(direction: Int, previouslyFocusedRect: Rect?): Boolean = false

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean = false

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean = false

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean {
        // 触摸一律放行给 Compose 主界面：否则网页会吃掉鼠标点击，
        // 导致点击屏幕无法弹出频道列表，也与遥控器按键行为不一致。
        // 不能设 INVISIBLE 隐藏覆盖层，否则 Android 会清掉焦点且网页视频停止播放。
        return false
    }
}

/** 设置/快捷面板等全屏覆盖层显示时才隐藏 WebView；频道列表面板改用 clipBounds 只保留右侧画面 */
private fun NonFocusableWebView.setOverlayHidden(hidden: Boolean) {
    visibility = if (hidden) View.INVISIBLE else View.VISIBLE
    if (!hidden) applyClipBounds()
}

private const val DESKTOP_UA =
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"

/** 页面起播无画面时，等待多久后用捕获的 m3u8 尝试自播兜底 */
private const val SELF_PLAY_DELAY_MS = 30_000L

/**
 * 强制全屏 + 自动播放：
 * 1. 把页面中最佳的视频元素设为 fixed 铺满整个视口（100vw x 100vh，z-index 最高）；
 * 2. 清除祖先链上可能影响 fixed 定位的 transform / overflow / filter / containment；
 * 3. 自动调用 play()，并周期检查（单页应用切换视频、重新渲染后可自动恢复全屏）；
 * 4. 保留 video 控件属性可点，但整体铺满画面。
 */
private const val FULLSCREEN_AUTOPLAY_JS = """
(function() {
  if (window.__mytvFullscreenHooked) return;
  window.__mytvFullscreenHooked = true;

  var BASE_CSS = 'html,body{margin:0 !important;padding:0 !important;overflow:hidden !important;background:#000 !important;' +
    'width:100% !important;height:100% !important;min-width:0 !important;max-width:none !important;}';
  // 不能依赖 100%：央视网桌面页 body 有 min-width:1240px，会把布局视口撑宽，
  // 导致 fixed 的 100% 比实际可见屏幕大，画面右侧/底部超出屏幕。
  // 统一用可见视口（visualViewport）的 CSS 像素精确设置宽高。
  var FULL_CSS = 'position:fixed !important;left:0 !important;top:0 !important;right:auto !important;bottom:auto !important;' +
    'max-width:none !important;max-height:none !important;' +
    'min-width:0 !important;min-height:0 !important;margin:0 !important;padding:0 !important;' +
    'border:0 !important;outline:none !important;object-fit:contain !important;' +
    'background:#000 !important;z-index:2147483647 !important;transform:none !important;' +
    'opacity:1 !important;visibility:visible !important;display:block !important;';
  // 隐藏 CNTV/央视频播放器的加载占位层（灰底播放图标/loading 图），未出画面时保持黑屏
  var HIDE_OVERLAY_CSS = 'div[id^="poster_"],div[id^="poster_playbtn_"],div[id^="loading_"]' +
    '{display:none !important;visibility:hidden !important;opacity:0 !important;}';

  function visibleViewport() {
    var vv = window.visualViewport;
    var w = (vv && vv.width > 0) ? vv.width : window.innerWidth;
    var h = (vv && vv.height > 0) ? vv.height : window.innerHeight;
    return {
      w: Math.max(1, Math.floor(w)),
      h: Math.max(1, Math.floor(h))
    };
  }

  function applyViewportSize(el, vp) {
    if (!el) return;
    el.style.setProperty('left', '0', 'important');
    el.style.setProperty('top', '0', 'important');
    el.style.setProperty('right', 'auto', 'important');
    el.style.setProperty('bottom', 'auto', 'important');
    el.style.setProperty('width', vp.w + 'px', 'important');
    el.style.setProperty('height', vp.h + 'px', 'important');
  }

  // 样式文本只计算一次并缓存。切勿在每次 apply() 都重写 style.textContent：
  // 重写 textContent 属于 childList DOM 变更，会触发下面监听 documentElement 的
  // MutationObserver，再次调用 apply()，形成自触发的无限微任务循环——
  // 渲染主线程被占满（CPU 持续 100%），页面永远不出画面、CDP 也无响应，表现为永久黑屏。
  var CSS_TEXT = null;
  function fullCssText() {
    if (CSS_TEXT === null) {
      CSS_TEXT = BASE_CSS + HIDE_OVERLAY_CSS +
        '#__mytv_fs_black{position:fixed !important;left:0 !important;top:0 !important;right:auto !important;bottom:auto !important;' +
        'background:#000 !important;z-index:2147483646 !important;display:none;pointer-events:none !important;' +
        'align-items:center !important;justify-content:center !important;}' +
        // 黑屏等待期间的加载提示：首帧出来后随黑屏遮罩一起隐藏
        '#__mytv_fs_loading_tip{color:#e8e8e8 !important;' +
        'font:500 30px/1.5 -apple-system,BlinkMacSystemFont,"Microsoft YaHei",sans-serif !important;' +
        'text-align:center !important;text-shadow:0 2px 10px rgba(0,0,0,.9) !important;letter-spacing:1px !important;}' +
        'video.__mytv_fs_video{' + FULL_CSS + '}' +
        // 视频首帧出来前隐藏 video 自身渲染的灰底播放占位图，保持黑屏
        'video.__mytv_fs_video.__mytv_fs_loading{opacity:0 !important;}';
    }
    return CSS_TEXT;
  }

  function ensureStyle() {
    var style = document.getElementById('__mytv_fs_style');
    if (!style) {
      style = document.createElement('style');
      style.id = '__mytv_fs_style';
      (document.head || document.documentElement).appendChild(style);
    }
    // 仅当内容确实不同才写入，避免无意义 DOM 变更触发 MutationObserver
    if (style.textContent !== fullCssText()) style.textContent = fullCssText();
    if (!document.getElementById('__mytv_fs_black')) {
      var bg = document.createElement('div');
      bg.id = '__mytv_fs_black';
      if (!document.getElementById('__mytv_fs_loading_tip')) {
        var tip = document.createElement('div');
        tip.id = '__mytv_fs_loading_tip';
        tip.textContent = '正在加载频道…';
        bg.appendChild(tip);
      }
      (document.documentElement || document.body).appendChild(bg);
    }
  }

  function setBlackOverlay(show, audioStarted, noSignal) {
    var bg = document.getElementById('__mytv_fs_black');
    if (!bg) return;
    if (bg.__mytvShown !== show) {
      bg.__mytvShown = show;
      // flex 让内部"正在加载频道…"提示在黑屏遮罩中居中
      bg.style.setProperty('display', show ? 'flex' : 'none', 'important');
    }
    // 提示语按实际状态分层：
    // - 无信号（起播 30s 仍从未出帧）：频道未提供节目（央视 1/8/10 套等页面
    //   播放器不初始化流），引导用户换台，避免无限等待"正在加载"；
    // - 音频已开始播放但画面尚未解码：如实反映"声音已就绪"；
    // - 其余：普通加载中。
    var tip = document.getElementById('__mytv_fs_loading_tip');
    if (tip) {
      var txt = noSignal ? '该频道暂无节目信号，请切换其他频道'
        : (audioStarted ? '声音已就绪，画面加载中…' : '正在加载频道…');
      if (tip.textContent !== txt) tip.textContent = txt;
    }
  }

  function pickVideo() {
    var videos = document.querySelectorAll('video');
    var best = null, bestScore = -1;
    for (var i = 0; i < videos.length; i++) {
      var v = videos[i];
      var rect = v.getBoundingClientRect ? v.getBoundingClientRect() : {width:0,height:0};
      var score = 0;
      if (!v.paused && v.readyState > 0) score += 4;
      if (!v.paused) score += 2;
      if (v.readyState > 0) score += 1;
      if (v.videoWidth > 0) score += 2;
      if (v.currentSrc || v.src) score += 1;
      score += Math.min(rect.width * rect.height / 100000, 1.5);
      if (score > bestScore) { bestScore = score; best = v; }
    }
    return best;
  }

  function clearAncestors(v) {
    var el = v && v.parentElement;
    while (el && el !== document.documentElement) {
      try {
        el.style.setProperty('transform', 'none', 'important');
        el.style.setProperty('filter', 'none', 'important');
        el.style.setProperty('perspective', 'none', 'important');
        el.style.setProperty('contain', 'none', 'important');
        el.style.setProperty('clip-path', 'none', 'important');
        el.style.setProperty('backdrop-filter', 'none', 'important');
        el.style.setProperty('overflow', 'visible', 'important');
        el.style.setProperty('max-width', 'none', 'important');
        el.style.setProperty('max-height', 'none', 'important');
        // 清除祖先的层叠上下文（如央视网 #player z-index:2 限制了 video 的 z-index，
        // 导致页面顶部导航盖在视频上方），否则 video 无法盖住整页
        el.style.setProperty('z-index', 'auto', 'important');
        el.style.setProperty('opacity', '1', 'important');
        el.style.setProperty('will-change', 'auto', 'important');
        el.style.setProperty('isolation', 'auto', 'important');
        el.style.setProperty('mix-blend-mode', 'normal', 'important');
      } catch (e) {}
      el = el.parentElement;
    }
  }

  var applying = false;
  // 上次 apply 的关键状态：全部一致时跳过所有 DOM 写入。否则定时器、
  // MutationObserver、timeupdate 会反复触发无效的 style 写入与重排，
  // 在低配盒子上白白占用 CPU，造成播放前中期卡顿。
  var lastBest = null, lastVpW = -1, lastVpH = -1, lastFrame = false, lastPlaying = false;
  // 卡顿防抖状态：直播流会周期性短暂缓冲（readyState 4→1→4，采样约每 30s 一次），
  // 若每次断流都立即打回黑屏提示，画面会不停闪烁，看起来像"页面在不停地重新载入"。
  // 规则：首帧从未出现时立即弹遮罩（保持启动加载提示不变）；
  // 首帧出现后，断流需持续 2.5s 才弹遮罩，画面恢复则立即收起。
  var everFrame = false, lastFrameOkAt = Date.now();
  // 注入时刻：无信号看门狗的计时起点（换台=整页重新加载，天然重置）
  var scriptStart = Date.now();

  // 首帧是否已解码：必须每次实时计算，不能读缓存标记——
  // 否则标记只会在完整 apply 里写入，而稳定态恰好跳过完整 apply，
  // 首帧就绪的跃迁永远无法被发现，画面会永久停在黑屏。
  function frameReady(v) { return !!v && v.readyState >= 2 && v.videoWidth > 0; }

  function reportVideoInfo(best) {
    try {
      var bw = best ? (best.videoWidth || 0) : 0;
      var bh = best ? (best.videoHeight || 0) : 0;
      if (bw !== window.__mytvLastW || bh !== window.__mytvLastH) {
        window.__mytvLastW = bw;
        window.__mytvLastH = bh;
        if (window.__mytvNative && window.__mytvNative.onVideoInfo) {
          window.__mytvNative.onVideoInfo(bw, bh);
        }
      }
    } catch (e) {}
  }

  // 无信号自播兜底：部分频道（实测 CCTV8）页面的 hlsp2p 播放器初始化失败，
  // video 只挂了个空 blob 永远 paused。原生侧在 shouldInterceptRequest 里
  // 捕获了页面自己请求过的首个 m3u8（流本身可正常下载），起播 30s 仍无画面
  // 时由原生回调此函数，用页面现成的 Hls 构造器自行起播。
  window.__mytvSelfPlay = function(url) {
    try {
      if (everFrame || window.__mytvSelfPlayed) return 'skip';
      if (!window.Hls || !window.Hls.isSupported()) return 'no-hls';
      var v = document.querySelector('video');
      if (!v) return 'no-video';
      window.__mytvSelfPlayed = true;
      window.__mytvSelfUrl = url;
      var h = new window.Hls();
      h.loadSource(url);
      h.attachMedia(v);
      if (window.Hls.Events && window.Hls.Events.MANIFEST_PARSED) {
        h.on(window.Hls.Events.MANIFEST_PARSED, function() { try { v.play(); } catch (e) {} });
      }
      // 致命错误自动恢复：网络错误重启加载，媒体错误重置解码，
      // 其余销毁实例 5 秒后重建一次，避免自播通道一断就死
      if (window.Hls.Events && window.Hls.Events.ERROR) {
        h.on(window.Hls.Events.ERROR, function(evt, data) {
          try {
            if (!data || !data.fatal) return;
            if (data.type === window.Hls.ErrorTypes.NETWORK_ERROR) h.startLoad();
            else if (data.type === window.Hls.ErrorTypes.MEDIA_ERROR) h.recoverMediaError();
            else {
              h.destroy();
              window.__mytvSelfPlayed = false;
              setTimeout(function() { window.__mytvSelfPlay(window.__mytvSelfUrl); }, 5000);
            }
          } catch (e) {}
        });
      }
      window.__mytvHlsLast = h;
      setTimeout(apply, 500);
      return 'ok';
    } catch (e) { return 'err:' + e; }
  };

  function apply() {
    // 防止 MutationObserver 与定时器的重入调用叠加；apply 内部会改动 DOM/class/style，
    // 这些变更会被 observer 捕获后再次回调 apply，必须串行化。
    if (applying) return;
    applying = true;
    try {
      ensureStyle();
      var vp = visibleViewport();
      var best = pickVideo();
      var playing = !!best && !best.paused && best.currentTime > 0;
      var frameNow = frameReady(best);
      reportVideoInfo(best);
      // 卡顿防抖计算 + 遮罩显隐。必须放在「稳定态跳过」之前执行：
      // 卡顿持续期间关键状态全部不变，若先走跳过，遮罩永远无法弹出/收起
      var nowMs = Date.now();
      if (frameNow) { everFrame = true; lastFrameOkAt = nowMs; }
      // 卡顿防抖：首帧后断流持续 4s 才弹提示（短暂缓冲保持画面定格）；
      // 无信号看门狗：45s 仍从未出帧 → 判定频道无节目，提示换台。
      // （30s 时已先尝试原生侧的自播兜底 __mytvSelfPlay，成功则不会走到这里）
      var stallLong = !frameNow && (!everFrame || nowMs - lastFrameOkAt > 4000);
      var noSignal = !everFrame && nowMs - scriptStart > 45000;
      if (best) {
        // 短暂缓冲期间保持 video 可见（画面定格），不再切换 opacity 造成黑闪
        if (stallLong) {
          if (!best.classList.contains('__mytv_fs_loading')) best.classList.add('__mytv_fs_loading');
        } else if (best.classList.contains('__mytv_fs_loading')) {
          best.classList.remove('__mytv_fs_loading');
        }
      }
      setBlackOverlay(stallLong, playing, noSignal);
      // 关键状态没变化就不再碰 DOM（只需这一次轻量读取）
      if (best === lastBest && vp.w === lastVpW && vp.h === lastVpH &&
          frameNow === lastFrame && playing === lastPlaying) {
        return;
      }
      lastBest = best; lastVpW = vp.w; lastVpH = vp.h;
      lastFrame = frameNow; lastPlaying = playing;
      applyViewportSize(document.getElementById('__mytv_fs_black'), vp);
      var videos = document.querySelectorAll('video');
      for (var i = 0; i < videos.length; i++) {
        var v = videos[i];
        if (v === best) {
          if (!v.classList.contains('__mytv_fs_video')) v.classList.add('__mytv_fs_video');
          applyViewportSize(v, vp);
          v.setAttribute('playsinline', '');
          v.setAttribute('webkit-playsinline', '');
          v.setAttribute('x5-playsinline', 'true');
          // 荔枝网/江苏台页面为绕过自动播放限制会先把视频静音（volume=0），
          // 并把解除静音绑在播放器按钮上；电视端触摸被主界面接管，按钮永远点不到。
          // 直接强制取消静音并恢复音量，同时由定时轮询兜住页面脚本重复置零。
          v.defaultMuted = false;
          v.muted = false;
          if (v.volume !== 1) v.volume = 1;
          // 去掉 poster 与默认控件，避免加载瞬间显示灰底播放按钮占位图
          if (v.hasAttribute('poster')) v.removeAttribute('poster');
          if (v.poster) v.poster = '';
          if (v.controls) v.controls = false;
          if (!v.__mytvFrameListeners) {
            v.__mytvFrameListeners = true;
            var evts = ['loadeddata', 'canplay', 'playing', 'timeupdate', 'resize'];
            for (var k = 0; k < evts.length; k++) {
              v.addEventListener(evts[k], function() { setTimeout(apply, 30); });
            }
          }
          // 首帧/卡顿遮罩逻辑已提前到「稳定态跳过」之前统一处理（stallLong）
          clearAncestors(v);
          if (v.paused) {
            try {
              var p = v.play();
              if (p && p.catch) p.catch(function() {});
            } catch (e) {}
          }
        } else if (v.classList.contains('__mytv_fs_video')) {
          v.classList.remove('__mytv_fs_video');
        }
      }
      // 遮罩显隐已在前面按卡顿防抖统一处理
    } catch (e) {} finally {
      applying = false;
    }
  }

  // 首次 + 多次延迟（单页应用异步渲染 video）
  apply();
  var n = 0;
  var fastTimer = setInterval(function() {
    apply();
    if (++n >= 20) clearInterval(fastTimer);
  }, 500);
  // 持续低频检查，处理切集/重新渲染
  setInterval(apply, 1500);

  // 旋转/分辨率变化/系统栏变化时重新贴合可见视口
  window.addEventListener('resize', apply);
  window.addEventListener('orientationchange', function() { setTimeout(apply, 100); });
  if (window.visualViewport) {
    try {
      window.visualViewport.addEventListener('resize', apply);
      window.visualViewport.addEventListener('scroll', apply);
    } catch (e) {}
  }

  try {
    var mo = new MutationObserver(function() { apply(); });
    mo.observe(document.documentElement, { childList: true, subtree: true });
  } catch (e) {}

  // 用户点击页面后再次尝试自动播放（部分站点需交互后才创建 video）
  document.addEventListener('click', function() { setTimeout(apply, 300); }, true);
  document.addEventListener('touchstart', function() { setTimeout(apply, 300); }, true);

  // ===== hls.js 缓冲增强 =====
  // 真机 CDP 采样（tv.cctv.com 直播页）：页面用央视定制版 hls.js(MSE) 播放，
  // 缓冲水位长期贴在直播边缘（buffered 前向缓冲 ≈ 0 秒），任何一次分片下载
  // 抖动都会让 readyState 从 4 掉到 1，画面周期性卡顿、加载提示反复闪现。
  // 给所有 hls.js 实例调大前向缓冲，让播放器提前多下几个分片抗网络抖动。
  function patchHlsConfig(c) {
    if (!c) return;
    c.maxBufferLength = 30;            // 前向缓冲目标 30 秒
    c.maxMaxBufferLength = 90;         // 缓冲上限 90 秒
    c.backBufferLength = 30;           // 保留 30 秒后向缓冲
    c.lowLatencyMode = false;          // 关闭低延迟模式（贴边缘播放是卡顿主因）
    c.liveSyncDurationCount = 3;       // 直播起点离边缘 3 个分片
    c.maxBufferSize = 90 * 1000 * 1000;
  }
  function hookHls() {
    var H = window.Hls;
    if (!H || H.__mytvHooked) return;
    try {
      if (H.DefaultConfig) patchHlsConfig(H.DefaultConfig);
      window.Hls = new Proxy(H, {
        construct: function(target, args) {
          var inst = new target(...args);
          try { if (inst && inst.config) patchHlsConfig(inst.config); } catch (e) {}
          // 档位策略：不强行锁最高档。央视网等站点由下面的 localStorage
          // 机制决定起播档位（参考云影空蒙）；其他站点交给自适应降档兜底。
          // 这里只记录档位信息供诊断，避免与页面自身的档位逻辑打架。
          try {
            if (inst && inst.on && target.Events && target.Events.MANIFEST_PARSED) {
              inst.on(target.Events.MANIFEST_PARSED, function() {
                try {
                  var ls = inst.levels || [];
                  window.__mytvHlsLevels = ls.map(function(l) {
                    return (l.height || '?') + 'p@' + Math.round((l.bitrate || 0) / 1000) + 'kbps';
                  });
                } catch (e) {}
              });
            }
            window.__mytvHlsCount = (window.__mytvHlsCount || 0) + 1;
            window.__mytvHlsLast = inst;
          } catch (e) {}
          return inst;
        }
      });
      H.__mytvHooked = true;
    } catch (e) {}
  }
  // 页面脚本可能在注入后才定义 Hls，轮询挂钩 60 秒兜底
  hookHls();
  var hN = 0;
  var hTimer = setInterval(function() {
    hookHls();
    if (++hN >= 60) clearInterval(hTimer);
  }, 1000);

  // ===== 缓冲自适应（播放速率微调） =====
  // 真机验证：央视定制 hls.js 副本打包在页面闭包里，走不到上面的构造器挂钩，
  // 缓冲水位长期为 0，网络稍有抖动就 readyState 掉 1 卡顿。
  // 通用解法：缓冲告急时把播放速率略降到 0.85（人眼几乎无感），
  // 下载持续进行而消费变慢，缓冲得以积累；缓冲充足后恢复 1.05 略快追回
  // 直播进度，回到正常水位后回到 1.0。整页任何播放器内核都适用。
  setInterval(function() {
    try {
      var v = document.querySelector('video');
      if (!v) return;
      if (v.paused) {
        // 页面脚本可能周期性把 video 暂停（自家播放器的清理/看门狗逻辑），
        // 而稳定态跳过会拦住 apply() 的补播，画面会永久定格——这里兜底重播
        if (v.readyState > 0 || v.currentTime > 0) {
          try { var rp = v.play(); if (rp && rp.catch) rp.catch(function() {}); } catch (e) {}
        }
        return;
      }
      var bufAhead = 0;
      var b = v.buffered;
      for (var i = 0; i < b.length; i++) {
        if (b.end(i) > v.currentTime) bufAhead = Math.max(bufAhead, b.end(i) - v.currentTime);
      }
      var cur = v.playbackRate;
      if (bufAhead < 1.5) {
        // 缓冲即将耗尽：0.8 减慢消费，尽量拖到缓冲回升、避免整段卡死
        if (cur > 0.82) v.playbackRate = 0.8;
      } else if (bufAhead < 3) {
        if (cur > 0.9) v.playbackRate = 0.85;
      } else if (bufAhead > 25) {
        if (cur !== 1) v.playbackRate = 1;
      } else if (bufAhead > 15) {
        if (cur < 1.01) v.playbackRate = 1.05;
      }
    } catch (e) {}
  }, 1000);
  // ===== 站点定制：央视网 =====
  // 参考云影空蒙的实测做法：央视播放器从 localStorage 的 cctv_live_resolution
  // 读取起播档位，必须在页面脚本执行前写入。支持 URL 参数
  // ?resolution=超清|高清|标清|流畅 覆盖；默认「超清」——起播画质最高，
  // 带宽撑不住时由下面的自适应机制平滑降档，网络宽裕时再自动升回。
  (function() {
    if (location.host !== 'tv.cctv.com') return;
    try {
      var resMap = { '超清': 720, '高清': 540, '标清': 480, '流畅': 360 };
      var want = new URLSearchParams(window.location.search).get('resolution');
      localStorage.setItem('cctv_live_resolution', resMap[want] || 720);
    } catch (e) {}
    // 渲染减负：首帧出现后移除页面样式表并隐藏除视频外的页面元素。
    // 参考云影空蒙（移除全部 stylesheet）与酷9（隐藏 body 其他子节点）——
    // 央视网页面 CSS/动画极重，低配盒子上渲染 CPU 长期 160%+，
    // 挤占视频解码与网络调度，是起播慢、前中期卡顿的重要成因。
    var stripped = false;
    setInterval(function() {
      try {
        var v = document.querySelector('video');
        if (!stripped && v && !v.paused && v.readyState >= 2) {
          stripped = true;
          var sheets = document.querySelectorAll('link[rel="stylesheet"], style');
          for (var i = 0; i < sheets.length; i++) {
            var s = sheets[i];
            if (s.id === '__mytv_fs_style') continue;
            if (s.parentNode) s.parentNode.removeChild(s);
          }
        }
        if (stripped && document.body) {
          var kids = document.body.children;
          for (var j = 0; j < kids.length; j++) {
            var el = kids[j];
            var tag = (el.tagName || '').toLowerCase();
            if (tag === 'script' || tag === 'video') continue;
            if (el.id === '__mytv_fs_black') continue;
            if (v && (el === v || (el.contains && el.contains(v)))) continue;
            if (el.style.display !== 'none') {
              el.style.setProperty('display', 'none', 'important');
              el.style.setProperty('visibility', 'hidden', 'important');
            }
          }
        }
      } catch (e) {}
    }, 1000);
  })();

  // ===== 清晰度自适应降档兜底 =====
  // 真机实测（CCTV5+）：720p@1800kbps 撑不住（缓冲恒 0、持续卡顿），
  // 576p@1350kbps 可稳（配合速率调节缓冲可积累到 16s）。
  // 策略：起播用最高档位；带宽撑不住时快速平滑降档，网络宽裕时再平滑升档。
  // 全部用 nextLevel（在下一个分片边界切档、不清缓冲、不触发页面重载），
  // 画面无缝过渡，观感上只有清晰度变化。
  // 防震荡：降档快（饿 4 秒即降，把卡顿压到最短）、升档慢（缓冲 >12s
  // 持续 60 秒才升，且距上次换档 90 秒以上）。
  setInterval(function() {
    try {
      var h = window.__mytvHlsLast;
      if (!h || !h.levels || !h.levels.length) return;
      var v = document.querySelector('video');
      if (!v || v.paused || !(v.currentTime > 0)) return;
      var bufAhead = 0;
      var b = v.buffered;
      for (var i = 0; i < b.length; i++) {
        if (b.end(i) > v.currentTime) bufAhead = Math.max(bufAhead, b.end(i) - v.currentTime);
      }
      var cur = h.currentLevel;
      if (cur === undefined || cur < 0) return;
      var now = Date.now();
      if (bufAhead < 1.5 && v.playbackRate <= 0.9) {
        // 饥饿：缓冲枯竭且速率已降到 0.8/0.85 仍供不上
        if (!h.__mytvStarveSince) h.__mytvStarveSince = now;
        h.__mytvRichSince = 0;
        if (cur > 0 &&
            now - h.__mytvStarveSince > 4000 &&
            now - (h.__mytvLastSwitch || 0) > 6000) {
          h.nextLevel = cur - 1;
          h.__mytvLastSwitch = now;
          h.__mytvStarveSince = now;
        }
      } else {
        h.__mytvStarveSince = 0;
        // 宽裕：缓冲持续充足则尝试升档，尽量用当前网络能稳住的最高档
        if (bufAhead > 12) {
          if (!h.__mytvRichSince) h.__mytvRichSince = now;
          var maxIdx = (h.levels ? h.levels.length : 1) - 1;
          if (cur < maxIdx &&
              now - h.__mytvRichSince > 60000 &&
              now - (h.__mytvLastSwitch || 0) > 90000) {
            h.nextLevel = cur + 1;
            h.__mytvLastSwitch = now;
            h.__mytvRichSince = 0;
          }
        } else {
          h.__mytvRichSince = 0;
        }
      }
    } catch (e) {}
  }, 3000);
})();
"""
