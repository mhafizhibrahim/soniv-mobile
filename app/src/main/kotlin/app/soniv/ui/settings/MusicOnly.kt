package app.soniv.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import app.soniv.R
import app.soniv.ui.AppModel

/** Settings › Playback: skipping what isn't music in a music video. */
@Composable
internal fun MusicOnlyGroup(model: AppModel) {
    val prefs = model.services.playingPrefs
    val skip by prefs.skipParts.collectAsState()
    Group(stringResource(R.string.grp_music_videos)) {
        Toggle(stringResource(R.string.skip_parts), stringResource(R.string.skip_parts_detail), skip) { prefs.setSkipParts(it) }
    }
}
