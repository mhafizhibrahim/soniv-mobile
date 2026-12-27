package app.soniv.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import app.soniv.R
import app.soniv.innertube.Card
import app.soniv.innertube.Track
import app.soniv.player.PlaySource
import app.soniv.player.SourceKind
import app.soniv.ui.AppModel
import app.soniv.ui.CardRow
import app.soniv.ui.CollageArt
import app.soniv.ui.collageTop
import app.soniv.ui.Collection
import app.soniv.ui.CollectionScreen
import app.soniv.ui.Downloadable
import app.soniv.ui.Entry
import app.soniv.ui.Icons
import app.soniv.ui.Load
import app.soniv.ui.LocalContentFilter
import app.soniv.ui.Route
import app.soniv.ui.openCard

/** How many forgotten favorites Home shows; the page behind the heading has them all. */
private const val FORGOTTEN_SHOWN = 20

/** Songs heard a lot some time ago and hardly since. */
internal val forgottenSection = HomeSection { feed ->
    row(feed, "forgotten", R.string.forgotten_favorites, feed.own.forgotten.take(FORGOTTEN_SHOWN).map { it.asCard() }) { Route.Forgotten }
}

/** Songs and releases not played yet, by the artists heard lately. */
internal val fromArtistsSection = HomeSection { feed -> row(feed, "from artists", R.string.from_your_artists, feed.own.artists) { title -> Route.Cards(title, feed.own.artists) } }

/** [all] is the page with everything in the row, from its title. */
private fun LazyListScope.row(feed: HomeFeed, key: String, title: Int, cards: List<Card>, all: (String) -> Route) {
    val ui = feed.ui
    val menu = feed.cardMenu
    val m = feed.next()
    val head = feed.heading(m)
    item(key = "title/$key", contentType = "title") {
        val words = stringResource(title)
        HomeHeading(words, head, feed.arrange) { ui.go(all(words)) }
    }
    item(key = key, contentType = ShelfLook.Covers) { Box(m) { CardRow(cards, onLongPress = menu) { c, o -> openCard(c, ui, o) } } }
}

/** The page of forgotten favorites, played and downloaded like a playlist. */
@Composable
internal fun ForgottenPage(entry: Entry, model: AppModel) {
    val own by model.ownRows.own.collectAsState()
    // Opened by itself, after the app was ended in the background.
    LaunchedEffect(Unit) { if (!own.ready) model.ownRows.refresh() }
    val filter = LocalContentFilter.current
    val tracks: List<Track> = remember(own, filter) { own.by(filter).forgotten }
    val title = stringResource(R.string.forgotten_favorites)
    val c = if (!own.ready) null else Collection(
        title = title, thumbs = emptyList(), by = emptyList(),
        meta = pluralStringResource(R.plurals.songs_count, tracks.size, tracks.size),
        description = stringResource(R.string.forgotten_favorites_detail),
        tracks = tracks, numbered = false, more = emptyList(),
        source = PlaySource(SourceKind.Songs, title),
        sortId = HomeParts.FORGOTTEN,
        radio = null, shareUrl = null,
        art = { m -> CollageArt(tracks, m) },
        artTop = remember(tracks) { collageTop(tracks) },
        empty = stringResource(R.string.forgotten_favorites_none),
        emptyIcon = Icons.History,
        download = Downloadable(null) { tracks },
        tintFromSongs = true,
    )
    val load: Load<Unit> = if (own.ready) Load.Ready(Unit) else Load.Loading
    CollectionScreen(entry, title, emptyList(), c, load, hasMore = false, failedMore = false, busy = false, onMore = {}, onRetry = {})
}
