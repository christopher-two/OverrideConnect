/*
 * SPDX-FileCopyrightText: 2026 Tanish Ranjan <tanishranjan4@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation

sealed interface PingState {
    data object InProgress : PingState
    data class Success(val latencyMillis: Long) : PingState
    data object Failed : PingState
}
