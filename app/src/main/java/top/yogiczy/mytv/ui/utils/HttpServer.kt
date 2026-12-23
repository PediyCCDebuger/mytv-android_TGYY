package top.yogiczy.mytv.ui.utils

import android.content.Context
import android.widget.Toast
import com.koushikdutta.async.AsyncServer
import com.koushikdutta.async.http.body.JSONObjectBody
import com.koushikdutta.async.http.body.MultipartFormDataBody
import com.koushikdutta.async.http.server.AsyncHttpServer
import com.koushikdutta.async.http.server.AsyncHttpServerRequest
import com.koushikdutta.async.http.server.AsyncHttpServerResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import top.yogiczy.mytv.AppGlobal
import top.yogiczy.mytv.InitialConfigImporter
import top.yogiczy.mytv.R
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import top.yogiczy.mytv.data.entities.MediaSource
import top.yogiczy.mytv.data.repositories.epg.EpgRepository
import top.yogiczy.mytv.data.repositories.iptv.IptvRepository
import top.yogiczy.mytv.data.utils.Constants
import top.yogiczy.mytv.utils.ApkInstaller
import top.yogiczy.mytv.utils.Loggable
import top.yogiczy.mytv.utils.Logger
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.SocketException

object HttpServer : Loggable() {
    private const val SERVER_PORT = 10481

    private val sourceListJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val uploadedApkFile = File(AppGlobal.cacheDir, "uploaded_apk.apk").apply {
        deleteOnExit()
    }

    private var showToast: (String) -> Unit = { }

    val serverUrl: String by lazy {
        "http://${getLocalIpAddress()}:${SERVER_PORT}"
    }

    fun start(context: Context, showToast: (String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val server = AsyncHttpServer()
                server.listen(AsyncServer.getDefault(), SERVER_PORT)

                server.get("/") { _, response ->
                    handleRawResource(response, context, "text/html", R.raw.index)
                }
                server.get("/index_css.css") { _, response ->
                    handleRawResource(response, context, "text/css", R.raw.index_css)
                }
                server.get("/index_js.js") { _, response ->
                    handleRawResource(response, context, "text/javascript", R.raw.index_js)
                }

                server.get("/api/settings") { _, response ->
                    handleGetSettings(response)
                }

                server.post("/api/settings") { request, response ->
                    handleSetSettings(request, response)
                }

                server.post("/api/upload/apk") { request, response ->
                    handleUploadApk(request, response, context)
                }

                server.get("/api/config/export") { request, response ->
                    handleExportConfig(request, response)
                }

                server.post("/api/config/restore") { request, response ->
                    handleRestoreConfig(request, response)
                }

                HttpServer.showToast = showToast
                log.i("服务已启动: 0.0.0.0:${SERVER_PORT}")
            } catch (ex: Exception) {
                log.e("服务启动失败: ${ex.message}", ex)
                launch(Dispatchers.Main) {
                    Toast.makeText(context, "设置服务启动失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun wrapResponse(response: AsyncHttpServerResponse) = response.apply {
        headers.set(
            "Access-Control-Allow-Methods", "POST, GET, DELETE, PUT, OPTIONS"
        )
        headers.set("Access-Control-Allow-Origin", "*")
        headers.set(
            "Access-Control-Allow-Headers", "Origin, Content-Type, X-Auth-Token"
        )
    }

    private fun handleRawResource(
        response: AsyncHttpServerResponse,
        context: Context,
        contentType: String,
        id: Int,
    ) {
        wrapResponse(response).apply {
            setContentType(contentType)
            send(context.resources.openRawResource(id).readBytes().decodeToString())
        }
    }

    private fun handleGetSettings(response: AsyncHttpServerResponse) {
        wrapResponse(response).apply {
            setContentType("application/json")
            send(
                Json.encodeToString(
                    AllSettings(
                        appTitle = Constants.APP_TITLE,
                        appRepo = Constants.APP_REPO,
                        iptvSourceUrl = SP.iptvSourceUrl,
                        epgXmlUrl = SP.epgXmlUrl,
                        iptvSourceList = sourceListJson.encodeToString(SP.iptvSourceList),
                        epgSourceList = sourceListJson.encodeToString(SP.epgSourceList),
                        videoPlayerUserAgent = SP.videoPlayerUserAgent,
                        logHistory = Logger.history,
                    )
                )
            )
        }
    }

    private fun handleSetSettings(
        request: AsyncHttpServerRequest,
        response: AsyncHttpServerResponse,
    ) {
        val body = request.getBody<JSONObjectBody>().get()
        val iptvSourceUrl = body.get("iptvSourceUrl").toString()
        val epgXmlUrl = body.get("epgXmlUrl").toString()
        val videoPlayerUserAgent = body.get("videoPlayerUserAgent").toString()

        var changed = false

        // 多源列表（新）：优先采用。JSON 字符串形式，兼容旧网页版本。
        val iptvListRaw = body.opt("iptvSourceList")?.toString()
        if (!iptvListRaw.isNullOrBlank() && iptvListRaw != "null") {
            runCatching { sourceListJson.decodeFromString<List<MediaSource>>(iptvListRaw) }
                .getOrNull()?.let { list ->
                    val normalized = list.mapIndexed { i, s ->
                        if (s.id.isBlank()) s.copy(id = "s_${System.currentTimeMillis()}_$i") else s
                    }
                    if (normalized.map { "${it.id}|${it.url}|${it.enabled}|${it.name}" } !=
                        SP.iptvSourceList.map { "${it.id}|${it.url}|${it.enabled}|${it.name}" }
                    ) {
                        SP.iptvSourceList = normalized
                        changed = true
                    }
                }
        }
        val epgListRaw = body.opt("epgSourceList")?.toString()
        if (!epgListRaw.isNullOrBlank() && epgListRaw != "null") {
            runCatching { sourceListJson.decodeFromString<List<MediaSource>>(epgListRaw) }
                .getOrNull()?.let { list ->
                    val normalized = list.mapIndexed { i, s ->
                        if (s.id.isBlank()) s.copy(id = "e_${System.currentTimeMillis()}_$i") else s
                    }
                    if (normalized.map { "${it.id}|${it.url}|${it.enabled}|${it.name}" } !=
                        SP.epgSourceList.map { "${it.id}|${it.url}|${it.enabled}|${it.name}" }
                    ) {
                        SP.epgSourceList = normalized
                        changed = true
                    }
                }
        }

        // 旧版单源字段：仅在没有多源列表时生效
        if (iptvListRaw.isNullOrBlank() || iptvListRaw == "null") {
            if (SP.iptvSourceUrl != iptvSourceUrl) {
                SP.iptvSourceUrl = iptvSourceUrl
                IptvRepository().clearCache()
                changed = true
            }
        }
        if (epgListRaw.isNullOrBlank() || epgListRaw == "null") {
            if (SP.epgXmlUrl != epgXmlUrl) {
                SP.epgXmlUrl = epgXmlUrl
                EpgRepository().clearCache()
                changed = true
            }
        }

        if (SP.videoPlayerUserAgent != videoPlayerUserAgent) {
            SP.videoPlayerUserAgent = videoPlayerUserAgent
        }

        if (changed) {
            SettingsChangeBus.notifyChanged()
        }
        wrapResponse(response).send("success")
    }

    /**
     * 配置备份下载端点：服务端生成带中文注释的备份文件（格式与注释均对齐 assets/InitialConfig.json），
     * 以附件形式返回并用 Content-Disposition 指定文件名。
     *
     * 备份结构为 epg/iptv/player/ui/app 五分组，逐项带注释，打开文件即可看懂每个选项。
     * 含内置主节目单 xmlUrl 与内置互补节目单 builtinExtraUrls：节目单失效时直接改备份文件再恢复即可，
     * 无需改 APK。内置默认直播源 __default__ 不写入，读取时自动补回并排在首位。
     */
    private fun handleExportConfig(
        request: AsyncHttpServerRequest,
        response: AsyncHttpServerResponse,
    ) {
        // async-http 的 query.get() 返回 List<String>，取首个元素（其 toString 会带方括号，不能用）
        val rawName = try {
            request.query?.get("name")?.firstOrNull() ?: ""
        } catch (e: Exception) {
            ""
        }
        var name = rawName.trim().ifBlank { "mytv-config.json" }
        // 文件名安全清洗：去掉路径分隔与引号，防止 Content-Disposition 注入；确保 .json 后缀
        name = name.replace(Regex("[\\\\/\"\\r\\n;]"), "_")
        if (!name.lowercase().endsWith(".json")) name += ".json"

        fun mediaSources(list: List<MediaSource>): String {
            if (list.isEmpty()) return "[]"
            return buildString {
                append("[\n")
                list.forEachIndexed { i, s ->
                    append("      {\"id\":").append(Json.encodeToString(s.id))
                    append(",\"name\":").append(Json.encodeToString(s.name))
                    append(",\"url\":").append(Json.encodeToString(s.url))
                    append(",\"enabled\":").append(s.enabled).append("}")
                    if (i != list.lastIndex) append(",")
                    append("\n")
                }
                append("    ]")
            }
        }

        fun stringArray(list: List<String>): String {
            if (list.isEmpty()) return "[]"
            return buildString {
                append("[\n")
                list.forEachIndexed { i, s ->
                    append("      ").append(Json.encodeToString(s))
                    if (i != list.lastIndex) append(",")
                    append("\n")
                }
                append("    ]")
            }
        }

        fun favoriteEntries(): String {
            val entries = SP.iptvChannelFavoriteEntries
            if (entries.isEmpty()) return "[]"
            val sourceNames = SP.iptvSourceList.associateBy { it.id }
            return buildString {
                append("[\n")
                val sorted = entries.sortedWith(compareBy({ it.sourceId }, { it.channelName }))
                sorted.forEachIndexed { i, k ->
                    append("      {\"sourceId\":").append(Json.encodeToString(k.sourceId))
                    append(",\"source\":").append(
                        Json.encodeToString(sourceNames[k.sourceId]?.name ?: "已删除源")
                    )
                    append(",\"channel\":").append(Json.encodeToString(k.channelName))
                    append("}")
                    if (i != sorted.lastIndex) append(",")
                    append("\n")
                }
                append("    ]")
            }
        }

        val deviceType = when (SP.appDeviceDisplayType) {
            SP.AppDeviceDisplayType.MOBILE -> "mobile"
            SP.AppDeviceDisplayType.PAD -> "pad"
            else -> "leanback"
        }
        val body = buildString {
            appendLine("{")
            appendLine("  // ============================================================")
            appendLine("  // 我的电视 —— 配置备份文件")
            appendLine("  // ------------------------------------------------------------")
            appendLine("  // 由 APP「备份配置」导出，格式与内置初始配置一致，可直接用于「恢复配置」。")
            appendLine("  // 支持 // 行注释，注释可随意删改，不影响解析。")
            appendLine("  // 类型：true/false 为布尔，数字不加引号，网址/文本加双引号。")
            appendLine("  // 含内置主节目单 xmlUrl 与内置互补节目单 builtinExtraUrls：")
            appendLine("  // 节目单失效时直接改这里的地址再「恢复配置」即可，无需修改 APK。")
            appendLine("  // 内置默认直播源不写入，恢复时自动补回并排在首位。")
            appendLine("  // ============================================================")
            appendLine()
            appendLine("  \"epg\": {")
            appendLine("    // 是否启用节目单")
            appendLine("    \"enabled\": ${SP.epgEnable},")
            appendLine()
            appendLine("    // 主节目单地址（国内央视/卫视，tvg-id 匹配频道）")
            appendLine("    \"xmlUrl\": ${Json.encodeToString(SP.epgXmlUrl)},")
            appendLine()
            appendLine("    // 内置互补节目单源：同一频道缺节目/缺某天时由这些源补齐。")
            appendLine("    // 【内置 EPG 失效时，重点改这里】换成任意可用的 xml.gz 地址即可。")
            appendLine("    \"builtinExtraUrls\": ${stringArray(SP.epgBuiltinExtraUrls)},")
            appendLine()
            appendLine("    // 自定义节目单源（与上面的互补源一起后台加载、自动合并去重）。")
            appendLine("    // 每个源四字段：id=唯一标识 name=显示名称 url=节目单地址(.xml/.xml.gz) enabled=启用")
            appendLine("    // 多个源用逗号分隔，最后一行不加逗号；不需要自定义就保持 []。")
            appendLine("    \"sources\": ${mediaSources(SP.epgSourceList)},")
            appendLine()
            appendLine("    // 刷新时间阈值（小时）：不到该点数不刷新")
            appendLine("    \"refreshTimeThreshold\": ${SP.epgRefreshTimeThreshold}")
            appendLine("  },")
            appendLine()
            appendLine("  \"iptv\": {")
            appendLine("    // 自定义直播源列表。内置默认源固定排第一、无需在此填写。")
            appendLine("    // 每个源四字段：id=唯一标识 name=显示名称 url=m3u 或 webview:// 地址 enabled=启用")
            appendLine("    \"sources\": ${mediaSources(SP.iptvSourceList.filter { it.id != SP.DEFAULT_IPTV_SOURCE_ID })},")
            appendLine()
            appendLine("    // 精简显示：true 只显示央视和卫视")
            appendLine("    \"simplify\": ${SP.iptvSourceSimplify},")
            appendLine()
            appendLine("    // 直播源缓存时间（毫秒），86400000 = 24小时")
            appendLine("    \"cacheTimeMs\": ${SP.iptvSourceCacheTime},")
            appendLine()
            appendLine("    // 上下键换台反转")
            appendLine("    \"channelChangeFlip\": ${SP.iptvChannelChangeFlip},")
            appendLine()
            appendLine("    // 是否启用数字选台")
            appendLine("    \"channelNoSelect\": ${SP.iptvChannelNoSelectEnable},")
            appendLine()
            appendLine("    // 是否启用频道收藏")
            appendLine("    \"favoriteEnabled\": ${SP.iptvChannelFavoriteEnable},")
            appendLine()
            appendLine("    // 已收藏的频道（按「直播源 + 频道名」区分，点击时播放对应源的该频道）。")
            appendLine("    // sourceId 为源标识、source 为源名备注、channel 为频道名；也可直接写旧版纯频道名字符串。")
            appendLine("    \"favorites\": ${favoriteEntries()}")
            appendLine("  },")
            appendLine()
            appendLine("  \"player\": {")
            appendLine("    // 自定义 UA（播放器请求头），一般保持默认即可")
            appendLine("    \"userAgent\": ${Json.encodeToString(SP.videoPlayerUserAgent)},")
            appendLine()
            appendLine("    // 加载超时（毫秒），30000 = 30秒")
            appendLine("    \"loadTimeoutMs\": ${SP.videoPlayerLoadTimeout},")
            appendLine()
            appendLine("    // 回看左右键快进/快退步长（毫秒），3000 = 3秒")
            appendLine("    \"seekStepMs\": ${SP.videoPlayerSeekStepMs}")
            appendLine("  },")
            appendLine()
            appendLine("  \"ui\": {")
            appendLine("    // 显示节目进度条")
            appendLine("    \"showEpgProgress\": ${SP.uiShowEpgProgrammeProgress},")
            appendLine()
            appendLine("    // 使用经典选台界面")
            appendLine("    \"useClassicPanel\": ${SP.uiUseClassicPanelScreen},")
            appendLine()
            appendLine("    // 界面密度缩放，1.0 为原始")
            appendLine("    \"densityScale\": ${SP.uiDensityScaleRatio},")
            appendLine()
            appendLine("    // 界面字体缩放，1.0 为原始")
            appendLine("    \"fontScale\": ${SP.uiFontScaleRatio},")
            appendLine()
            appendLine("    // 时间显示模式：0=隐藏 1=常显 2=整点 3=半点")
            appendLine("    \"timeShowMode\": ${SP.uiTimeShowMode.value},")
            appendLine()
            appendLine("    // 画中画模式")
            appendLine("    \"pipMode\": ${SP.uiPipMode}")
            appendLine("  },")
            appendLine()
            appendLine("  \"app\": {")
            appendLine("    // 开机自启")
            appendLine("    \"bootLaunch\": ${SP.appBootLaunch},")
            appendLine()
            appendLine("    // 设备显示类型：leanback=电视/盒子 mobile=手机 pad=平板")
            appendLine("    \"deviceDisplayType\": ${Json.encodeToString(deviceType)}")
            appendLine("  }")
            append("}")
        }

        wrapResponse(response).apply {
            headers.set("Content-Disposition", "attachment; filename=\"$name\"")
            setContentType("application/json; charset=utf-8")
            send(body)
        }
    }

    /**
     * 配置恢复端点：接收与 InitialConfig.json 同格式的 JSON（备份文件即此格式），
     * 复用 InitialConfigImporter.applyAll 逐字段写入 SP —— 只覆盖备份里显式写出的字段，
     * 含内置主节目单 xmlUrl、内置互补节目单 builtinExtraUrls（改过的地址可在此恢复生效）。
     */
    private fun handleRestoreConfig(
        request: AsyncHttpServerRequest,
        response: AsyncHttpServerResponse,
    ) {
        try {
            val body = request.getBody<JSONObjectBody>().get()
            val root = Json.parseToJsonElement(body.toString()) as? JsonObject
                ?: throw IllegalArgumentException("根节点不是对象")
            InitialConfigImporter.applyAll(root)
            FavoriteStore.notifyChanged()
            IptvRepository().clearCache()
            EpgRepository().clearCache()
            SettingsChangeBus.notifyChanged()
            wrapResponse(response).send("success")
        } catch (e: Exception) {
            log.e("恢复配置失败", e)
            wrapResponse(response).send("error: ${e.message ?: "格式错误"}")
        }
    }

    private fun handleUploadApk(
        request: AsyncHttpServerRequest,
        response: AsyncHttpServerResponse,
        context: Context,
    ) {
        val body = request.getBody<MultipartFormDataBody>()

        val os = uploadedApkFile.outputStream()
        val contentLength = request.headers["Content-Length"]?.toLong() ?: 1
        var hasReceived = 0L

        body.setMultipartCallback { part ->
            if (part.isFile) {
                body.setDataCallback { _, bb ->
                    val byteArray = bb.allByteArray
                    hasReceived += byteArray.size
                    showToast("正在接收文件: ${(hasReceived * 100f / contentLength).toInt()}%")
                    os.write(byteArray)
                }
            }
        }

        body.setEndCallback {
            showToast("文件接收完成")
            body.dataEmitter.close()
            os.flush()
            os.close()
            ApkInstaller.installApk(context, uploadedApkFile.path)
        }

        wrapResponse(response).send("success")
    }

    private fun getLocalIpAddress(): String {
        val defaultIp = "0.0.0.0"

        try {
            val en = NetworkInterface.getNetworkInterfaces()
            while (en.hasMoreElements()) {
                val intf = en.nextElement()
                val enumIpAddr = intf.inetAddresses
                while (enumIpAddr.hasMoreElements()) {
                    val inetAddress = enumIpAddr.nextElement()
                    if (!inetAddress.isLoopbackAddress && inetAddress is Inet4Address) {
                        return inetAddress.hostAddress ?: defaultIp
                    }
                }
            }
            return defaultIp
        } catch (ex: SocketException) {
            log.e("IP Address: ${ex.message}", ex)
            return defaultIp
        }
    }
}

@Serializable
private data class AllSettings(
    val appTitle: String,
    val appRepo: String,
    val iptvSourceUrl: String,
    val epgXmlUrl: String,
    val iptvSourceList: String = "",
    val epgSourceList: String = "",
    val videoPlayerUserAgent: String,

    val logHistory: List<Logger.HistoryItem>,
)