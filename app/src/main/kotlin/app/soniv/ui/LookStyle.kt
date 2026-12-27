package app.soniv.ui

import androidx.annotation.StringRes
import app.soniv.R

/**
 * The three looks the app has, picked in Settings › Theme. What is drawn asks for the one in use
 * with `LocalSpec.current.style`; [id] is what is saved.
 */
enum class LookStyle(val id: String, @param:StringRes val title: Int, @param:StringRes val detail: Int) {
    /** The app's own: pure black, with the playing cover's colors. */
    Soniv("soniv", R.string.look_soniv, R.string.look_soniv_detail),

    /** Material 3 in the wallpaper's colors. */
    Material("material", R.string.look_material, R.string.look_material_detail),

    /** The app's own layout, with bars, sheets and buttons of clear glass over the cover's colors. */
    Glass("glass", R.string.look_glass, R.string.look_glass_detail);

    companion object {
        /** The one saved as [id]; [Soniv] for any other. */
        fun of(id: String?): LookStyle = entries.firstOrNull { it.id == id } ?: Soniv
    }
}
