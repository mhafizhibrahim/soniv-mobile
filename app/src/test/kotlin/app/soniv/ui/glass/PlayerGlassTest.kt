package app.soniv.ui.glass

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import app.soniv.ui.BackdropKind
import app.soniv.ui.CoverColors
import app.soniv.ui.Look
import app.soniv.ui.Palette
import app.soniv.ui.Tokens
import app.soniv.ui.Tone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerGlassTest {
    private val covers: List<CoverColors?> = buildList {
        add(null)
        add(CoverColors(Color(0xFF4A4A4E), Color(0xFFECEAEE), neutral = true))
        for (h in 0 until 360 step 30) for (l in listOf(0.2f, 0.75f)) add(CoverColors(Palette.hslColor(h.toFloat(), 0.6f, l), Palette.hslColor(h + 20f, 0.9f, 0.6f), brightness = l))
    }

    private fun each(check: (name: String, t: Tokens) -> Unit) {
        for (tone in Tone.entries) for (kind in BackdropKind.entries) covers.forEachIndexed { i, cover ->
            check("$tone $kind cover $i", Palette.tokens(cover, glassSpec(Look(), tone).copy(player = kind)))
        }
    }

    @Test
    fun `the color of the player's glass is solid`() = each { name, t -> assertEquals(name, 1f, playerTint(t).alpha, 0.001f) }

    @Test
    fun `small words read on the player's glass whatever is under it`() = each { name, t ->
        val worst = GlassInk.worst(playerTint(t), GlassKind.Player.tint)
        val ratio = Palette.contrast(t.npText.compositeOver(worst), worst)
        assertTrue("$name: $ratio", ratio >= 4.5)
    }

    @Test
    fun `the play glyph reads on glass full of the accent`() = each { name, t ->
        val worst = GlassInk.worst(t.accent, FILLED)
        val ratio = Palette.contrast(t.onAccent, worst)
        assertTrue("$name: $ratio", ratio >= 3.0)
    }
}
