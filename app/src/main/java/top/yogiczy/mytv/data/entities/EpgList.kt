package top.yogiczy.mytv.data.entities

import androidx.compose.runtime.Immutable
import top.yogiczy.mytv.data.entities.Epg.Companion.currentProgrammes

@Immutable
data class EpgList(
    val value: List<Epg> = emptyList(),
) : List<Epg> by value {
    companion object {
        /**
         * 当前节目/下一个节目
         */
        fun EpgList.currentProgrammes(iptv: Iptv): EpgProgrammeCurrent? {
            return firstOrNull { it.channel == iptv.channelName }?.currentProgrammes()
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