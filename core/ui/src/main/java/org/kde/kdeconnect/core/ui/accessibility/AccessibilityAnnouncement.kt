/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.accessibility

import android.content.Context
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import androidx.core.content.getSystemService

/** Has the screen reader say [text], if there is one on. */
fun Context.announceForAccessibility(text: String) {
    val accessibilityManager = getSystemService<AccessibilityManager>()?.takeIf { it.isEnabled } ?: return
    @Suppress("DEPRECATION")
    val event = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        AccessibilityEvent(AccessibilityEvent.TYPE_ANNOUNCEMENT)
    } else {
        AccessibilityEvent.obtain(AccessibilityEvent.TYPE_ANNOUNCEMENT)
    }
    event.text.add(text)
    accessibilityManager.sendAccessibilityEvent(event)
}
