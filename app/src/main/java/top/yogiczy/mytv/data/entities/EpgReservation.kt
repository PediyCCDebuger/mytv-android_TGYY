package top.yogiczy.mytv.data.entities

import kotlinx.serialization.Serializable

/**
 * 节目预约：到点后自动切到对应频道
 *
 * 用频道名 + 节目开始时间作为唯一标识（同一频道同一时间只会有一个节目）。
 */
@Serializable
data class EpgReservation(
    val channelName: String = "",
    val title: String = "",
    val startAt: Long = 0,
    val endAt: Long = 0,
)
