package top.yogiczy.mytv.ui.utils

import androidx.compose.runtime.mutableStateListOf
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import top.yogiczy.mytv.data.entities.EpgReservation

/**
 * 节目预约记录（本地持久化）
 *
 * 用 Compose 可观察的列表，面板里的「已预约」标记能随操作即时刷新。
 */
object ReservationStore {
    private val json = Json { ignoreUnknownKeys = true }

    private val _list = mutableStateListOf<EpgReservation>()
    val list: List<EpgReservation> get() = _list

    private var loaded = false

    fun load() {
        if (loaded) return
        loaded = true
        val raw = runCatching { SP.epgReservationList }.getOrNull().orEmpty()
        if (raw.isBlank()) return
        runCatching {
            _list.clear()
            _list.addAll(json.decodeFromString<List<EpgReservation>>(raw))
        }
    }

    private fun persist() {
        SP.epgReservationList = json.encodeToString(_list.toList())
    }

    fun isReserved(channelName: String, startAt: Long): Boolean =
        _list.any { it.channelName == channelName && it.startAt == startAt }

    /** 切换预约状态，返回 true 表示本次是「新增预约」 */
    fun toggle(reservation: EpgReservation): Boolean {
        val index = _list.indexOfFirst {
            it.channelName == reservation.channelName && it.startAt == reservation.startAt
        }
        return if (index >= 0) {
            _list.removeAt(index)
            persist()
            false
        } else {
            _list.add(reservation)
            persist()
            true
        }
    }

    fun remove(reservation: EpgReservation) {
        val index = _list.indexOfFirst {
            it.channelName == reservation.channelName && it.startAt == reservation.startAt
        }
        if (index >= 0) {
            _list.removeAt(index)
            persist()
        }
    }

    /** 清掉已经结束的预约 */
    fun pruneExpired(now: Long) {
        if (_list.removeAll { it.endAt > 0 && it.endAt < now }) persist()
    }
}
