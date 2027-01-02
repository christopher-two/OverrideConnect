/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.input

/** @param isRepeat whether the key was already down */
data class VolumeKeyPress(val isUp: Boolean, val isRepeat: Boolean)
