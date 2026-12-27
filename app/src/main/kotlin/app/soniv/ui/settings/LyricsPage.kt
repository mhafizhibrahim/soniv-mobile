package app.soniv.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.soniv.R
import app.soniv.innertube.TranslateParse
import app.soniv.ui.AppModel
import app.soniv.ui.CheckRow
import app.soniv.ui.Choice
import app.soniv.ui.ChoiceMenu
import app.soniv.ui.Icons
import app.soniv.ui.LocalSpec
import app.soniv.ui.LocalUi
import app.soniv.ui.LookStyle
import app.soniv.ui.LyricsAlign
import app.soniv.ui.LyricsMotion
import app.soniv.ui.LyricsOptions
import app.soniv.ui.LyricsTiming
import app.soniv.ui.Route
import app.soniv.ui.SettingsPage
import app.soniv.ui.SheetTitle
import app.soniv.ui.SmallButton
import app.soniv.ui.Ui
import app.soniv.ui.Ytm
import app.soniv.ui.lyricsAligns
import app.soniv.ui.lyricsMotions
import app.soniv.ui.lyricsSpacings
import app.soniv.ui.lyricsWeights
import app.soniv.ui.material.MaterialCheckRow
import app.soniv.ui.sheetBottom
import app.soniv.ui.tight

/** Settings › Lyrics. */
internal val lyricsSection = SettingsSection(
    page = SettingsPage.Lyrics,
    group = R.string.grp_sound,
    icon = Icons.Mic,
    title = R.string.set_lyrics,
    detail = { stringResource(R.string.set_lyrics_detail) },
    words = "karaoke romanization translation translate language fallback timing offset word sync sources order better lyrics unison lrclib netease look size weight bold align center right spacing movement animation dim hide controls",
) { LyricsPage(it) }

/** The languages to leave alone: a check beside each that is. */
@Composable
private fun LeaveLanguagesSheet(ui: Ui) {
    val o by ui.lyrics.options.collectAsState()
    val codes = remember { (LyricsOptions.TRANSLATE_LANGUAGES.map { TranslateParse.base(it) } + o.leaveLangs).distinct().sortedBy { languageName(it) } }
    Column(Modifier.padding(bottom = sheetBottom())) {
        SheetTitle(stringResource(R.string.lyrics_leave_langs))
        Note(stringResource(R.string.lyrics_leave_note))
        LazyColumn {
            items(codes.size) { i ->
                val c = codes[i]
                val flip: () -> Unit = { ui.lyrics.setOptions { it.copy(leaveLangs = if (c in it.leaveLangs) it.leaveLangs - c else it.leaveLangs + c) } }
                if (LocalSpec.current.style == LookStyle.Material) MaterialCheckRow(languageName(c), c in o.leaveLangs, flip) else CheckRow(languageName(c), null, c in o.leaveLangs, flip)
            }
        }
    }
}

@Composable
private fun LyricsPage(model: AppModel) {
    val ui = LocalUi.current
    val o by model.lyrics.options.collectAsState()
    val set = model.lyrics::setOptions
    Column {
        Group(stringResource(R.string.grp_lyrics_look)) {
            Opt(stringResource(R.string.lyrics_text_size), stringResource(R.string.lyrics_text_size_detail)) {
                Segmented(listOf("S", "M", "L", "XL", "XXL").let { it.take(LyricsOptions.SIZES.size) }, o.size) { v -> set { it.copy(size = v) } }
            }
            Divider()
            Opt(stringResource(R.string.lyrics_weight), null) { Segmented(lyricsWeights(), o.weight) { v -> set { it.copy(weight = v) } } }
            Divider()
            Opt(stringResource(R.string.alignment_label), null) { Segmented(lyricsAligns(), o.align.ordinal) { v -> set { it.copy(align = LyricsAlign.entries[v]) } } }
            Divider()
            Opt(stringResource(R.string.lyrics_spacing), null) { Segmented(lyricsSpacings(), o.spacing) { v -> set { it.copy(spacing = v) } } }
            Divider()
            Opt(stringResource(R.string.lyrics_motion), stringResource(R.string.lyrics_motion_detail)) {
                Segmented(lyricsMotions(), o.motion.ordinal) { v -> set { it.copy(motion = LyricsMotion.entries[v]) } }
            }
            Divider()
            Toggle(stringResource(R.string.lyrics_dim_far), stringResource(R.string.lyrics_dim_far_detail), o.dimFar) { v -> set { it.copy(dimFar = v) } }
            Divider()
            Toggle(stringResource(R.string.lyrics_hide_controls), stringResource(R.string.lyrics_hide_controls_detail), o.hideControls) { v -> set { it.copy(hideControls = v) } }
        }
        Group(stringResource(R.string.grp_lyrics_defaults)) {
            Toggle(stringResource(R.string.word_sync), stringResource(R.string.word_sync_detail), o.wordSync) { v -> set { it.copy(wordSync = v) } }
            Divider()
            Opt(stringResource(R.string.global_timing_offset), stringResource(R.string.global_timing_offset_detail)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SmallButton(stringResource(R.string.earlier), "−", enabled = o.globalOffsetMs > -LyricsTiming.MAX_OFFSET_MS) { set { it.copy(globalOffsetMs = LyricsTiming.nudge(it.globalOffsetMs, -1)) } }
                    Text(
                        LyricsTiming.offsetLabel(o.globalOffsetMs), color = Ytm.text, textAlign = TextAlign.Center,
                        style = tight(15.sp, FontWeight.Bold).copy(fontFeatureSettings = "tnum"), modifier = Modifier.widthIn(min = 64.dp).padding(horizontal = 6.dp),
                    )
                    SmallButton(stringResource(R.string.later), "+", enabled = o.globalOffsetMs < LyricsTiming.MAX_OFFSET_MS) { set { it.copy(globalOffsetMs = LyricsTiming.nudge(it.globalOffsetMs, 1)) } }
                }
            }
            Divider()
            Toggle(stringResource(R.string.keep_screen_on), stringResource(R.string.keep_screen_on_detail), o.keepScreenOn) { v -> set { it.copy(keepScreenOn = v) } }
            Divider()
            Toggle(stringResource(R.string.lyrics_np_line), stringResource(R.string.lyrics_np_line_detail), o.nowPlayingLine) { v -> set { it.copy(nowPlayingLine = v) } }
        }
        Note(stringResource(R.string.lyrics_defaults_note))
        Group(stringResource(R.string.grp_lyrics_translation)) {
            val codes = LyricsOptions.TRANSLATE_LANGUAGES
            Toggle(stringResource(R.string.translation), stringResource(R.string.translation_detail), o.translation) { v -> set { it.copy(translation = v) } }
            Divider()
            NavRow(Icons.Languages, stringResource(R.string.translate_into), languageName(o.target)) {
                ui.openChoice(
                    ChoiceMenu(ui.string(R.string.translate_into), codes.map { c -> Choice(languageName(c), null, c == o.target) }) { i -> set { it.copy(translationLang = codes[i]) } },
                )
            }
            Divider()
            val none = stringResource(R.string.lyrics_fallback_none)
            NavRow(Icons.Languages, stringResource(R.string.lyrics_fallback_lang), stringResource(R.string.lyrics_fallback_detail, o.fallbackLang?.let { languageName(it) } ?: none)) {
                val picks = listOf<String?>(null) + codes
                ui.openChoice(
                    ChoiceMenu(ui.string(R.string.lyrics_fallback_lang), picks.map { c -> Choice(c?.let { languageName(it) } ?: none, null, c == o.fallbackLang) }) { i -> set { it.copy(fallbackLang = picks[i]) } },
                )
            }
            Divider()
            NavRow(
                Icons.Languages, stringResource(R.string.lyrics_leave_langs),
                o.leaveLangs.map { languageName(it) }.sorted().joinToString(", ").ifEmpty { stringResource(R.string.lyrics_leave_none) },
            ) { ui.openSheet { LeaveLanguagesSheet(ui) } }
            Divider()
            Toggle(stringResource(R.string.romanization), stringResource(R.string.romanization_detail), o.romanization) { v -> set { it.copy(romanization = v) } }
            Divider()
            Toggle(stringResource(R.string.lyrics_romanized_only), stringResource(R.string.lyrics_romanized_only_detail), o.romanizedOnly, enabled = o.romanization) { v -> set { it.copy(romanizedOnly = v) } }
        }
        Group(stringResource(R.string.grp_lyrics_from)) {
            NavRow(Icons.ListMusic, stringResource(R.string.lyrics_sources), stringResource(R.string.lyrics_sources_detail)) { ui.go(Route.Settings(SettingsPage.LyricsSources)) }
        }
    }
}
