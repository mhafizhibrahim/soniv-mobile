package app.soniv.ui

import android.content.SharedPreferences
import androidx.core.content.edit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The one-time move to Liquid Glass and dark pages for everyone, keeping their other choices. */
class LookPrefsTest {
    private fun prefs() = MemoryPrefs()

    @Test
    fun everyoneMovesToGlassAndDarkOnce() {
        val p = prefs()
        p.edit {
            putString("mode", "Light")
            putString("style", "soniv")
            putString("rounding", "Small")
        }
        val first = readLook(p)
        assertEquals(LookMode.Dark, first.mode)
        assertEquals(LookStyle.Glass, first.style)
        assertEquals(Rounding.Small, first.rounding)
        assertEquals("Dark", p.getString("mode", null))
        assertEquals("glass", p.getString("style", null))
        assertTrue(p.getBoolean("defaults_migrated", false))
    }

    @Test
    fun afterwardsThePickedModeAndLookAreRespected() {
        val p = prefs()
        readLook(p)
        p.edit {
            putString("mode", "Light")
            putString("style", "material")
        }
        val look = readLook(p)
        assertEquals(LookMode.Light, look.mode)
        assertEquals(LookStyle.Material, look.style)
    }

    @Test
    fun aFreshInstallGetsGlassAndDark() {
        assertEquals(Look(), readLook(prefs()))
    }
}

private class MemoryPrefs : SharedPreferences {
    private val values = HashMap<String, Any?>()

    override fun getAll(): MutableMap<String, *> = HashMap(values)

    @Suppress("UNCHECKED_CAST")
    override fun getString(key: String?, defValue: String?): String? = values[key] as? String ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValue: Set<String>?): Set<String>? = values[key] as? Set<String> ?: defValue

    override fun getInt(key: String?, defValue: Int): Int = values[key] as? Int ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = values[key] as? Long ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = values[key] as? Float ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = values[key] as? Boolean ?: defValue
    override fun contains(key: String?): Boolean = values.containsKey(key)
    override fun edit(): SharedPreferences.Editor = Editor()
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {}

    private inner class Editor : SharedPreferences.Editor {
        private val changes = HashMap<String, Any?>()
        private val removed = HashSet<String>()

        override fun putString(key: String?, value: String?): SharedPreferences.Editor = put(key, value)
        override fun putStringSet(key: String?, values: Set<String>?): SharedPreferences.Editor = put(key, values)
        override fun putInt(key: String?, value: Int): SharedPreferences.Editor = put(key, value)
        override fun putLong(key: String?, value: Long): SharedPreferences.Editor = put(key, value)
        override fun putFloat(key: String?, value: Float): SharedPreferences.Editor = put(key, value)
        override fun putBoolean(key: String?, value: Boolean): SharedPreferences.Editor = put(key, value)

        private fun put(key: String?, value: Any?): SharedPreferences.Editor {
            if (key == null) return this
            removed -= key
            if (value == null) removed += key else changes[key] = value
            return this
        }

        override fun remove(key: String?): SharedPreferences.Editor {
            if (key != null) {
                changes.remove(key)
                removed += key
            }
            return this
        }

        override fun clear(): SharedPreferences.Editor {
            changes.clear()
            removed.clear()
            removed.addAll(values.keys)
            return this
        }

        override fun commit(): Boolean {
            apply()
            return true
        }

        override fun apply() {
            for (key in removed) values.remove(key)
            values.putAll(changes)
            changes.clear()
            removed.clear()
        }
    }
}
