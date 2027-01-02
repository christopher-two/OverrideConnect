/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationApp
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationPrivacy
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.GetNotificationAppsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.GetNotificationPrivacyUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SetAllNotificationAppsEnabledUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SetNotificationAppEnabledUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SetNotificationPrivacyUseCase

class NotificationAppsViewModel(
    private val getNotificationApps: GetNotificationAppsUseCase,
    private val setNotificationAppEnabled: SetNotificationAppEnabledUseCase,
    private val setAllNotificationAppsEnabled: SetAllNotificationAppsEnabledUseCase,
    private val getNotificationPrivacy: GetNotificationPrivacyUseCase,
    private val setNotificationPrivacy: SetNotificationPrivacyUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationAppsState())
    val state: StateFlow<NotificationAppsState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val found = getNotificationApps()
            _state.update { it.copy(apps = found.apps, areEnabledByDefault = found.areEnabledByDefault) }
        }
    }

    fun onAction(action: NotificationAppsAction) {
        when (action) {
            is NotificationAppsAction.Search -> _state.update { it.copy(query = action.query) }
            is NotificationAppsAction.SetAllEnabled -> setAllEnabled(action.areEnabled)
            is NotificationAppsAction.SetEnabled -> setEnabled(action.app, action.isEnabled)
            is NotificationAppsAction.OpenOptions -> _state.update { it.copy(openApp = action.app) }
            NotificationAppsAction.OpenPrivacy -> openPrivacy()
            is NotificationAppsAction.ChangePrivacy -> changePrivacy(action.privacy)
            NotificationAppsAction.CloseOptions -> _state.update { it.copy(openApp = null, openPrivacy = null) }
        }
    }

    private fun setAllEnabled(areEnabled: Boolean) {
        _state.update { state ->
            state.copy(
                areEnabledByDefault = areEnabled,
                apps = state.apps?.map { it.copy(isEnabled = areEnabled) },
            )
        }
        viewModelScope.launch { setAllNotificationAppsEnabled(areEnabled) }
    }

    private fun setEnabled(app: NotificationApp, isEnabled: Boolean) {
        _state.update { state ->
            state.copy(
                apps = state.apps?.map {
                    if (it.packageName == app.packageName) it.copy(isEnabled = isEnabled) else it
                },
            )
        }
        viewModelScope.launch { setNotificationAppEnabled(app.packageName, isEnabled) }
    }

    private fun openPrivacy() {
        val app = _state.value.openApp ?: return
        viewModelScope.launch {
            val privacy = getNotificationPrivacy(app.packageName)
            _state.update { if (it.openApp == app) it.copy(openPrivacy = privacy) else it }
        }
    }

    private fun changePrivacy(privacy: NotificationPrivacy) {
        val app = _state.value.openApp ?: return
        _state.update { it.copy(openPrivacy = privacy) }
        viewModelScope.launch { setNotificationPrivacy(app.packageName, privacy) }
    }
}
