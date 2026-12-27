package app.soniv.ui.stats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.soniv.R
import app.soniv.innertube.Thumb
import app.soniv.player.PlaySource
import app.soniv.player.Recap
import app.soniv.player.Recaps
import app.soniv.player.SourceKind
import app.soniv.player.StatsMath
import app.soniv.ui.AppModel
import app.soniv.ui.Cover
import app.soniv.ui.EmptyPage
import app.soniv.ui.GlassHeader
import app.soniv.ui.Icons
import app.soniv.ui.LocalUi
import app.soniv.ui.PageTitle
import app.soniv.ui.PlayPill
import app.soniv.ui.Route
import app.soniv.ui.SheetButton
import app.soniv.ui.Ytm
import app.soniv.ui.arrive
import app.soniv.ui.glass.underGlass
import app.soniv.ui.headerScroll
import app.soniv.ui.pageEndPadding
import app.soniv.ui.pluralString
import app.soniv.ui.rememberArrival
import app.soniv.ui.rememberToday
import app.soniv.ui.routeFor
import app.soniv.ui.settings.Divider
import app.soniv.ui.skeletonItem
import app.soniv.ui.statusTop
import app.soniv.ui.tight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A look back on [year]: its time, its artist, songs and albums, its months and what stood out. */
@Composable
fun RecapPage(year: Int, model: AppModel) {
    val ui = LocalUi.current
    val listening = model.services.listening
    val today = rememberToday()
    var recap by remember { mutableStateOf<Recap?>(null) }
    var read by remember { mutableStateOf(false) }
    LaunchedEffect(year, today) {
        val plays = listening.plays()
        recap = withContext(Dispatchers.Default) { Recaps.of(plays, year, today) }
        read = true
    }
    val arrival = rememberArrival(read)
    val words = rememberStatsWords(today)
    var open by rememberSaveable { mutableStateOf("") }
    val toggle = { list: String -> { open = if (list in open) open.replace(list, "") else open + list } }
    val playing by ui.player.state.collectAsState()

    val title = stringResource(R.string.recap_title, year)
    val list = rememberLazyListState()
    val scrolled by remember { derivedStateOf { list.headerScroll() > 6f } }
    val collapsed by remember { derivedStateOf { list.headerScroll() > 60f } }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(state = list, modifier = Modifier.underGlass().fillMaxSize(), contentPadding = pageEndPadding()) {
            item(key = "title") { Box(Modifier.padding(top = statusTop() + 60.dp)) { PageTitle(title) } }
            val s = recap?.stats
            if (!read) {
                skeletonItem { RecapSkeleton() }
            } else if (s == null) {
                item(key = "empty") {
                    EmptyPage(Icons.Crown, stringResource(R.string.no_recap_yet), stringResource(R.string.recap_not_yet, year), action = stringResource(R.string.recap_see_stats)) {
                        // Mostly opened from there: then back to it.
                        if (ui.nav.under?.route == Route.Stats) ui.nav.pop() else ui.go(Route.Stats)
                    }
                }
            } else {
                item(key = "sum") {
                    Panel(Modifier.arrive(arrival, 0)) {
                        Column(Modifier.padding(14.dp)) {
                            val minutes = (s.heardMs / StatsMath.MINUTE_MS).toInt()
                            Text(words.number(minutes), color = Ytm.accentText, fontSize = 48.sp, lineHeight = 1.05.em, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.04).em)
                            Text(ui.plural(R.plurals.recap_minutes, minutes), color = Ytm.text, style = tight(16.sp, FontWeight.SemiBold))
                            Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Figure(words.number(s.songs), pluralString(R.plurals.stats_songs, s.songs), Modifier.weight(1f))
                                Figure(words.number(s.artists), pluralString(R.plurals.stats_artists, s.artists), Modifier.weight(1f))
                                Figure(words.number(s.longest?.days ?: 0), stringResource(R.string.stats_longest), Modifier.weight(1.4f))
                            }
                        }
                    }
                }
                item(key = "best") {
                    Panel(Modifier.arrive(arrival, 1)) {
                        s.topArtists.firstOrNull()?.let { a ->
                            val route = routeFor(a.item.link)
                            Best(a.item.thumbs, CircleShape, stringResource(R.string.recap_top_artist), a.item.link.name, words.playsAndTime(a.plays, a.heardMs), route?.let { r -> { ui.go(r) } })
                            Divider()
                        }
                        s.topSongs.firstOrNull()?.let { t ->
                            Best(t.item.thumbs, Ytm.corners.thumb(16), stringResource(R.string.recap_top_song), t.item.title, words.playsAndTime(t.plays, t.heardMs)) { ui.player.play(t.item) }
                        }
                    }
                }
                item(key = "play") {
                    val songs = s.topSongs.map { it.item }
                    val name = stringResource(R.string.recap_playlist, year)
                    Row(Modifier.arrive(arrival, 2).padding(start = 16.dp, end = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PlayPill(enabled = songs.isNotEmpty()) { ui.player.playAll(songs, PlaySource(SourceKind.Songs, name)) }
                        SheetButton(stringResource(R.string.recap_save), filled = false, enabled = songs.isNotEmpty()) { ui.library.createWith(name, songs) { ui.toast(it) } }
                    }
                }
                topSongs(s.topSongs, words, ui, playing.mediaId, "songs" in open, toggle("songs"))
                topArtists(s.topArtists, words, ui, "artists" in open, toggle("artists"))
                topAlbums(s.topAlbums, words, ui, "albums" in open, toggle("albums"))
                item(key = "months") {
                    Box(Modifier.padding(top = 14.dp)) { Panel { BarChart(stringResource(words.barsTitle(s.bars)), remember(s, words) { words.overTime(s.bars) }, words::time) } }
                }
                item(key = "hours") { Panel { BarChart(stringResource(R.string.stats_by_hour), remember(s, words) { words.byHour(s.byHour) }, words::time) } }
                insightItems(s, words, ui)
            }
        }
        GlassHeader(title, scrolled, collapsed, onBack = { ui.nav.pop() }, onMore = null)
    }
}

/** The year's own artist or song: a large picture beside its name. */
@Composable
private fun Best(thumbs: List<Thumb>, shape: Shape, label: String, name: String, line: String, onClick: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier.semantics(mergeDescendants = true) {}).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cover(thumbs, 84.dp, Modifier.size(84.dp), shape)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(label, color = Ytm.dim, fontSize = 12.5.sp, lineHeight = 1.35.em)
            Text(name, color = Ytm.text, style = tight(19.sp, FontWeight.ExtraBold), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(line, color = Ytm.dim, fontSize = 12.5.sp, lineHeight = 1.35.em)
        }
    }
}
