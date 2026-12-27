package app.soniv.jam

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JamCodesTest {
    @Test
    fun codes() {
        repeat(50) {
            val c = JamCodes.new()
            assertEquals(6, c.length)
            assertTrue(c.all { it in JamCodes.ALPHABET })
            assertEquals(c, JamCodes.normalize(c))
            assertEquals(c, JamCodes.normalize("JM$c"))
        }
        assertEquals("ABC234", JamCodes.normalize(" abc-234 "))
        // The JM form, with or without its hyphen, any case.
        assertEquals("ABC234", JamCodes.normalize(" jmab-c234 "))
        assertEquals("ABC234", JamCodes.normalize("JMABC234"))
        // A plain code may start with JM itself.
        assertEquals("JMAB23", JamCodes.normalize("JMAB23"))
        assertEquals("JMAB23", JamCodes.normalize("JMJMAB23"))
        assertNull(JamCodes.normalize("XXAB-C234"))
        assertNull(JamCodes.normalize("JMAB-C23O"))
        assertNull(JamCodes.normalize("JMABC2345"))
        assertNull(JamCodes.normalize("ABC23O"))
        assertNull(JamCodes.normalize("ABC2345"))
        assertNull(JamCodes.normalize(""))
    }

    @Test
    fun shareLinkReadsBack() {
        assertEquals("https://soniv.my.id/jam/?c=ABC234", JamCodes.shareLink("ABC234"))
        assertEquals("ABC234", JamCodes.fromLink(JamCodes.shareLink("ABC234")))
    }

    @Test
    fun links() {
        for (link in listOf(
            "soniv://jam/ABC234",
            "soniv://jam/ABC234/",
            "SONIV://JAM/abc234",
            "soniv://jam/?c=ABC234",
            "https://soniv.my.id/jam/?c=abc234",
            "https://soniv.my.id/jam?c=ABC234",
            "https://Soniv.My.Id/jam/index.html?x=1&c=ABC234",
            "\"soniv://jam/ABC234\"",
            "  soniv://jam/abc-234#x ",
            "soniv://jam/JMAB-C234",
            "http://soniv.my.id/jam/?x=1&c=ABC234",
        )) {
            assertEquals("ABC234", JamCodes.fromLink(link), link)
        }
        for (link in listOf(
            "soniv://play/ABC234",
            "soniv://show",
            "soniv://jam/ABC23O",
            "https://soniv.my.id/jam/",
            "https://soniv.my.id/?c=ABC234",
            "https://soniv.my.id.evil.example/jam/?c=ABC234",
            "https://evil.example/soniv.my.id/jam/?c=ABC234",
            "soniv://jam/",
            "soniv://jam/ABC234/x",
            "other://jam/ABC234",
            "https://other.example/jam/?c=ABC234",
            "https://soniv.my.id/other/?c=ABC234",
            "ABC234",
            "",
        )) {
            assertNull(JamCodes.fromLink(link), link)
        }
    }
}
