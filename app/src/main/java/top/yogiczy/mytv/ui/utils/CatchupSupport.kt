package top.yogiczy.mytv.ui.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import top.yogiczy.mytv.data.entities.Iptv
import java.net.HttpURLConnection
import java.net.URL

/**
 * 判断某个频道是否支持时移回看。
 *
 * 只有本机直播网关（127.0.0.1:8767）提供时移能力，它会把支持的频道 slug
 * 通过 /catchup 接口列出；不是走本机网关的直播源一律按不支持处理。
 */
object CatchupSupport {
    private const val ENDPOINT = "http://127.0.0.1:8767/catchup"

    private val supportedChannels = mutableSetOf<String>()
    private var loaded = false
    private var loading = false

    /**
     * 从播放地址里取出频道 slug：
     * http://127.0.0.1:8767/cctv1.m3u8 → cctv1
     */
    fun slugOf(url: String): String? {
        val authority = url.substringAfter("://", "").substringBefore("/").substringBefore("?")
        val host = authority.substringBefore(":")
        if (host != "127.0.0.1" && host != "localhost") return null

        val fileName = url.substringAfter("://", "")
            .substringAfter("/", "")
            .substringBefore("?")
            .substringAfterLast("/")
        if (!fileName.endsWith(".m3u8")) return null
        return fileName.removeSuffix(".m3u8").ifBlank { null }
    }

    suspend fun ensureLoaded(force: Boolean = false) {
        if (loading) return
        if (loaded && !force) return
        loading = true
        try {
            val text = withContext(Dispatchers.IO) {
                val conn = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 1500
                    readTimeout = 1500
                }
                try {
                    conn.inputStream.bufferedReader().use { it.readText() }
                } finally {
                    conn.disconnect()
                }
            }
            val channels = Json.parseToJsonElement(text).jsonObject["channels"]?.jsonArray
            if (channels != null) {
                supportedChannels.clear()
                channels.forEach { supportedChannels += it.jsonPrimitive.content }
                loaded = true
            }
        } catch (_: Exception) {
            // 网关未就绪时先当作不支持，下次调用会重试
        } finally {
            loading = false
        }
    }

    fun isSupported(iptv: Iptv): Boolean {
        val slug = iptv.urlList.firstNotNullOfOrNull { slugOf(it) } ?: return false
        return supportedChannels.contains(slug)
    }

    // 探测失败的频道在短时间内不再重复探测，避免每次按确认都白等几秒。
    // 瞬时失败（上游抖动、网络波动）很快会恢复，锁太久会让用户一直看到"不支持"
    private val probeFailAt = mutableMapOf<String, Long>()
    private const val PROBE_FAIL_TTL = 60_000L

    /**
     * 真正问一次网关：这个时段能不能取到回看流。
     *
     * 上游可能「受理请求但返回空地址」，光看频道是否在支持列表里并不够，
     * 所以点回看时做一次实际探测，失败就明确提示，而不是让播放器悄悄退回直播。
     */
    suspend fun probe(iptv: Iptv, startAt: Long, endAt: Long): Boolean {
        val slug = iptv.urlList.firstNotNullOfOrNull { slugOf(it) } ?: return false

        val failedAt = probeFailAt[slug]
        if (failedAt != null && System.currentTimeMillis() - failedAt < PROBE_FAIL_TTL) return false

        val ok = withContext(Dispatchers.IO) {
            runCatching {
                val url = "http://127.0.0.1:8767/catchup_probe?ch=$slug" +
                        "&start=${startAt / 1000}&end=${endAt / 1000}"
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 2000
                    readTimeout = 5000
                }
                try {
                    val text = conn.inputStream.bufferedReader().use { it.readText() }
                    Json.parseToJsonElement(text).jsonObject["ok"]?.jsonPrimitive?.content == "true"
                } finally {
                    conn.disconnect()
                }
            }.getOrDefault(false)
        }

        if (!ok) probeFailAt[slug] = System.currentTimeMillis()
        return ok
    }
}
