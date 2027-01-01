/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation

import org.kde.kdeconnect.feature.settings.domain.model.Appearance

sealed interface SettingsAction {
    data object StartRenaming : SettingsAction
    data class NameChange(val name: String) : SettingsAction
    data object ConfirmRenaming : SettingsAction
    data object CancelRenaming : SettingsAction
    data class ChangeAppearance(val appearance: Appearance) : SettingsAction
    data class SetNotificationVisible(val isVisible: Boolean) : SettingsAction
    data class SetBluetoothEnabled(val isEnabled: Boolean) : SettingsAction
    data object AcceptBluetoothExplanation : SettingsAction
    data object DismissBluetoothExplanation : SettingsAction

    /** @param destination the address of the file the user created */
    data class ExportLogs(val destination: String) : SettingsAction
}
