package app.soniv.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

class ShortcutTest {
    @Test
    fun everyShortcutOnTheIconIsOneTheAppKnows() {
        val xml = File("src/main/res/xml/shortcuts.xml").readText()
        val actions = Regex("android:action=\"([^\"]+)\"").findAll(xml).map { it.groupValues[1] }.toList()
        assertEquals(Shortcut.entries, actions.map(Shortcut::of))
        // The same package and screen as the app's own, or the launcher starts nothing.
        assertEquals(Shortcut.entries.size, Regex("targetPackage=\"app.soniv\"").findAll(xml).count())
        assertEquals(Shortcut.entries.size, Regex("targetClass=\"app.soniv.MainActivity\"").findAll(xml).count())
    }

    @Test
    fun anyOtherStartIsNoShortcut() {
        assertNull(Shortcut.of(null))
        assertNull(Shortcut.of("android.intent.action.MAIN"))
    }
}
