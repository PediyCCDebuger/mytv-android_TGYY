package top.yogiczy.mytv.data.repositories.epg

import android.util.Xml
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import top.yogiczy.mytv.AppGlobal
import top.yogiczy.mytv.data.entities.Epg
import top.yogiczy.mytv.data.entities.EpgList
import top.yogiczy.mytv.data.entities.EpgProgramme
import top.yogiczy.mytv.data.entities.EpgProgrammeList
import top.yogiczy.mytv.data.repositories.CacheStorage
import top.yogiczy.mytv.data.repositories.FileCacheRepository
import top.yogiczy.mytv.data.utils.Constants
import top.yogiczy.mytv.utils.Logger
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream
import kotlin.coroutines.coroutineContext

/**
 * 节目单获取
 */
class EpgRepository(cacheKey: String = "") : FileCacheRepository("epg${cacheKey}.json") {
    private val log = Logger.create(javaClass.simpleName)
    private val cacheKey = cacheKey

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(Constants.EPG_SOURCE_LOAD_TIMEOUT, TimeUnit.MILLISECONDS)
            .build()
    }

    private data class ParseOutcome(
        val epgList: EpgList,
        val validFormat: Boolean,
    )

    /**
     * 流式解析节目单 xml（低内存，兼容 60MB+ 的大源）。
     * 使用可变列表累积，避免逐条复制造成 O(n²) 与巨量临时对象。
     * 同时识别是否为合法 XMLTV（<tv> 根节点/频道/节目），供缓存更新前做格式校验。
     */
    private suspend fun parseFromXml(
        input: InputStream,
        filteredChannels: List<String> = emptyList(),
    ): ParseOutcome = withContext(Dispatchers.Default) {
        val parser: XmlPullParser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(input, null)

        // channelId -> 可变节目列表；同时映射频道显示名
        val programmesMap = LinkedHashMap<String, MutableList<EpgProgramme>>()
        val channelNames = LinkedHashMap<String, String>()

        // 预过滤按归一化键匹配（剥离 4K/高清等后缀、去空白、转小写）：
        // 直播源是「广东卫视4K」而节目单只有「广东卫视」、或反过来时，
        // 精确名单过滤会把有用的 EPG 频道整路丢掉，导致 4K 频道无节目单。
        val filteredKeys: Set<String> =
            if (filteredChannels.isEmpty()) emptySet()
            else filteredChannels.map { EpgList.epgMatchKey(it) }.filter { it.isNotEmpty() }.toHashSet()

        val timeFormat = SimpleDateFormat("yyyyMMddHHmmss Z", Locale.getDefault())
        var sawTvRoot = false
        var sawChannel = false
        var sawProgramme = false
        var parseFailed = false

        fun parseTime(time: String): Long {
            if (time.length < 14) return 0
            return runCatching { timeFormat.parse(time)?.time ?: 0 }.getOrDefault(0)
        }

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "tv" -> sawTvRoot = true
                    "channel" -> {
                        sawChannel = true
                        val channelId = parser.getAttributeValue(null, "id") ?: ""
                        var channelName = ""
                        // 读取 display-name（可能没有，容错）
                        try {
                            if (parser.nextTag() == XmlPullParser.START_TAG && parser.name == "display-name") {
                                channelName = parser.nextText()
                            }
                        } catch (_: Exception) {
                        }
                        if (filteredKeys.isEmpty() ||
                            (channelName.isNotEmpty() && filteredKeys.contains(EpgList.epgMatchKey(channelName)))
                        ) {
                            channelNames[channelId] = channelName
                            // Map.putIfAbsent 是 Java 8 默认方法，Android API 24 才有，
                            // 低版本会抛 NoSuchMethodError，改用 containsKey + put 等价实现。
                            if (!programmesMap.containsKey(channelId)) {
                                programmesMap[channelId] = mutableListOf()
                            }
                        }
                    }

                    "programme" -> {
                        sawProgramme = true
                        val channelId = parser.getAttributeValue(null, "channel") ?: ""
                        if (programmesMap.containsKey(channelId)) {
                            val startTime = parser.getAttributeValue(null, "start") ?: ""
                            val stopTime = parser.getAttributeValue(null, "stop") ?: ""
                            var title = ""
                            try {
                                if (parser.nextTag() == XmlPullParser.START_TAG && parser.name == "title") {
                                    title = parser.nextText()
                                }
                            } catch (_: Exception) {
                            }
                            programmesMap[channelId]!!.add(
                                EpgProgramme(
                                    startAt = parseTime(startTime),
                                    endAt = parseTime(stopTime),
                                    title = title,
                                )
                            )
                        }
                    }
                }
            }
            eventType = try {
                parser.next()
            } catch (_: Exception) {
                parseFailed = true
                XmlPullParser.END_DOCUMENT
            }
        }

        val epgList = EpgList(channelNames.map { (id, name) ->
            Epg(name, EpgProgrammeList(programmesMap[id]?.sortedBy { it.startAt } ?: emptyList()))
        })
        val validFormat = !parseFailed && (sawTvRoot || sawChannel || sawProgramme)
        log.i("解析节目单完成，共${epgList.size}个频道，格式校验=${validFormat}")
        ParseOutcome(epgList, validFormat)
    }

    /** 根据文件魔数自动识别 gzip / 明文 XML，避免只依赖 url 后缀 */
    private fun openRawStream(file: File): InputStream {
        val buffered = BufferedInputStream(FileInputStream(file))
        buffered.mark(2)
        val b1 = buffered.read()
        val b2 = buffered.read()
        buffered.reset()
        return if (b1 == 0x1f && b2 == 0x8b) GZIPInputStream(buffered) else buffered
    }

    private suspend fun parseRawFile(file: File, filteredChannels: List<String>): ParseOutcome {
        return openRawStream(file).use { input ->
            parseFromXml(input, filteredChannels)
        }
    }

    private fun readParsedCache(file: File): EpgList? {
        if (!file.exists()) return null
        return runCatching {
            EpgList(Json.decodeFromString<List<Epg>>(file.readText()))
        }.getOrNull()
    }

    private fun writeParsedCache(file: File, epgList: EpgList) {
        runCatching {
            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeText(Json.encodeToString(epgList.value))
            if (file.exists()) file.delete()
            if (!tmp.renameTo(file)) {
                tmp.copyTo(file, overwrite = true)
                tmp.delete()
            }
        }.onFailure { log.w("写入节目单解析缓存失败", it) }
    }

    /**
     * 流式下载远端到临时文件，同时计算 SHA-256 与字节数（不把整份文件读进内存）。
     */
    private suspend fun downloadToFile(url: String, target: File): String =
        withContext(Dispatchers.IO) {
            log.d("获取远程节目单xml: $url")
            val request = Request.Builder().url(url).build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw Exception("获取远程节目单xml失败: ${response.code}")
                }
                val body = response.body ?: throw Exception("获取远程节目单xml失败: 空响应")
                val digest = MessageDigest.getInstance("SHA-256")
                body.byteStream().use { input ->
                    target.outputStream().buffered().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            coroutineContext.ensureActive()
                            val n = input.read(buffer)
                            if (n < 0) break
                            output.write(buffer, 0, n)
                            digest.update(buffer, 0, n)
                        }
                        output.flush()
                    }
                }
                digest.digest().joinToString("") { "%02x".format(it) }
            }
        }

    private fun replaceFile(temp: File, target: File) {
        if (target.exists()) target.delete()
        if (!temp.renameTo(target)) {
            temp.copyTo(target, overwrite = true)
            temp.delete()
        }
    }

    private fun channelTag(filteredChannels: List<String>): String {
        return CacheStorage.sha256Hex(filterStatusKey(filteredChannels).toByteArray()).take(12)
    }

    private fun filterStatusKey(filteredChannels: List<String>): String =
        // v2：预过滤从精确名单改为归一化键匹配，旧缓存按旧规则过滤可能缺频道，
        // 键里带版本号让所有旧缓存自然失效一次
        "v2\n" + filteredChannels.sorted().joinToString("\n")

    /**
     * 获取节目单。
     *
     * 新增自定义节目单源（verifyAlways = true）：每次加载都对比远端与本地缓存文件 hash，
     * hash 相同不更新；不同则要求远端非 0 字节且 XMLTV 格式正确才覆盖缓存，
     * 否则（0 字节 / 格式错误 / 网络失败）继续使用原来正常的缓存。
     *
     * 默认与内置互补源（verifyAlways = false）：保持每天刷新一次的策略，
     * 刷新时同样先校验格式，避免把正常的旧缓存覆盖坏。
     */
    suspend fun getEpgList(
        xmlUrl: String,
        filteredChannels: List<String> = emptyList(),
        refreshTimeThreshold: Int,
        verifyAlways: Boolean = false,
    ): EpgList = withContext(Dispatchers.Default) {
        try {
            if (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) < refreshTimeThreshold) {
                log.d("未到时间点，不刷新节目单")
                return@withContext EpgList()
            }

            val rawFile = CacheStorage.file("epg${cacheKey}.raw")
            val parsedFile = CacheStorage.file(
                "epg${cacheKey}.${channelTag(filteredChannels)}.json"
            )
            val oldParsed = readParsedCache(parsedFile)
            val oldRawUsable = rawFile.exists() && rawFile.length() > 0
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val freshToday = oldRawUsable &&
                    dateFormat.format(Date(rawFile.lastModified())) == dateFormat.format(Date())

            // 默认/内置源：当天已更新过且解析缓存可用，直接用缓存
            if (!verifyAlways && freshToday) {
                val parsed = oldParsed ?: runCatching {
                    val outcome = parseRawFile(rawFile, filteredChannels)
                    if (outcome.validFormat) {
                        writeParsedCache(parsedFile, outcome.epgList)
                        outcome.epgList
                    } else null
                }.getOrNull()
                if (parsed != null) return@withContext parsed
            }

            var temp: File? = null
            try {
                temp = File.createTempFile("epg${cacheKey}.", ".tmp", AppGlobal.cacheDir)
                val remoteHash = downloadToFile(xmlUrl, temp)
                val remoteSize = temp.length()
                val oldHash = if (oldRawUsable) CacheStorage.sha256Hex(rawFile) else null

                if (oldRawUsable && remoteHash == oldHash) {
                    // hash 一致：远端没变化，不更新缓存，直接用旧缓存
                    temp.delete()
                    temp = null
                    val parsed = oldParsed ?: runCatching {
                        val outcome = parseRawFile(rawFile, filteredChannels)
                        if (outcome.validFormat) {
                            writeParsedCache(parsedFile, outcome.epgList)
                            outcome.epgList
                        } else null
                    }.getOrNull()
                    if (parsed != null) {
                        log.d("节目单内容未变化(hash一致)，不更新: $xmlUrl")
                        return@withContext parsed
                    }
                    throw Exception("节目单缓存不可用")
                }

                if (remoteSize == 0L) {
                    // 0 字节：不更新，沿用旧缓存
                    temp.delete()
                    temp = null
                    log.w("远端节目单为 0 字节，不更新，保持旧缓存: $xmlUrl")
                    val parsed = oldParsed ?: if (oldRawUsable) runCatching {
                        val outcome = parseRawFile(rawFile, filteredChannels)
                        if (outcome.validFormat) {
                            writeParsedCache(parsedFile, outcome.epgList)
                            outcome.epgList
                        } else null
                    }.getOrNull() else null
                    if (parsed != null) return@withContext parsed
                    throw Exception("远端节目单为空且没有可用旧缓存")
                }

                val outcome = parseRawFile(temp, filteredChannels)
                if (!outcome.validFormat) {
                    // 格式不正确：不更新，沿用旧缓存
                    temp.delete()
                    temp = null
                    log.w("远端节目单格式不正确，不更新，保持旧缓存: $xmlUrl")
                    val parsed = oldParsed ?: if (oldRawUsable) runCatching {
                        val outcomeOld = parseRawFile(rawFile, filteredChannels)
                        if (outcomeOld.validFormat) {
                            writeParsedCache(parsedFile, outcomeOld.epgList)
                            outcomeOld.epgList
                        } else null
                    }.getOrNull() else null
                    if (parsed != null) return@withContext parsed
                    throw Exception("节目单格式不正确且没有可用旧缓存")
                }

                // 非 0 字节且格式正确：更新缓存与解析结果
                val tmp = temp
                replaceFile(tmp, rawFile)
                temp = null
                writeParsedCache(parsedFile, outcome.epgList)
                log.i("节目单已更新: $xmlUrl（${outcome.epgList.size}个频道）")
                outcome.epgList
            } catch (ex: CancellationException) {
                temp?.delete()
                throw ex
            } catch (ex: Exception) {
                temp?.delete()
                // 网络失败/超时/异常：能读到任何旧缓存就继续用
                val fallback = oldParsed ?: if (oldRawUsable) runCatching {
                    val outcome = parseRawFile(rawFile, filteredChannels)
                    if (outcome.validFormat) {
                        writeParsedCache(parsedFile, outcome.epgList)
                        outcome.epgList
                    } else null
                }.getOrNull() else null
                if (fallback != null) {
                    log.w("节目单刷新失败，继续使用旧缓存: $xmlUrl", ex)
                    return@withContext fallback
                }
                throw ex
            }
        } catch (ex: CancellationException) {
            throw ex
        } catch (ex: Exception) {
            log.e("获取节目单失败", ex)
            throw Exception(ex)
        }
    }

    /** 清除全部节目单缓存（所有源、原始文件与解析缓存） */
    override fun clearCache() {
        CacheStorage.deleteByPrefix("epg")
    }

    companion object {
        /** 由 url 生成稳定的缓存键，保证多个 EPG 源各自独立缓存 */
        fun cacheKeyFor(url: String): String = "_" + (url.hashCode().toLong() and 0x7fffffff).toString(36)

        /**
         * 多源合并后的完整节目单持久化文件。
         * 合并结果此前只存内存（MainViewModel.merged），每次启动都要重新下载+解析+合并
         * 各源，导致进入频道后较长时间“无节目”。这里把最终合并结果落盘，
         * 下次启动先同步读出立即显示，再后台增量刷新覆盖。
         */
        private const val MERGED_CACHE_FILE = "epg_merged_all.json"

        fun readMergedCache(): EpgList? {
            val file = CacheStorage.file(MERGED_CACHE_FILE)
            if (!file.exists()) return null
            return runCatching {
                EpgList(Json.decodeFromString<List<Epg>>(file.readText()))
            }.getOrNull()?.takeIf { it.isNotEmpty() }
        }

        fun writeMergedCache(epgList: EpgList) {
            if (epgList.isEmpty()) return
            runCatching {
                val file = CacheStorage.file(MERGED_CACHE_FILE)
                val tmp = File(file.parentFile, file.name + ".tmp")
                tmp.writeText(Json.encodeToString(epgList.value))
                if (file.exists()) file.delete()
                if (!tmp.renameTo(file)) {
                    tmp.copyTo(file, overwrite = true)
                    tmp.delete()
                }
            }
        }
    }
}
