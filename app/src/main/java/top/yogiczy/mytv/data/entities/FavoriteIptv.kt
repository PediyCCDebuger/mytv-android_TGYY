package top.yogiczy.mytv.data.entities

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 全局收藏的唯一键：直播源 id + 频道名。
 * 收藏按「源 + 频道名」保存，不同直播源的同名频道互不冲突，
 * 点击收藏时会回到对应直播源播放该源自己的频道地址。
 */
@Serializable
@Immutable
data class FavoriteKey(
    val sourceId: String = "",
    val channelName: String = "",
) {
    companion object {
        private val keyJson = Json { ignoreUnknownKeys = true }

        fun encode(sourceId: String, channelName: String): String =
            keyJson.encodeToString(FavoriteKey(sourceId, channelName))

        fun decode(raw: String): FavoriteKey? =
            runCatching { keyJson.decodeFromString<FavoriteKey>(raw) }.getOrNull()
    }
}

/**
 * 一条可展示的全局收藏：带来源源名称与该频道在所属源中的序号。
 */
@Immutable
data class FavoriteIptv(
    val sourceId: String = "",
    val sourceName: String = "",
    val iptv: Iptv = Iptv(),
    val channelNo: Int = 0,
) {
    val key: FavoriteKey get() = FavoriteKey(sourceId, iptv.channelName)
}
