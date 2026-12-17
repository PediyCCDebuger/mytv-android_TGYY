package top.yogiczy.mytv.data.repositories.epg.fetcher

import okhttp3.Response
import java.io.InputStream

/**
 * 节目单获取接口。
 *
 * 返回流式 InputStream 而非整段字符串：内置互补源中有 60MB+ 的 XML，
 * 旧实现把整份 XML 拼进 StringBuilder 会在低内存设备上 OOM。
 */
interface EpgFetcher {
    fun isSupport(url: String): Boolean
    fun fetch(response: Response): InputStream

    companion object {
        val instances = listOf(
            XmlEpgFetcher(),
            XmlGzEpgFetcher(),
            DefaultEpgFetcher(),
        )
    }
}
