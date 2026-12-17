package top.yogiczy.mytv.ui.utils

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * 设置变更事件总线。
 *
 * 网页设置端 / TV 设置页修改直播源、节目单等配置后发出事件，
 * 主界面 ViewModel 收集后即时重新加载，无需重启 APP。
 */
object SettingsChangeBus {
    private val _events = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    val events: SharedFlow<Unit> = _events.asSharedFlow()

    fun notifyChanged() {
        _events.tryEmit(Unit)
    }
}
