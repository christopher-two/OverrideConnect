/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.input

import androidx.compose.runtime.staticCompositionLocalOf

/** Null where there is no window that shares them, such as in previews. */
val LocalVolumeKeys = staticCompositionLocalOf<VolumeKeys?> { null }
