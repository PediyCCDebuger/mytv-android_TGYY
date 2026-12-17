package top.yogiczy.mytv.data.entities

import androidx.compose.runtime.Immutable

/**
 * 一个已加载的直播源：源配置 + 解析后的频道分组列表。
 */
@Immutable
data class IptvSourceEntry(
    val source: MediaSource = MediaSource(),
    val groupList: IptvGroupList = IptvGroupList(),
) {
    val name: String get() = source.name.ifBlank { "未命名" }
    val id: String get() = source.id
}
