package top.yogiczy.mytv.data.repositories.epg.fetcher

import okhttp3.Response
import java.io.ByteArrayInputStream

class DefaultEpgFetcher : EpgFetcher {
    override fun isSupport(url: String): Boolean = true
    override fun fetch(response: Response): java.io.InputStream =
        ByteArrayInputStream("<?xml version=\"1.0\" encoding=\"UTF-8\"?>".toByteArray())
}
