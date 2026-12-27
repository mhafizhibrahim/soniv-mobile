package app.soniv

import android.os.Build
import app.soniv.innertube.LyricsAccess

/** What this build sends the lyrics proxy with a request; null for one built without a key (see app/build.gradle.kts). */
internal fun lyricsAccess(): LyricsAccess? = LyricsAccess.of(
    BuildConfig.LYRICS_KEY_MASKED.hexToByteArray(),
    BuildConfig.LYRICS_KEY_PAD.hexToByteArray(),
    version = BuildConfig.VERSION_NAME,
    abi = Build.SUPPORTED_ABIS.firstOrNull(),
    released = BuildConfig.RELEASE_WORKFLOW,
)
