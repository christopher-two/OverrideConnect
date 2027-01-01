/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.runtime.Composable

/** A button beside the one that plays. */
internal data class TransportSide(
    val label: String,
    val isEnabled: Boolean,
    val onClick: () -> Unit,
    val icon: @Composable () -> Unit,
)
