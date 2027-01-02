/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import org.kde.kdeconnect.core.picture.Picture
import org.kde.kdeconnect.core.picture.RemotePictureLoader
import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture

/** Where the pictures of the catalog come from. There are none without it, as in a preview. */
internal val LocalCatalogPictureLoader = staticCompositionLocalOf<RemotePictureLoader?> { null }

/** Null while it's read, or if it can't be. */
@Composable
internal fun rememberCatalogPicture(picture: CatalogPicture?, width: Int): Picture? {
    val loader = LocalCatalogPictureLoader.current
    val url = picture?.url(width)
    val loaded by produceState<Picture?>(initialValue = null, url) {
        value = null
        if (url != null) value = loader?.load(url)
    }
    return loaded
}
