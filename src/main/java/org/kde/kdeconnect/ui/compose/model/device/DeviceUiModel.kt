/*
 * SPDX-FileCopyrightText: 2026 Saul Cintero Chocarro <scintero@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui.compose.model.device

import androidx.compose.ui.graphics.vector.ImageVector

data class DeviceUiModel(
    val id: String,
    val icon: ImageVector,
    val name: String,
    val summaryRes: Int,
    val isReachable: Boolean,
    val isPaired: Boolean
)