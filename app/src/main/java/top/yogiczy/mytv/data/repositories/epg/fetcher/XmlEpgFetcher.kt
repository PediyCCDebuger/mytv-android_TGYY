package top.yogiczy.mytv.data.repositories.epg.fetcher

import okhttp3.Response

class XmlEpgFetcher : EpgFetcher {
    override fun isSupport(url: String): Boolean = url.endsWith(".xml")
    override fun fetch(response: Response) = response.body!!.byteStream()
}
