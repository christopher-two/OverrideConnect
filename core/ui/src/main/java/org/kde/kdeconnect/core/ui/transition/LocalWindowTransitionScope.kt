/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.transition

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.runtime.compositionLocalOf

/**
 * Animates with what fills the window. A screen of the main shell needs it to share elements with
 * one that covers the shell, since its own scope only follows the changes inside of the shell.
 */
val LocalWindowTransitionScope = compositionLocalOf<AnimatedVisibilityScope?> { null }
