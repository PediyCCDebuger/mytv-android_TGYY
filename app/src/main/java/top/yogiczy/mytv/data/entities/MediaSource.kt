package top.yogiczy.mytv.data.entities

import kotlinx.serialization.Serializable

/**
 * 命名媒体源（直播源 / 节目单源通用）
 *
 * [id] 为稳定唯一标识（生成时不重复），[name] 用户可编辑的显示名，
 * [url] 链接，[enabled] 是否启用。顺序由所在列表的下标决定。
 */
@Serializable
data class MediaSource(
    val id: String = "",
    val name: String = "",
    val url: String = "",
    val enabled: Boolean = true,
) {
    companion object {
        val EXAMPLE = MediaSource(
            id = "1",
            name = "源1",
            url = "https://example.com/list.m3u",
        )
    }
}
