package app.soniv.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.soniv.R
import app.soniv.ui.AppModel
import app.soniv.ui.Icons
import app.soniv.ui.LocalUi
import app.soniv.ui.SettingsPage
import app.soniv.ui.home.ArrangeList

/** Settings › Home sections: the list Arrange Home has, and the way back to the usual order. */
internal val homeSectionsSection = SettingsSection(
    page = SettingsPage.HomeSections,
    group = R.string.grp_content,
    icon = Icons.Home,
    title = R.string.home_sections,
    detail = { stringResource(R.string.home_sections_detail) },
    words = "home sections order move speed dial content",
) { HomeSectionsPage(it) }

@Composable
private fun HomeSectionsPage(model: AppModel) {
    val ui = LocalUi.current
    val prefs = model.library.home
    val setup by prefs.setup.collectAsState()
    Column {
        ArrangeList(model)
        Spacer(Modifier.height(18.dp))
        Note(stringResource(R.string.sections_note))
        if (setup.hidden.isNotEmpty() || setup.order.isNotEmpty()) {
            Group(stringResource(R.string.nav_home)) {
                NavRow(Icons.Refresh, stringResource(R.string.sections_reset), stringResource(R.string.sections_reset_detail), chevron = false) {
                    val before = setup
                    prefs.reset()
                    ui.toast(ui.string(R.string.toast_sections_reset), { prefs.replace(before) })
                }
            }
        }
    }
}
