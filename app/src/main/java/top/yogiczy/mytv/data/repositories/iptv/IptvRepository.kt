package top.yogiczy.mytv.data.repositories.iptv

import top.yogiczy.mytv.AppGlobal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import top.yogiczy.mytv.data.entities.Iptv
import top.yogiczy.mytv.data.entities.IptvGroup
import top.yogiczy.mytv.data.entities.IptvGroupList
import top.yogiczy.mytv.data.entities.IptvList
import top.yogiczy.mytv.data.repositories.CacheStorage
import top.yogiczy.mytv.data.repositories.FileCacheRepository
import top.yogiczy.mytv.data.repositories.iptv.parser.DefaultIptvParser
import top.yogiczy.mytv.data.repositories.iptv.parser.IptvParser
import top.yogiczy.mytv.utils.Logger
import java.util.concurrent.TimeUnit

/**
 * 直播源获取
 */
class IptvRepository(private val cacheKey: String = "") :
    FileCacheRepository("iptv${cacheKey}.txt") {
    private val log = Logger.create(javaClass.simpleName)

    companion object {
        /** 由 url 生成稳定的缓存键，保证多个直播源各自独立缓存 */
        fun cacheKeyFor(url: String): String = "_" + (url.hashCode().toLong() and 0x7fffffff).toString(36)

        /** 共享客户端，带超时上限，避免失效直播源长期占用连接 */
        private val httpClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .callTimeout(15, TimeUnit.SECONDS)
                .build()
        }
    }

    /**
     * 获取远程直播源数据
     */
    private suspend fun fetchSource(sourceUrl: String) = withContext(Dispatchers.IO) {
        log.d("获取远程直播源: $sourceUrl")

        val request = Request.Builder().url(sourceUrl).build()

        try {
            with(httpClient.newCall(request).execute()) {
                if (!isSuccessful) {
                    throw Exception("获取远程直播源失败: $code")
                }

                return@with body!!.string()
            }
        } catch (ex: Exception) {
            log.e("获取远程直播源失败", ex)
            throw Exception("获取远程直播源失败，请检查网络连接", ex)
        }
    }

    /**
     * 简化规则
     */
    private fun simplifyTest(group: IptvGroup, iptv: Iptv): Boolean {
        return iptv.name.lowercase().startsWith("cctv") || iptv.name.endsWith("卫视")
    }

    /**
     * 解析并校验直播源格式。
     * 只接受真正的 m3u / tvbox 内容，且至少包含一个带有效播放地址的频道，
     * 避免空的 / 错误页面覆盖原有正常缓存。
     */
    private suspend fun parseSource(
        sourceUrl: String,
        sourceData: String,
        simplify: Boolean,
    ): IptvGroupList {
        val parser = IptvParser.instances.firstOrNull {
            it !is DefaultIptvParser && it.isSupport(sourceUrl, sourceData)
        } ?: throw Exception("不支持的直播源格式")

        val parsed = parser.parse(sourceData)
        val hasPlayableChannel = parsed.any { group ->
            group.iptvList.any { iptv -> iptv.urlList.any { it.isNotBlank() } }
        }
        if (!hasPlayableChannel) {
            throw Exception("直播源格式不正确或没有可用频道")
        }

        log.i("解析直播源完成：${parsed.size}个分组，${parsed.flatMap { it.iptvList }.size}个频道")

        if (simplify) {
            return IptvGroupList(parsed.map { group ->
                IptvGroup(
                    name = group.name, iptvList = IptvList(
                        group.iptvList.filter { iptv -> simplifyTest(group, iptv) }
                    )
                )
            }.filter { it.iptvList.isNotEmpty() })
        }

        return parsed
    }

    /**
     * 新增自定义源的安全缓存加载：
     * 1. 每次检查远端内容与本地缓存文件 SHA-256 是否一致，一致则不更新；
     * 2. hash 不同且远端为 0 字节：不更新，沿用旧缓存；
     * 3. 非 0 字节先校验 m3u / tvbox 格式与可用频道，格式正确才覆盖缓存；
     * 4. 下载失败 / 超时 / 格式错误时继续使用旧缓存（如果存在）。
     */
    private suspend fun getWithHashCheck(
        sourceUrl: String,
        simplify: Boolean,
    ): IptvGroupList = withContext(Dispatchers.IO) {
        val cacheFile = CacheStorage.file("iptv${cacheKey}.txt")
        val oldData = CacheStorage.readTextOrNull(cacheFile)?.takeIf { it.isNotBlank() }

        var remoteData: String? = null
        var fetchError: Exception? = null
        try {
            remoteData = fetchSource(sourceUrl)
        } catch (ex: Exception) {
            fetchError = ex
        }

        if (remoteData != null) {
            val remoteBytes = remoteData.toByteArray(Charsets.UTF_8)
            val remoteHash = CacheStorage.sha256Hex(remoteBytes)
            val oldHash = oldData?.let {
                CacheStorage.sha256Hex(it.toByteArray(Charsets.UTF_8))
            }

            if (oldData != null && remoteHash == oldHash) {
                log.d("直播源内容未变化(hash一致)，不更新缓存: $sourceUrl")
            } else if (remoteBytes.isEmpty() || remoteData.isBlank()) {
                // 远端 0 字节/空内容：不更新，沿用旧缓存
                log.w("直播源远端内容为空，保持旧缓存: $sourceUrl")
            } else {
                val parsedNew = runCatching {
                    parseSource(sourceUrl, remoteData, simplify)
                }.getOrNull()
                if (parsedNew != null) {
                    CacheStorage.writeText(cacheFile, remoteData)
                    log.i("直播源内容已更新: $sourceUrl")
                    return@withContext parsedNew
                } else {
                    log.w("直播源格式不正确，保持旧缓存: $sourceUrl")
                }
            }
        } else {
            log.w("直播源拉取失败，尝试使用旧缓存: $sourceUrl", fetchError)
        }

        if (oldData == null) {
            throw Exception("获取远程直播源失败或格式不正确", fetchError)
        }
        parseSource(sourceUrl, oldData, simplify)
    }

    /**
     * 获取直播源分组列表
     *
     * @param verifyRemoteHash 是否按「远端 hash 对比 + 0 字节保护 + 格式校验」安全更新缓存。
     *        新增的自定义源传 true；内置默认直播源保持原有缓存时间策略（传 false）。
     */
    suspend fun getIptvGroupList(
        sourceUrl: String,
        cacheTime: Long,
        simplify: Boolean = false,
        verifyRemoteHash: Boolean = false,
    ): IptvGroupList {
        try {
            if (verifyRemoteHash) {
                return getWithHashCheck(sourceUrl, simplify)
            }

            val sourceData = getOrRefresh(cacheTime) {
                fetchSource(sourceUrl)
            }
            return parseSource(sourceUrl, sourceData, simplify)
        } catch (ex: Exception) {
            log.e("获取直播源失败", ex)
            throw Exception(ex)
        }
    }

    /**
     * 读取 APP 内置到 assets 的 m3u（默认源 default_all.m3u / 备用源 fallback_yangshipin.m3u）。
     * 内置源固定不变、随包发布，不经过网络也不读写缓存，因此不存在冷启动竞态或“加载失败”。
     * sourceUrl 仅用于让解析器判定格式，传文件名即可。
     */
    suspend fun getBuiltinGroupList(assetName: String, simplify: Boolean = false): IptvGroupList {
        val data = withContext(Dispatchers.IO) {
            AppGlobal.appContext.assets.open(assetName).bufferedReader().use { it.readText() }
        }
        return parseSource(assetName, data, simplify)
    }

    /** 清除全部直播源缓存（包括所有多源缓存文件） */
    override fun clearCache() {
        CacheStorage.deleteByPrefix("iptv")
    }
}
