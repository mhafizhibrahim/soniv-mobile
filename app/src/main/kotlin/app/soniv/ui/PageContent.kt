package app.soniv.ui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import app.soniv.player.PlayerController
import app.soniv.player.PlayerState
import app.soniv.ui.home.ForgottenPage
import app.soniv.ui.settings.LicenseTextPage
import app.soniv.ui.settings.SettingsScreen
import app.soniv.ui.home.HomeScreen
import app.soniv.ui.stats.RecapPage
import app.soniv.ui.stats.StatsPage
import app.soniv.ui.transfer.ImportPage

/** The page an entry shows: a tab's first page, or one opened from it. */
@Composable
internal fun PageContent(e: Entry, model: AppModel, player: PlayerController, state: PlayerState, homeList: LazyListState, searchList: LazyListState, libraryList: LazyListState) {
    when (val r = e.route) {
        is Route.Root -> when (r.tab) {
            Tab.Home -> HomeScreen(model, player, state, homeList)
            Tab.Search -> SearchScreen(model, player, state, searchList)
            Tab.Library -> LibraryScreen(model, state, libraryList)
        }
        is Route.Album -> AlbumPage(e, r, model)
        is Route.Playlist -> PlaylistPage(e, r, model)
        is Route.Artist -> ArtistScreen(e, r, model)
        is Route.Mood -> MoodPage(r, model)
        is Route.Browse -> BrowseShelvesPage(r, model)
        is Route.Releases -> ReleasesPage(r, model)
        is Route.Cards -> CardsPage(r)
        Route.Charts -> ChartsPage(model)
        Route.Liked -> LikedPage(e, model)
        Route.History -> HistoryPage(model)
        Route.Stats -> StatsPage(model)
        Route.Forgotten -> ForgottenPage(e, model)
        Route.FollowedReleases -> FollowedReleasesPage(model)
        is Route.Recap -> RecapPage(r.year, model)
        Route.Import -> ImportPage(model)
        is Route.LocalPlaylist -> LocalPlaylistPage(e, r, model)
        is Route.Settings -> SettingsScreen(r.page, model)
        is Route.LicenseText -> LicenseTextPage(r)
    }
}
