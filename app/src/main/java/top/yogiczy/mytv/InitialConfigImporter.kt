package top.yogiczy.mytv

import android.content.Context
import android.util.Log
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import top.yogiczy.mytv.data.entities.FavoriteKey
import top.yogiczy.mytv.data.entities.MediaSource
import top.yogiczy.mytv.ui.utils.FavoriteStore
import top.yogiczy.mytv.ui.utils.SP

/**
 * 首次启动初始配置导入器。
 *
 * 读取随包固化的 assets/InitialConfig.json（允许 // 注释，方便用 MT 管理器直接改），
 * 在 APP 全新安装后第一次启动时把其中的 EPG 源 / 直播源 / 偏好写入 SharedPreferences。
 * 之后一律使用 APP 自己的配置，绝不覆盖用户在设置页里的改动。
 *
 * 设计要点：
 * - 只导入“显式写出”的字段，没写的保持代码默认值；
 * - 幂等：靠 SharedPreferences 里的标记位，导入失败不置位，下次启动重试；
 * - 宽容解析：注释、尾逗号、类型不符的字段都跳过，单个字段出错不影响其他字段。
 */
object InitialConfigImporter {
    private const val TAG = "InitialConfig"
    private const val ASSET_NAME = "InitialConfig.json"

    /** 专用标记键，避免与 SP.KEY 冲突 */
    private const val MARKER_KEY = "__initial_config_imported__"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun importIfNeeded(context: Context) {
        val sp = SP.getInstance(context)
        if (sp.getBoolean(MARKER_KEY, false)) return
        // 只对“真正全新安装”（SP 无任何键）导入。老用户覆盖升级时 SP 已有数据，
        // 绝不套用初始配置覆盖他们既有的 EPG / 偏好设置；仅置位标记，之后不再尝试。
        if (sp.all.isNotEmpty()) {
            sp.edit().putBoolean(MARKER_KEY, true).apply()
            return
        }

        val raw = try {
            context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            Log.w(TAG, "未找到 $ASSET_NAME，使用内置默认配置", e)
            // 没有初始配置文件属正常情况（例如调试包），置位避免每次启动都尝试
            sp.edit().putBoolean(MARKER_KEY, true).apply()
            return
        }

        try {
            val clean = stripComments(raw)
            val root = json.parseToJsonElement(clean) as? JsonObject
            if (root == null) {
                Log.w(TAG, "初始配置根节点不是对象，使用内置默认配置")
                sp.edit().putBoolean(MARKER_KEY, true).apply()
                return
            }
            applyAll(root)
            sp.edit().putBoolean(MARKER_KEY, true).apply()
            Log.i(TAG, "已从 assets/$ASSET_NAME 导入初始配置（仅本次首次启动）")
        } catch (e: Exception) {
            // 解析失败不置位：下次启动会重试，用户修正配置文件后重装即可生效
            Log.e(TAG, "解析初始配置失败，本次使用内置默认配置", e)
        }
    }

    /**
     * 按初始配置格式把“显式写出”的字段写入 SP，未写字段保持原值。
     * 供配置恢复复用：备份文件就是这种格式，且不含内置主/互补节目单，恢复时自然不会覆盖它们。
     */
    fun applyAll(root: JsonObject) {
        root["epg"]?.asObject()?.let { epg ->
            epg.bool("enabled")?.let { SP.epgEnable = it }
            epg.string("xmlUrl")?.takeIf { it.isNotBlank() }?.let { SP.epgXmlUrl = it }
            epg.int("refreshTimeThreshold")?.let { SP.epgRefreshTimeThreshold = it }
            epg.stringArray("builtinExtraUrls")?.let { SP.epgBuiltinExtraUrls = it }
            epg.mediaSources("sources")?.let { SP.epgSourceList = it }
        }
        root["iptv"]?.asObject()?.let { iptv ->
            iptv.mediaSources("sources")?.let { SP.iptvSourceList = it }
            iptv.bool("simplify")?.let { SP.iptvSourceSimplify = it }
            iptv.long("cacheTimeMs")?.let { SP.iptvSourceCacheTime = it }
            iptv.bool("channelChangeFlip")?.let { SP.iptvChannelChangeFlip = it }
            iptv.bool("channelNoSelect")?.let { SP.iptvChannelNoSelectEnable = it }
            iptv.bool("favoriteEnabled")?.let { SP.iptvChannelFavoriteEnable = it }
            iptv["favorites"]?.let { favElement ->
                if (favElement is JsonArray && favElement.any { it is JsonObject }) {
                    // 新版：按「源 id + 频道名」保存的全局收藏
                    iptv.favoriteEntries("favorites")?.let {
                        SP.iptvChannelFavoriteEntries = it.toSet()
                        SP.iptvChannelFavoriteList = emptySet()
                        SP.iptvChannelFavoriteMigrated = true
                        FavoriteStore.notifyChanged()
                    }
                } else {
                    // 旧版纯频道名：交给启动后的多源迁移展开到各源
                    iptv.stringArray("favorites")?.let { names ->
                        SP.iptvChannelFavoriteList = names.toSet()
                        // 先绑定到默认源立即可见；下次启动再按各直播源实际频道展开
                        SP.iptvChannelFavoriteEntries = names
                            .map { FavoriteKey(SP.DEFAULT_IPTV_SOURCE_ID, it) }.toSet()
                        SP.iptvChannelFavoriteMigrated = false
                        FavoriteStore.notifyChanged()
                    }
                }
            }
        }
        root["player"]?.asObject()?.let { player ->
            player.string("userAgent")?.takeIf { it.isNotBlank() }?.let { SP.videoPlayerUserAgent = it }
            player.long("loadTimeoutMs")?.let { SP.videoPlayerLoadTimeout = it }
            player.long("seekStepMs")?.let { SP.videoPlayerSeekStepMs = it }
        }
        root["ui"]?.asObject()?.let { ui ->
            ui.bool("showEpgProgress")?.let { SP.uiShowEpgProgrammeProgress = it }
            ui.bool("useClassicPanel")?.let { SP.uiUseClassicPanelScreen = it }
            ui.float("densityScale")?.let { SP.uiDensityScaleRatio = it }
            ui.float("fontScale")?.let { SP.uiFontScaleRatio = it }
            ui.int("timeShowMode")?.let { v ->
                SP.uiTimeShowMode = SP.UiTimeShowMode.fromValue(v)
            }
            ui.bool("pipMode")?.let { SP.uiPipMode = it }
        }
        root["app"]?.asObject()?.let { app ->
            app.bool("bootLaunch")?.let { SP.appBootLaunch = it }
            app.string("deviceDisplayType")?.let { v ->
                SP.appDeviceDisplayType = when (v.lowercase()) {
                    "mobile" -> SP.AppDeviceDisplayType.MOBILE
                    "pad" -> SP.AppDeviceDisplayType.PAD
                    else -> SP.AppDeviceDisplayType.LEANBACK
                }
            }
        }
    }

    /** 去掉整行 // 注释与行尾 // 注释（保留字符串里的 //），并去掉尾逗号 */
    private fun stripComments(src: String): String {
        val out = StringBuilder()
        var inString = false
        var escaped = false
        var i = 0
        while (i < src.length) {
            val c = src[i]
            if (inString) {
                out.append(c)
                when {
                    escaped -> escaped = false
                    c == '\\' -> escaped = true
                    c == '"' -> inString = false
                }
                i++
                continue
            }
            if (c == '"') {
                inString = true
                out.append(c)
                i++
                continue
            }
            if (c == '/' && i + 1 < src.length && src[i + 1] == '/') {
                // 跳到行尾（保留换行）
                while (i < src.length && src[i] != '\n') i++
                continue
            }
            out.append(c)
            i++
        }
        // 去掉尾逗号（, 后面只允许空白与 } 或 ]）
        return out.toString().replace(Regex(",\\s*([}\\]])"), "$1")
    }

    private fun JsonElement.asObject(): JsonObject? = this as? JsonObject

    private fun JsonObject.bool(key: String): Boolean? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.toBooleanStrictOrNull()

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull

    private fun JsonObject.int(key: String): Int? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.toIntOrNull()

    private fun JsonObject.long(key: String): Long? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.toLongOrNull()

    private fun JsonObject.float(key: String): Float? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.toFloatOrNull()

    private fun JsonObject.stringArray(key: String): List<String>? =
        (this[key] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }

    private fun JsonObject.favoriteEntries(key: String): List<FavoriteKey>? =
        (this[key] as? JsonArray)?.mapNotNull { el ->
            when (el) {
                is JsonPrimitive -> el.contentOrNull?.let {
                    FavoriteKey(SP.DEFAULT_IPTV_SOURCE_ID, it)
                }
                is JsonObject -> {
                    val sourceId = el.string("sourceId")?.takeIf { it.isNotBlank() }
                        ?: SP.DEFAULT_IPTV_SOURCE_ID
                    val channel = el.string("channel") ?: el.string("channelName")
                    channel?.let { FavoriteKey(sourceId, it) }
                }
                else -> null
            }
        }

    private fun JsonObject.mediaSources(key: String): List<MediaSource>? {
        val arr = this[key] as? JsonArray ?: return null
        return arr.mapNotNull { el ->
            val o = el as? JsonObject ?: return@mapNotNull null
            val url = o.string("url") ?: return@mapNotNull null
            MediaSource(
                id = o.string("id")?.takeIf { it.isNotBlank() }
                    ?: "init_${url.hashCode()}",
                name = o.string("name")?.takeIf { it.isNotBlank() } ?: "自定义",
                url = url,
                enabled = o.bool("enabled") ?: true,
            )
        }
        // 注意：显式写出的 [] 必须按“清空自定义源”处理（字段不存在时才返回 null），
        // 否则恢复一份没有自定义源的备份时，目标设备原有的自定义源会残留。
    }
}
