package top.yogiczy.mytv.ui.utils

import androidx.compose.runtime.mutableIntStateOf
import top.yogiczy.mytv.data.entities.FavoriteIptv
import top.yogiczy.mytv.data.entities.FavoriteKey
import top.yogiczy.mytv.data.entities.IptvSourceEntry
import top.yogiczy.mytv.data.entities.IptvGroupList.Companion.iptvList

/**
 * 全局收藏（源 + 频道名）的迁移、组装与写入。
 *
 * 旧版只存频道名，升级后首次加载各直播源时把旧收藏展开到所有含该频道的源，
 * 并记住源 id，此后每个收藏项都指向明确的源与播放地址。
 */
object FavoriteStore {
    private val _version = mutableIntStateOf(0)
    val version: Int get() = _version.intValue

    fun notifyChanged() {
        _version.intValue++
    }

    /** 旧版按频道名收藏 → 按「源 + 频道名」一次性迁移 */
    fun migrateIfNeeded(entries: List<IptvSourceEntry>) {
        if (SP.iptvChannelFavoriteMigrated || entries.isEmpty()) return
        val legacy = SP.iptvChannelFavoriteList
        val expanded = linkedSetOf<FavoriteKey>()
        val matched = mutableSetOf<String>()
        entries.forEach { entry ->
            entry.groupList.iptvList.forEach { iptv ->
                if (legacy.contains(iptv.channelName)) {
                    expanded += FavoriteKey(entry.id, iptv.channelName)
                    matched += iptv.channelName
                }
            }
        }
        // 旧收藏里当前源中不存在的频道仍保留在默认源下，避免设置页计数凭空变少
        legacy.filter { it !in matched }.forEach {
            expanded += FavoriteKey(SP.DEFAULT_IPTV_SOURCE_ID, it)
        }
        SP.iptvChannelFavoriteEntries = expanded
        SP.iptvChannelFavoriteMigrated = true
        notifyChanged()
    }

    /** 按直播源顺序组装所有收藏项；每个源内同名频道只保留第一条 */
    fun buildFavorites(
        entries: List<IptvSourceEntry>,
        keys: Set<FavoriteKey>,
    ): List<FavoriteIptv> {
        if (keys.isEmpty()) return emptyList()
        return entries.flatMap { entry ->
            entry.groupList.iptvList
                .mapIndexed { index, iptv -> (index + 1) to iptv }
                .filter { (_, iptv) -> keys.contains(FavoriteKey(entry.id, iptv.channelName)) }
                .distinctBy { (_, iptv) -> iptv.channelName }
                .map { (no, iptv) ->
                    FavoriteIptv(
                        sourceId = entry.id,
                        sourceName = entry.name,
                        iptv = iptv,
                        channelNo = no,
                    )
                }
        }
    }

    fun toggle(key: FavoriteKey): Boolean {
        val current = SP.iptvChannelFavoriteEntries
        val added = !current.contains(key)
        SP.iptvChannelFavoriteEntries = if (added) current + key else current - key
        notifyChanged()
        return added
    }

    fun clear() {
        SP.iptvChannelFavoriteEntries = emptySet()
        SP.iptvChannelFavoriteList = emptySet()
        SP.iptvChannelFavoriteMigrated = true
        notifyChanged()
    }
}
