/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.catalog

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.io.IOException
import java.util.Locale
import kotlinx.coroutines.delay
import org.kde.kdeconnect_tp.BuildConfig

/** How the player stands with the film or series that is on. */
sealed interface CatalogState {
    /** Nothing about films or series belongs on screen. */
    data object Hidden : CatalogState

    /** Something could be looked up, and the user has yet to say whether it may. */
    data object Ask : CatalogState

    /** Nothing is looked up by itself, the user can say what it is. [site] is what the title says, if only that. */
    data class Identify(val site: String? = null) : CatalogState

    data class Found(val info: MediaInfo) : CatalogState
}

/** Looking things up needs a key, which each builder puts in their own settings. */
val catalogAvailable: Boolean get() = BuildConfig.TMDB_API_KEY.isNotEmpty()

/** Shared, so that what has been looked up survives leaving the screen. */
internal val tmdb by lazy {
    TmdbClient(BuildConfig.TMDB_API_KEY, BuildConfig.TMDB_API_URL, Locale.getDefault().toLanguageTag())
}

/** Choices are remembered for a title on one player of one computer. */
internal fun pickKey(player: String, title: String): String = "$player/${comparable(title).ifEmpty { title }}"

@Composable
internal fun rememberCatalogState(player: String, title: String, url: String, active: Boolean): CatalogState {
    if (!catalogAvailable) return CatalogState.Hidden
    val context = LocalContext.current
    val version = CatalogStore.version
    val guess = remember(title, url) { guessMedia(title, url) }
    val key = pickKey(player, title)
    val allowed = remember(version) { CatalogStore.allowed(context) }
    val pick = remember(key, version) { CatalogStore.pick(context, key) }
    // What was found stays with its title, so that nothing of another one shows while looking
    var found by remember { mutableStateOf<Pair<String, MediaInfo>?>(null) }
    var missedKey by remember { mutableStateOf<String?>(null) }

    // Any new choice looks again, so that one which failed is retried by choosing it once more
    LaunchedEffect(key, guess, pick, allowed, active, version) {
        if (!active || allowed != true || title.isEmpty()) return@LaunchedEffect
        if (pick == null && guess == MediaGuess.Skip) return@LaunchedEffect
        // Players report new media in several messages: let them settle
        delay(600)
        val info = try {
            tmdb.lookUp(guess, pick)
        } catch (e: IOException) {
            Log.w("Catalog", "Could not reach the film service", e)
            null
        } catch (e: IllegalArgumentException) {
            // Also covers answers that are not the JSON we expect
            Log.w("Catalog", "Unexpected answer from the film service", e)
            null
        }
        if (info != null) {
            found = key to info
            missedKey = null
        } else {
            found = null
            missedKey = key
        }
    }

    if (!active || title.isEmpty()) return CatalogState.Hidden
    val site = (guess as? MediaGuess.Unnamed)?.site
    val known = found?.takeIf { it.first == key }?.second
    return when {
        allowed == false -> CatalogState.Hidden
        pick == null && guess == MediaGuess.Skip -> CatalogState.Hidden
        // Home videos and such are not worth asking about
        allowed == null -> if (guess == MediaGuess.Unsure) CatalogState.Identify() else CatalogState.Ask
        known != null -> CatalogState.Found(known)
        guess == MediaGuess.Unsure || guess is MediaGuess.Unnamed || missedKey == key -> CatalogState.Identify(site)
        // Still looking
        else -> CatalogState.Hidden
    }
}
