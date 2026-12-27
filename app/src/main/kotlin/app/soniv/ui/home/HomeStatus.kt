package app.soniv.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import app.soniv.R
import app.soniv.ui.EmptyPage
import app.soniv.ui.Failed
import app.soniv.ui.Icons
import app.soniv.ui.Load
import app.soniv.ui.skeletonItem

/** In the feed's place while it loads, when it could not, and when there is nothing in it. */
internal val statusSection = HomeSection { feed ->
    val model = feed.model
    val online by feed.online
    if (feed.layout?.empty == true) {
        item { EmptyPage(Icons.Home, stringResource(R.string.page_empty), stringResource(R.string.home_empty), action = stringResource(R.string.retry)) { model.loadHome() } }
    }
    when (val h = feed.home) {
        is Load.Loading -> skeletonItem { HomeSkeleton(chips = feed.chips.isEmpty()) }
        // Offline, the notice above says why: one message, and Try again under it.
        is Load.Failed -> item { Failed(if (online) h.message else null, onRetry = { model.loadHome() }) }
        is Load.Ready -> Unit
    }
}
