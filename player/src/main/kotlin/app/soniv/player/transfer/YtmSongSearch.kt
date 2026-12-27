package app.soniv.player.transfer

import app.soniv.innertube.InnerTube
import app.soniv.innertube.Track
import app.soniv.innertube.songsNamed
import app.soniv.innertube.songsNamedAsAccount
import app.soniv.innertube.songsWithIds
import app.soniv.innertube.videosNamed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** [SongSearch] on YouTube Music. */
class YtmSongSearch(private val api: InnerTube) : SongSearch {
    override val signedIn: Boolean get() = api.account != null

    override suspend fun songs(query: String, asAccount: Boolean): List<Track> =
        withContext(Dispatchers.IO) { if (asAccount) api.songsNamedAsAccount(query) else api.songsNamed(query) }

    override suspend fun videos(query: String): List<Track> = withContext(Dispatchers.IO) { api.videosNamed(query) }

    override suspend fun byId(ids: List<String>): List<Track> = withContext(Dispatchers.IO) { api.songsWithIds(ids) }
}
