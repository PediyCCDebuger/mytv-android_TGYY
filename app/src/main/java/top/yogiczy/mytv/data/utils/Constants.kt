package top.yogiczy.mytv.data.utils

/**
 * 常量
 */
object Constants {
    /**
     * 应用 标题
     */
    const val APP_TITLE = "我的电视"

    /**
     * 应用 代码仓库（TGYY 改造版）
     */
    const val APP_REPO = "https://github.com/PediyCCDebuger/mytv-android_TGYY"

    /**
     * IPTV源地址
     */
    const val IPTV_SOURCE_URL = "http://127.0.0.1:8767/all.m3u"

    /** 随包固化的内置默认直播源（assets），本地读取，不依赖网关启动 */
    const val DEFAULT_IPTV_ASSET = "default_all.m3u"

    /** 随包固化的备用直播源（assets）：央视频 webview 源 */
    const val FALLBACK_IPTV_ASSET = "fallback_yangshipin.m3u"

    /**
     * IPTV源缓存时间（毫秒）
     */
    const val IPTV_SOURCE_CACHE_TIME = 1000 * 60 * 60 * 24L // 24小时

    /**
     * 节目单XML地址
     */
    // 默认节目单：覆盖央视/卫视等国内频道；与 M3uIptvParser 用 tvg-id 匹配 display-name
    const val EPG_XML_URL = "https://epg.136605.xyz/9days.xml.gz"

    /**
     * 内置互补节目单源：与默认源互为补充。
     * 同一频道某源缺节目/缺某天时，由其他源补齐；镜像源内容重复时按 startAt 去重。
     * 均在 APP 启动后于后台错峰加载，不阻塞进入主界面。
     */
    val EPG_BUILTIN_EXTRA_URLS = listOf(
        "https://tv.evorit.dpdns.org/epgphp/t.xml.gz",
        "https://epg.webnet.cloudns.pro/epg/epg.xml.gz",
        "https://epg.zsdc.eu.org/t.xml.gz",
        "https://gh-proxy.org/raw.githubusercontent.com/kuke31/xmlgz/main/all.xml.gz",
    )

    /**
     * 节目单刷新时间阈值（小时）
     */
    const val EPG_REFRESH_TIME_THRESHOLD = 2 // 不到2点不刷新

    /**
     * Git最新版本信息（TGYY 改造版仓库）
     */
    const val GIT_RELEASE_LATEST_URL =
        "https://api.github.com/repos/PediyCCDebuger/mytv-android_TGYY/releases/latest"

    /**
     * GitHub 下载代理：第一项为直连，其后为公共反向代理。
     * 拼法为 https://<代理>/<原始 browser_download_url>。
     * 用户可在「设置 → 更新 → 更新下载代理」中循环切换。
     */
    val GITHUB_PROXIES = listOf(
        "",                          // 直连
        "gh-proxy.org",
        "gh-proxy.com",
        "ghfast.top",
        "gh.acmsz.top",
        "github.chenc.dev",
        "gh.monlor.com",
    )

    /**
     * GitHub加速代理地址（兼容旧引用；默认直连，运行时由偏好覆盖）
     */
    const val GITHUB_PROXY = ""

    /**
     * HTTP请求重试次数
     */
    const val HTTP_RETRY_COUNT = 10L

    /**
     * HTTP请求重试间隔时间（毫秒）
     */
    const val HTTP_RETRY_INTERVAL = 3000L

    /**
     * 单个直播源后台加载超时（毫秒）。
     * 超时视为该源失效：不显示在最左侧源栏，底部提示“XX直播源加载失败”，不影响当前播放。
     */
    const val IPTV_SOURCE_LOAD_TIMEOUT = 15_000L

    /**
     * 单个节目单源后台加载超时（毫秒）。
     * 超时视为该源失效：仅跳过并提示，不阻塞其他节目单源与当前播放。
     */
    const val EPG_SOURCE_LOAD_TIMEOUT = 25_000L

    /**
     * 播放器 userAgent
     */
    const val VIDEO_PLAYER_USER_AGENT = "ExoPlayer"

    /**
     * 日志历史最大保留条数
     */
    const val LOG_HISTORY_MAX_SIZE = 50

    /**
     * 播放器加载超时
     */
    const val VIDEO_PLAYER_LOAD_TIMEOUT = 1000L * 30 // 30秒：内核冷拉最长15s+3次IO重试约9s，20s会误弹播放失败

    /**
     * 回看 快进/快退步长可选值（毫秒），设置页循环切换
     */
    val VIDEO_PLAYER_SEEK_STEP_OPTIONS = listOf(1000L, 3000L, 5000L, 10000L, 15000L, 30000L, 60000L)

    /**
     * 回看 退出确认窗口（毫秒）：第一次按返回键提示后，窗口内再按一次才真正退出
     */
    const val CATCHUP_EXIT_CONFIRM_WINDOW = 3000L

    /**
     * 回看播完后的「按一次返回键直接回直播」窗口（毫秒）：
     * 超时未按则恢复「两次返回键退出」的确认逻辑
     */
    const val CATCHUP_ENDED_EXIT_WINDOW = 1000L * 8

    /**
     * 界面 超时未操作自动关闭界面
     */
    const val UI_SCREEN_AUTO_CLOSE_DELAY = 1000L * 15 // 15秒

    /**
     * 界面 时间显示前后范围
     */
    const val UI_TIME_SHOW_RANGE = 1000L * 30 // 前后30秒

    /**
     * 界面 临时面板界面显示时间
     */
    const val UI_TEMP_PANEL_SCREEN_SHOW_DURATION = 1500L // 1.5秒
}