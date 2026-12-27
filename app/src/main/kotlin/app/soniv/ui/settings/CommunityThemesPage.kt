package app.soniv.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.soniv.R
import app.soniv.ui.EmptyPage
import app.soniv.ui.SettingsPage

/** Settings › Theme › Community themes. */
internal val communityThemesSection = SettingsSection(
    page = SettingsPage.CommunityThemes,
    group = null,
    icon = PaletteIcon,
    title = R.string.community_themes,
) { CommunityThemesPage() }

/** Nothing yet but the word that there will be. */
@Composable
private fun CommunityThemesPage() {
    EmptyPage(PaletteIcon, stringResource(R.string.coming_soon), stringResource(R.string.community_themes_line))
}
