package app.soniv.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import app.soniv.R
import androidx.compose.ui.unit.em
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.soniv.ui.AppModel
import app.soniv.ui.AvatarButton
import app.soniv.ui.LocalUi
import app.soniv.ui.OfflineNotice
import app.soniv.ui.Route
import app.soniv.ui.Tab
import app.soniv.ui.Ytm
import app.soniv.ui.lookSpacing
import app.soniv.ui.lookWeight

/** The app's name and the account's picture. */
internal val headerSection = HomeSection { feed ->
    val model = feed.model
    item { Header(model) }
}

/** Says that there is no network, while there is none. */
internal val offlineSection = HomeSection { feed ->
    val ui = feed.ui
    val online by feed.online
    item(key = "offline") {
        // Downloaded songs are in the Library, which opens on them while offline.
        if (!online) OfflineNotice { ui.nav.select(Tab.Library) }
    }
}

@Composable
private fun Header(model: AppModel) {
    val ui = LocalUi.current
    val refresh = stringResource(R.string.home_refresh)
    Row(
        Modifier.statusBarsPadding().fillMaxWidth().heightIn(min = 52.dp).padding(start = 16.dp, end = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Logo()
        Spacer(Modifier.width(10.dp))
        Text(
            stringResource(R.string.app_name), color = Ytm.text, fontSize = 21.sp, fontWeight = lookWeight(FontWeight.ExtraBold), letterSpacing = lookSpacing((-0.03).em),
            // What a pull does, for those who can't pull.
            modifier = Modifier.weight(1f).semantics { customActions = listOf(CustomAccessibilityAction(refresh) { model.refreshHome() }) },
        )
        AvatarButton(model) { ui.go(Route.Settings()) }
    }
}

/** The app's ghost. */
@Composable
private fun Logo() {
    Image(painterResource(R.drawable.ghost), contentDescription = null, modifier = Modifier.size(32.dp))
}
