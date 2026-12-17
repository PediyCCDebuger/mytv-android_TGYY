package top.yogiczy.mytv.data.repositories.epg.fetcher

import okhttp3.Response
import java.util.zip.GZIPInputStream

class XmlGzEpgFetcher : EpgFetcher {
    override fun isSupport(url: String): Boolean = url.endsWith(".gz")
    override fun fetch(response: Response): java.io.InputStream =
        GZIPInputStream(response.body!!.byteStream())
}
