/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.kde.kdeconnect.core.picture.BitmapPicture
import org.kde.kdeconnect.core.picture.Picture

/** Null if there is no picture, or it isn't one that can be drawn. */
@Composable
fun rememberImage(picture: Picture?): ImageBitmap? = remember(picture) {
    (picture as? BitmapPicture)?.bitmap?.asImageBitmap()
}
