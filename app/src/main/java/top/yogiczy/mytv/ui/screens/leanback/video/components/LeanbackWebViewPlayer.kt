package top.yogiczy.mytv.ui.screens.leanback.video.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.MotionEvent
import android.graphics.Rect
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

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
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        view?.clearFocus()
                        runCatching { view?.evaluateJavascript(FULLSCREEN_AUTOPLAY_JS, null) }
                    }

                    override fun onPageCommitVisible(view: WebView?, url: String?) {
                        super.onPageCommitVisible(view, url)
                        runCatching { view?.evaluateJavascript(FULLSCREEN_AUTOPLAY_JS, null) }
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

/** 永不抢占焦点、不消费触摸的 WebView：遥控器按键与鼠标点击全部交给 Compose 主界面处理 */
private class NonFocusableWebView(context: Context) : WebView(context) {
    private var clipStartFraction: Float = 0f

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

  function setBlackOverlay(show) {
    var bg = document.getElementById('__mytv_fs_black');
    if (!bg) return;
    if (bg.__mytvShown !== show) {
      bg.__mytvShown = show;
      // flex 让内部"正在加载频道…"提示在黑屏遮罩中居中
      bg.style.setProperty('display', show ? 'flex' : 'none', 'important');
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
  function apply() {
    // 防止 MutationObserver 与定时器的重入调用叠加；apply 内部会改动 DOM/class/style，
    // 这些变更会被 observer 捕获后再次回调 apply，必须串行化。
    if (applying) return;
    applying = true;
    try {
      ensureStyle();
      var vp = visibleViewport();
      applyViewportSize(document.getElementById('__mytv_fs_black'), vp);
      var best = pickVideo();
      var videos = document.querySelectorAll('video');
      var hasFrame = false;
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
          if (v.readyState >= 2 && v.videoWidth > 0) v.dataset.mytvFrameShown = '1';
          hasFrame = v.dataset.mytvFrameShown === '1';
          if (hasFrame) v.classList.remove('__mytv_fs_loading');
          else v.classList.add('__mytv_fs_loading');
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
      // 首帧出来前盖住网页自身内容，保持纯黑加载画面
      setBlackOverlay(!hasFrame);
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
})();
"""
