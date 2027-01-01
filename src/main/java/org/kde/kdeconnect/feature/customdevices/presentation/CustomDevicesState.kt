/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation

data class CustomDevicesState(
    val isLoading: Boolean = true,
    val devices: List<CustomDeviceUiModel> = emptyList(),
    val addForm: HostFormState = HostFormState(),
    /** Null while no device is being edited. */
    val editForm: HostFormState? = null,
)
