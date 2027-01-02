/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.model

/** How much further the pointer goes when the finger is fast. */
enum class PointerAcceleration(val exponent: Float) {
    None(0f),
    Weaker(0.25f),
    Weak(0.5f),
    Medium(1f),
    Strong(1.5f),
    Stronger(2f),
}
