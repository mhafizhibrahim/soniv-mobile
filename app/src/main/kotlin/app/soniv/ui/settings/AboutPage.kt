package app.soniv.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.soniv.BuildConfig
import app.soniv.R
import app.soniv.ui.AppModel
import app.soniv.ui.Icons
import app.soniv.ui.LocalUi
import app.soniv.ui.Route
import app.soniv.ui.SettingsPage
import app.soniv.ui.Tab
import app.soniv.ui.openInBrowser

/** Settings › About. */
internal val aboutSection = SettingsSection(
    page = SettingsPage.About,
    group = R.string.grp_app,
    icon = Icons.Info,
    title = R.string.set_about,
    detail = { stringResource(R.string.set_about_detail, BuildConfig.VERSION_NAME) },
    words = "version license source github first steps",
) { AboutPage(it) }

@Composable
private fun AboutPage(model: AppModel) {
    val context = LocalContext.current
    val ui = LocalUi.current
    Column {
        Group(stringResource(R.string.app_name)) {
            NavRow(Icons.Info, stringResource(R.string.version), BuildConfig.VERSION_NAME, chevron = false) {}
            Divider()
            NavRow(Icons.Shield, stringResource(R.string.license), stringResource(R.string.license_name)) { ui.go(Route.Settings(SettingsPage.Licenses)) }
            Divider()
            NavRow(Icons.Code, stringResource(R.string.source_code), REPO.removePrefix("https://"), trailing = Icons.External) {
                openInBrowser(context, REPO)
            }
            Divider()
            NavRow(Icons.CirclePlay, stringResource(R.string.steps_again), stringResource(R.string.steps_again_detail), chevron = false) {
                model.firstSteps.start()
                ui.nav.select(Tab.Home)
            }
        }
        Note(stringResource(R.string.about_note))
    }
}

/** This app's own code. */
private const val REPO = "https://github.com/mhafizhibrahim/soniv-mobile"
