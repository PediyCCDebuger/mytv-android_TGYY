package top.yogiczy.mytv.ui.utils

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import top.yogiczy.mytv.data.entities.FavoriteKey
import top.yogiczy.mytv.data.entities.MediaSource
import top.yogiczy.mytv.data.utils.Constants

/**
 * 应用配置存储
 */
object SP {
    private const val SP_NAME = "mytv"
    private const val SP_MODE = Context.MODE_PRIVATE
    private lateinit var sp: SharedPreferences

    fun getInstance(context: Context): SharedPreferences =
        context.getSharedPreferences(SP_NAME, SP_MODE)

    fun init(context: Context) {
        sp = getInstance(context)
    }

    enum class KEY {
        /** ==================== 应用 ==================== */
        /** 开机自启 */
        APP_BOOT_LAUNCH,

        /** 上一次最新版本 */
        APP_LAST_LATEST_VERSION,

        /** 设备显示类型 */
        APP_DEVICE_DISPLAY_TYPE,

        /** ==================== 调式 ==================== */
        /** 显示fps */
        DEBUG_SHOW_FPS,

        /** 播放器详细信息 */
        DEBUG_SHOW_VIDEO_PLAYER_METADATA,

        /** ==================== 直播源 ==================== */
        /** 上一次直播源序号 */
        IPTV_LAST_IPTV_IDX,

        /** 换台反转 */
        IPTV_CHANNEL_CHANGE_FLIP,

        /** 直播源精简 */
        IPTV_SOURCE_SIMPLIFY,

        /** 直播源url */
        IPTV_SOURCE_URL,

        /** 直播源缓存时间（毫秒） */
        IPTV_SOURCE_CACHE_TIME,

        /** 直播源可播放host列表 */
        IPTV_PLAYABLE_HOST_LIST,

        /** 直播源历史列表 */
        IPTV_SOURCE_URL_HISTORY_LIST,

        /** 直播源多源配置（JSON List<MediaSource>） */
        IPTV_SOURCE_LIST,

        /** 已选中的直播源 id */
        IPTV_CURRENT_SOURCE_ID,

        /** 是否启用数字选台 */
        IPTV_CHANNEL_NO_SELECT_ENABLE,

        /** 是否启用直播源频道收藏 */
        IPTV_CHANNEL_FAVORITE_ENABLE,

        /** 显示直播源频道收藏列表 */
        IPTV_CHANNEL_FAVORITE_LIST_VISIBLE,

        /** 直播源频道收藏列表（旧版：仅频道名，供一次性迁移） */
        IPTV_CHANNEL_FAVORITE_LIST,

        /** 全局频道收藏列表（新版：JSON FavoriteKey 集合） */
        IPTV_CHANNEL_FAVORITE_ENTRIES,

        /** 旧版按频道名收藏是否已迁移到按「源+频道名」 */
        IPTV_CHANNEL_FAVORITE_MIGRATED,

        /** ==================== 节目单 ==================== */
        /** 启用节目单 */
        EPG_ENABLE,

        /** 节目单 xml url */
        EPG_XML_URL,

        /** 节目单刷新时间阈值（小时） */
        EPG_REFRESH_TIME_THRESHOLD,

        /** 节目单历史列表 */
        EPG_XML_URL_HISTORY_LIST,

        /** 节目单多源配置（JSON List<MediaSource>） */
        EPG_SOURCE_LIST,

        /** 内置互补节目单源（JSON 数组字符串；可由 assets/InitialConfig.json 覆盖） */
        EPG_BUILTIN_EXTRA_LIST,

        /** 节目预约列表（JSON） */
        EPG_RESERVATION_LIST,

        /** ==================== 界面 ==================== */
        /** 显示节目进度 */
        UI_SHOW_EPG_PROGRAMME_PROGRESS,

        /** 使用经典选台界面 */
        UI_USE_CLASSIC_PANEL_SCREEN,

        /** 界面密度缩放比例 */
        UI_DENSITY_SCALE_RATIO,

        /** 界面字体缩放比例 */
        UI_FONT_SCALE_RATIO,

        /** 时间显示模式 */
        UI_TIME_SHOW_MODE,

        /** 画中画模式 */
        UI_PIP_MODE,

        /** ==================== 更新 ==================== */
        /** 更新强提醒（弹窗形式） */
        UPDATE_FORCE_REMIND,

        /** 更新下载代理（域名，空串=直连） */
        UPDATE_PROXY,

        /** ==================== 播放器 ==================== */
        /** 播放器 自定义ua */
        VIDEO_PLAYER_USER_AGENT,

        /** 播放器 加载超时 */
        VIDEO_PLAYER_LOAD_TIMEOUT,

        /** 播放器 画面比例 */
        VIDEO_PLAYER_ASPECT_RATIO,

        /** 播放器 回看快进/快退步长（毫秒） */
        VIDEO_PLAYER_SEEK_STEP,
    }

    /** ==================== 应用 ==================== */
    /** 开机自启 */
    var appBootLaunch: Boolean
        get() = sp.getBoolean(KEY.APP_BOOT_LAUNCH.name, false)
        set(value) = sp.edit().putBoolean(KEY.APP_BOOT_LAUNCH.name, value).apply()

    /** 上一次最新版本 */
    var appLastLatestVersion: String
        get() = sp.getString(KEY.APP_LAST_LATEST_VERSION.name, "")!!
        set(value) = sp.edit().putString(KEY.APP_LAST_LATEST_VERSION.name, value).apply()

    /** 设备显示类型 */
    var appDeviceDisplayType: AppDeviceDisplayType
        get() = AppDeviceDisplayType.fromValue(sp.getInt(KEY.APP_DEVICE_DISPLAY_TYPE.name, 0))
        set(value) = sp.edit().putInt(KEY.APP_DEVICE_DISPLAY_TYPE.name, value.value).apply()

    /** ==================== 调式 ==================== */
    /** 显示fps */
    var debugShowFps: Boolean
        get() = sp.getBoolean(KEY.DEBUG_SHOW_FPS.name, false)
        set(value) = sp.edit().putBoolean(KEY.DEBUG_SHOW_FPS.name, value).apply()

    /** 播放器详细信息 */
    var debugShowVideoPlayerMetadata: Boolean
        get() = sp.getBoolean(KEY.DEBUG_SHOW_VIDEO_PLAYER_METADATA.name, false)
        set(value) = sp.edit().putBoolean(KEY.DEBUG_SHOW_VIDEO_PLAYER_METADATA.name, value).apply()

    /** ==================== 直播源 ==================== */
    /** 上一次直播源序号 */
    var iptvLastIptvIdx: Int
        get() = sp.getInt(KEY.IPTV_LAST_IPTV_IDX.name, 0)
        set(value) = sp.edit().putInt(KEY.IPTV_LAST_IPTV_IDX.name, value).apply()

    /** 换台反转 */
    var iptvChannelChangeFlip: Boolean
        get() = sp.getBoolean(KEY.IPTV_CHANNEL_CHANGE_FLIP.name, false)
        set(value) = sp.edit().putBoolean(KEY.IPTV_CHANNEL_CHANGE_FLIP.name, value).apply()

    /** 直播源精简 */
    var iptvSourceSimplify: Boolean
        get() = sp.getBoolean(KEY.IPTV_SOURCE_SIMPLIFY.name, false)
        set(value) = sp.edit().putBoolean(KEY.IPTV_SOURCE_SIMPLIFY.name, value).apply()

    /** 直播源 url */
    var iptvSourceUrl: String
        get() = (sp.getString(KEY.IPTV_SOURCE_URL.name, "")
            ?: "").ifBlank { Constants.IPTV_SOURCE_URL }
        set(value) = sp.edit().putString(KEY.IPTV_SOURCE_URL.name, value).apply()

    /** 直播源缓存时间（毫秒） */
    var iptvSourceCacheTime: Long
        get() = sp.getLong(KEY.IPTV_SOURCE_CACHE_TIME.name, Constants.IPTV_SOURCE_CACHE_TIME)
        set(value) = sp.edit().putLong(KEY.IPTV_SOURCE_CACHE_TIME.name, value).apply()

    /** 直播源可播放host列表 */
    var iptvPlayableHostList: Set<String>
        get() = sp.getStringSet(KEY.IPTV_PLAYABLE_HOST_LIST.name, emptySet()) ?: emptySet()
        set(value) = sp.edit().putStringSet(KEY.IPTV_PLAYABLE_HOST_LIST.name, value).apply()

    /** 直播源历史列表 */
    var iptvSourceUrlHistoryList: Set<String>
        get() = sp.getStringSet(KEY.IPTV_SOURCE_URL_HISTORY_LIST.name, emptySet()) ?: emptySet()
        set(value) = sp.edit().putStringSet(KEY.IPTV_SOURCE_URL_HISTORY_LIST.name, value).apply()

    private val sourceListJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    /** 内置默认直播源 id（固定排最前、不可删除） */
    const val DEFAULT_IPTV_SOURCE_ID = "__default__"

    /** 内置默认节目单源 id */
    const val DEFAULT_EPG_SOURCE_ID = "__default__"

    /**
     * 直播源列表（含内置默认源，永远排在第一位）。
     * 首次读取时若没有多源配置，则用旧的 iptvSourceUrl 迁移生成一条自定义源。
     */
    var iptvSourceList: List<MediaSource>
        get() {
            val raw = sp.getString(KEY.IPTV_SOURCE_LIST.name, "") ?: ""
            val list = if (raw.isBlank()) emptyList()
            else runCatching { sourceListJson.decodeFromString<List<MediaSource>>(raw) }
                .getOrDefault(emptyList())
            val defaultSource = MediaSource(
                id = DEFAULT_IPTV_SOURCE_ID,
                name = "默认",
                url = Constants.IPTV_SOURCE_URL,
                enabled = true,
            )
            if (list.isEmpty()) {
                // 从旧的单源配置迁移
                val legacy = iptvSourceUrl
                val migrated = if (legacy.isBlank() || legacy == Constants.IPTV_SOURCE_URL) emptyList()
                else listOf(MediaSource(id = "legacy_1", name = "自定义1", url = legacy, enabled = true))
                return listOf(defaultSource) + migrated
            }
            // 确保默认源存在且排首位
            val withoutDefault = list.filter { it.id != DEFAULT_IPTV_SOURCE_ID }
            return listOf(defaultSource) + withoutDefault
        }
        set(value) {
            // 不持久化默认源，只保存自定义项；读取时再补回默认源
            val custom = value.filter { it.id != DEFAULT_IPTV_SOURCE_ID }
            sp.edit().putString(KEY.IPTV_SOURCE_LIST.name, sourceListJson.encodeToString(custom)).apply()
        }

    /** 当前选中的直播源 id（内置默认源为 DEFAULT_IPTV_SOURCE_ID） */
    var iptvCurrentSourceId: String
        get() = sp.getString(KEY.IPTV_CURRENT_SOURCE_ID.name, DEFAULT_IPTV_SOURCE_ID)
            ?: DEFAULT_IPTV_SOURCE_ID
        set(value) = sp.edit().putString(KEY.IPTV_CURRENT_SOURCE_ID.name, value).apply()

    /**
     * 用户自定义节目单源列表（不含内置互补源；内置源始终后台加载）。
     * 首次读取时若有多源配置缺失，则用旧的 epgXmlUrl 迁移生成一条自定义源。
     */
    var epgSourceList: List<MediaSource>
        get() {
            val raw = sp.getString(KEY.EPG_SOURCE_LIST.name, "") ?: ""
            val list = if (raw.isBlank()) null
            else runCatching { sourceListJson.decodeFromString<List<MediaSource>>(raw) }.getOrNull()
            if (list == null) {
                val legacy = epgXmlUrl
                return if (legacy.isBlank() || legacy == Constants.EPG_XML_URL) emptyList()
                else listOf(MediaSource(id = "legacy_1", name = "自定义1", url = legacy, enabled = true))
            }
            return list
        }
        set(value) = sp.edit().putString(KEY.EPG_SOURCE_LIST.name, sourceListJson.encodeToString(value)).apply()

    /**
     * 内置互补节目单源列表（后台错峰加载，与自定义源合并去重）。
     * 默认取 Constants.EPG_BUILTIN_EXTRA_URLS；可由 assets/InitialConfig.json 首次导入覆盖，
     * 这样内置源失效时朋友改初始配置重装即可换源，无需改代码。
     */
    var epgBuiltinExtraUrls: List<String>
        get() {
            val raw = sp.getString(KEY.EPG_BUILTIN_EXTRA_LIST.name, "") ?: ""
            return if (raw.isBlank()) Constants.EPG_BUILTIN_EXTRA_URLS
            else runCatching { sourceListJson.decodeFromString<List<String>>(raw) }
                .getOrDefault(Constants.EPG_BUILTIN_EXTRA_URLS)
        }
        set(value) = sp.edit().putString(KEY.EPG_BUILTIN_EXTRA_LIST.name, sourceListJson.encodeToString(value)).apply()

    /** 是否启用数字选台 */
    var iptvChannelNoSelectEnable: Boolean
        get() = sp.getBoolean(KEY.IPTV_CHANNEL_NO_SELECT_ENABLE.name, true)
        set(value) = sp.edit().putBoolean(KEY.IPTV_CHANNEL_NO_SELECT_ENABLE.name, value).apply()

    /** 是否启用直播源频道收藏 */
    var iptvChannelFavoriteEnable: Boolean
        get() = sp.getBoolean(KEY.IPTV_CHANNEL_FAVORITE_ENABLE.name, true)
        set(value) = sp.edit().putBoolean(KEY.IPTV_CHANNEL_FAVORITE_ENABLE.name, value).apply()

    /** 显示直播源频道收藏列表 */
    var iptvChannelFavoriteListVisible: Boolean
        get() = sp.getBoolean(KEY.IPTV_CHANNEL_FAVORITE_LIST_VISIBLE.name, false)
        set(value) = sp.edit().putBoolean(KEY.IPTV_CHANNEL_FAVORITE_LIST_VISIBLE.name, value)
            .apply()

    /** 直播源频道收藏列表（旧版：仅频道名，供一次性迁移） */
    var iptvChannelFavoriteList: Set<String>
        get() = sp.getStringSet(KEY.IPTV_CHANNEL_FAVORITE_LIST.name, emptySet()) ?: emptySet()
        set(value) = sp.edit().putStringSet(KEY.IPTV_CHANNEL_FAVORITE_LIST.name, value).apply()

    /** 全局频道收藏（按「源 id + 频道名」区分，点收藏可播放对应源的该频道） */
    var iptvChannelFavoriteEntries: Set<FavoriteKey>
        get() = (sp.getStringSet(KEY.IPTV_CHANNEL_FAVORITE_ENTRIES.name, emptySet()) ?: emptySet())
            .mapNotNull { FavoriteKey.decode(it) }.toSet()
        set(value) = sp.edit().putStringSet(
            KEY.IPTV_CHANNEL_FAVORITE_ENTRIES.name,
            value.map { FavoriteKey.encode(it.sourceId, it.channelName) }.toSet()
        ).apply()

    /** 旧版按频道名收藏是否已迁移 */
    var iptvChannelFavoriteMigrated: Boolean
        get() = sp.getBoolean(KEY.IPTV_CHANNEL_FAVORITE_MIGRATED.name, false)
        set(value) = sp.edit().putBoolean(KEY.IPTV_CHANNEL_FAVORITE_MIGRATED.name, value).apply()

    /** ==================== 节目单 ==================== */
    /** 启用节目单 */
    var epgEnable: Boolean
        get() = sp.getBoolean(KEY.EPG_ENABLE.name, true)
        set(value) = sp.edit().putBoolean(KEY.EPG_ENABLE.name, value).apply()

    /** 节目单 xml url */
    var epgXmlUrl: String
        get() = (sp.getString(KEY.EPG_XML_URL.name, "") ?: "").ifBlank { Constants.EPG_XML_URL }
        set(value) = sp.edit().putString(KEY.EPG_XML_URL.name, value).apply()

    /** 节目单刷新时间阈值（小时） */
    var epgRefreshTimeThreshold: Int
        get() = sp.getInt(KEY.EPG_REFRESH_TIME_THRESHOLD.name, Constants.EPG_REFRESH_TIME_THRESHOLD)
        set(value) = sp.edit().putInt(KEY.EPG_REFRESH_TIME_THRESHOLD.name, value).apply()

    /** 节目单历史列表 */
    var epgXmlUrlHistoryList: Set<String>
        get() = sp.getStringSet(KEY.EPG_XML_URL_HISTORY_LIST.name, emptySet()) ?: emptySet()
        set(value) = sp.edit().putStringSet(KEY.EPG_XML_URL_HISTORY_LIST.name, value).apply()

    /** 节目预约列表（JSON） */
    var epgReservationList: String
        get() = sp.getString(KEY.EPG_RESERVATION_LIST.name, "") ?: ""
        set(value) = sp.edit().putString(KEY.EPG_RESERVATION_LIST.name, value).apply()

    /** ==================== 界面 ==================== */
    /** 显示节目进度 */
    var uiShowEpgProgrammeProgress: Boolean
        get() = sp.getBoolean(KEY.UI_SHOW_EPG_PROGRAMME_PROGRESS.name, true)
        set(value) = sp.edit().putBoolean(KEY.UI_SHOW_EPG_PROGRAMME_PROGRESS.name, value).apply()

    /** 使用经典选台界面 */
    var uiUseClassicPanelScreen: Boolean
        get() = sp.getBoolean(KEY.UI_USE_CLASSIC_PANEL_SCREEN.name, true)
        set(value) = sp.edit().putBoolean(KEY.UI_USE_CLASSIC_PANEL_SCREEN.name, value).apply()

    /** 界面密度缩放比例 */
    var uiDensityScaleRatio: Float
        get() = sp.getFloat(KEY.UI_DENSITY_SCALE_RATIO.name, 1f)
        set(value) = sp.edit().putFloat(KEY.UI_DENSITY_SCALE_RATIO.name, value).apply()

    /** 界面字体缩放比例 */
    var uiFontScaleRatio: Float
        get() = sp.getFloat(KEY.UI_FONT_SCALE_RATIO.name, 1f)
        set(value) = sp.edit().putFloat(KEY.UI_FONT_SCALE_RATIO.name, value).apply()

    /** 时间显示模式 */
    var uiTimeShowMode: UiTimeShowMode
        get() = UiTimeShowMode.fromValue(sp.getInt(KEY.UI_TIME_SHOW_MODE.name, 0))
        set(value) = sp.edit().putInt(KEY.UI_TIME_SHOW_MODE.name, value.value).apply()

    /** 画中画模式 */
    var uiPipMode: Boolean
        get() = sp.getBoolean(KEY.UI_PIP_MODE.name, false)
        set(value) = sp.edit().putBoolean(KEY.UI_PIP_MODE.name, value).apply()

    /** ==================== 更新 ==================== */
    /** 更新强提醒（弹窗形式） */
    var updateForceRemind: Boolean
        get() = sp.getBoolean(KEY.UPDATE_FORCE_REMIND.name, false)
        set(value) = sp.edit().putBoolean(KEY.UPDATE_FORCE_REMIND.name, value).apply()

    /** 更新下载代理（域名，空串=直连；非法值回落直连） */
    var updateProxy: String
        get() {
            val v = sp.getString(KEY.UPDATE_PROXY.name, "") ?: ""
            return if (v in Constants.GITHUB_PROXIES) v else ""
        }
        set(value) = sp.edit().putString(KEY.UPDATE_PROXY.name, value).apply()

    /** ==================== 播放器 ==================== */
    /** 播放器 自定义ua */
    var videoPlayerUserAgent: String
        get() = (sp.getString(KEY.VIDEO_PLAYER_USER_AGENT.name, "") ?: "").ifBlank {
            Constants.VIDEO_PLAYER_USER_AGENT
        }
        set(value) = sp.edit().putString(KEY.VIDEO_PLAYER_USER_AGENT.name, value).apply()

    /** 播放器 加载超时 */
    var videoPlayerLoadTimeout: Long
        get() = sp.getLong(KEY.VIDEO_PLAYER_LOAD_TIMEOUT.name, Constants.VIDEO_PLAYER_LOAD_TIMEOUT)
        set(value) = sp.edit().putLong(KEY.VIDEO_PLAYER_LOAD_TIMEOUT.name, value).apply()

    /** 播放器 画面比例 */
    var videoPlayerAspectRatio: VideoPlayerAspectRatio
        get() = VideoPlayerAspectRatio.fromValue(
            sp.getInt(KEY.VIDEO_PLAYER_ASPECT_RATIO.name, VideoPlayerAspectRatio.ORIGINAL.value)
        )
        set(value) = sp.edit().putInt(KEY.VIDEO_PLAYER_ASPECT_RATIO.name, value.value).apply()

    /** 播放器 回看快进/快退步长（毫秒） */
    var videoPlayerSeekStepMs: Long
        get() = sp.getLong(KEY.VIDEO_PLAYER_SEEK_STEP.name, 3000L)
        set(value) = sp.edit().putLong(KEY.VIDEO_PLAYER_SEEK_STEP.name, value).apply()

    enum class UiTimeShowMode(val value: Int) {
        /** 隐藏 */
        HIDDEN(0),

        /** 常显 */
        ALWAYS(1),

        /** 整点 */
        EVERY_HOUR(2),

        /** 半点 */
        HALF_HOUR(3);

        companion object {
            fun fromValue(value: Int): UiTimeShowMode {
                return entries.firstOrNull { it.value == value } ?: ALWAYS
            }
        }
    }

    enum class AppDeviceDisplayType(val value: Int) {
        /** tv端 */
        LEANBACK(0),

        /** 手机端 */
        MOBILE(1),

        /** 平板端 */
        PAD(2);

        companion object {
            fun fromValue(value: Int): AppDeviceDisplayType {
                return entries.firstOrNull { it.value == value } ?: LEANBACK
            }
        }
    }

    enum class VideoPlayerAspectRatio(val value: Int) {
        /** 原始 */
        ORIGINAL(0),

        /** 16:9 */
        SIXTEEN_NINE(1),

        /** 4:3 */
        FOUR_THREE(2),

        /** 自动拉伸 */
        AUTO(3);

        companion object {
            fun fromValue(value: Int): VideoPlayerAspectRatio {
                return entries.firstOrNull { it.value == value } ?: ORIGINAL
            }
        }
    }
}