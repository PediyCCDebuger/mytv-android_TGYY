package top.yogiczy.mytv.data.entities

import androidx.compose.runtime.Immutable
import top.yogiczy.mytv.data.entities.Epg.Companion.currentProgrammes

@Immutable
data class EpgList(
    val value: List<Epg> = emptyList(),
) : List<Epg> by value {
    companion object {
        /** EPG 匹配时要剥离的画质/编码后缀（不区分大小写，从尾部反复剥离） */
        private val EPG_QUALITY_SUFFIXES = arrayOf(
            "4K", "8K", "超高清", "超清", "高清", "全高清", "蓝光", "标清",
            "FHD", "UHD", "HD", "SD", "HEVC", "H265", "CHANNEL",
        )

        /**
         * 频道名归一化键：去空白、去尾部画质后缀、转小写。
         * 用于「江苏卫视4K」「江苏卫视超高清」这类频道复用「江苏卫视」的节目单。
         */
        fun epgMatchKey(name: String): String {
            var s = name.trim().replace(" ", "").replace("\u3000", "")
            var changed = true
            while (changed && s.isNotEmpty()) {
                changed = false
                for (suffix in EPG_QUALITY_SUFFIXES) {
                    if (s.length > suffix.length &&
                        s.regionMatches(s.length - suffix.length, suffix, 0, suffix.length, ignoreCase = true)
                    ) {
                        s = s.substring(0, s.length - suffix.length)
                        changed = true
                    }
                }
            }
            return s.lowercase()
        }

        /** 频道对应节目单：先精确匹配，再按归一化键模糊匹配（4K/高清频道共用基础频道的节目单）。
         *  名称命中但节目为空、或节目全是过期数据的“空壳频道”不作为最终结果，
         *  继续尝试匹配有当前节目的频道——多个互补源中基础频道常有当天数据，
         *  而 4K 变体条目可能只有旧日期的节目。 */
        fun EpgList.firstForIptv(iptv: Iptv): Epg? {
            fun Epg.hasCurrent(): Boolean = currentProgrammes() != null
            val key = epgMatchKey(iptv.channelName)
            var emptyExact: Epg? = null

            // 第一轮：优先选有“当前节目”的条目，精确名优先于模糊名
            val exact = firstOrNull { it.channel == iptv.channelName }
            if (exact != null) {
                if (exact.hasCurrent()) return exact
                if (exact.programmes.isNotEmpty()) emptyExact = exact
            }
            if (key.isNotEmpty()) {
                val fuzzyLive = firstOrNull {
                    it !== exact && epgMatchKey(it.channel) == key && it.hasCurrent()
                }
                if (fuzzyLive != null) return fuzzyLive
            }

            // 第二轮：没有当前节目时，退回有任意节目的条目，精确名优先
            if (emptyExact != null) return emptyExact
            if (key.isNotEmpty()) {
                val fuzzy = firstOrNull {
                    it.channel != iptv.channelName && epgMatchKey(it.channel) == key && it.programmes.isNotEmpty()
                }
                if (fuzzy != null) return fuzzy
            }
            return exact
        }

        /**
         * 当前节目/下一个节目
         */
        fun EpgList.currentProgrammes(iptv: Iptv): EpgProgrammeCurrent? {
            return firstForIptv(iptv)?.currentProgrammes()
        }

        /**
         * 合并两份节目单：按频道名聚合，同一频道的节目按开始时间去重并排序。
         * 用于多个 EPG 源互补——某个源缺频道/缺某天时由其他源补齐。
         * 相同 startAt 的节目保留先出现的源（主源优先），但标题更完整者优先。
         */
        fun EpgList.mergeFrom(other: EpgList): EpgList {
            if (this.isEmpty()) return other
            if (other.isEmpty()) return this

            val result = LinkedHashMap<String, Epg>()
            this.forEach { result[it.channel] = it }

            other.forEach { incoming ->
                val existing = result[incoming.channel]
                if (existing == null) {
                    result[incoming.channel] = incoming
                } else {
                    // 以 startAt 为键去重：优先保留标题更长（信息更完整）的一条
                    val merged = LinkedHashMap<Long, EpgProgramme>()
                    existing.programmes.forEach { merged[it.startAt] = it }
                    incoming.programmes.forEach { p ->
                        val old = merged[p.startAt]
                        if (old == null || p.title.length > old.title.length) {
                            merged[p.startAt] = p
                        }
                    }
                    result[incoming.channel] = existing.copy(
                        programmes = EpgProgrammeList(merged.values.sortedBy { it.startAt })
                    )
                }
            }
            return EpgList(result.values.toList())
        }
    }
}