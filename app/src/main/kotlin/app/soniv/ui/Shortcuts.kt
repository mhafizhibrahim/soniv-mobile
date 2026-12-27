package app.soniv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import app.soniv.R
import app.soniv.player.PlaySource
import app.soniv.player.SourceKind
import app.soniv.ui.home.HomeLayout
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** The shortcuts a long press on the app's icon offers. [action] is what `res/xml/shortcuts.xml` starts the app with. */
enum class Shortcut(val action: String) {
    Search("app.soniv.SEARCH"),
    Liked("app.soniv.LIKED"),
    Shuffle("app.soniv.SHUFFLE"),
    Downloads("app.soniv.DOWNLOADS");

    companion object {
        fun of(action: String?): Shortcut? = entries.firstOrNull { it.action == action }
    }
}

/** Does what a shortcut asked for, once the app is on screen. */
@Composable
internal fun OpenShortcuts(model: AppModel, ui: Ui) {
    LaunchedEffect(Unit) {
        model.shortcut.collect { s ->
            if (s == null) return@collect
            model.shortcut.value = null
            when (s) {
                Shortcut.Search -> {
                    ui.showTab(Tab.Search)
                    model.focusSearch.value = true
                }
                Shortcut.Liked -> if (ui.nav.top.route == Route.Liked) ui.uncover() else ui.go(Route.Liked)
                Shortcut.Shuffle -> ui.scope.launch { ui.shuffleAll(model) }
                Shortcut.Downloads -> {
                    model.libraryChip.value = LibChip.Downloaded
                    ui.showTab(Tab.Library)
                }
            }
        }
    }
}

/** Puts away what lies over the page: a sheet, Now Playing. */
private fun Ui.uncover() {
    closeAll()
    if (nowPlayingOpen) closeNowPlaying()
}

/** Goes to [tab]'s own first page. */
internal fun Ui.showTab(tab: Tab) {
    uncover()
    nav.select(tab)
    // Picked again, a tab goes back to its first page.
    if (nav.canPop) nav.select(tab)
}

/** Home's "Shuffle all". With no Home to take songs from (offline), the last queue goes on. */
private suspend fun Ui.shuffleAll(model: AppModel) {
    withTimeoutOrNull(CONNECT_MS) { player.state.first { it.connected } } ?: return
    if (player.refuseList()) return
    val home = if (model.services.online.value) withTimeoutOrNull(HOME_MS) { model.home.first { it !is Load.Loading } } else null
    // Made after the wait: right after the app starts its settings are still being read.
    val lists = model.services.lists
    val filter = ContentFilter(model.services.playbackPrefs.hideExplicit.value, model.services.hidden.state.value, lists.hideVideos.on.value, lists.hideShorts.on.value)
    val songs = (home as? Load.Ready)?.let { HomeLayout(filter.home(it.value)).dial }.orEmpty()
    if (songs.isNotEmpty()) return player.playAll(songs.shuffled(), PlaySource(SourceKind.Songs, string(R.string.speed_dial)))
    val queued = withTimeoutOrNull(QUEUE_MS) { player.state.first { it.queueSize > 0 } }
    if (queued == null) toast(string(R.string.error_offline)) else if (!queued.playWhenReady) player.togglePlayPause()
}

private const val CONNECT_MS = 10_000L
private const val HOME_MS = 8_000L

/** How long the last queue may take to be read back. */
private const val QUEUE_MS = 3_000L
