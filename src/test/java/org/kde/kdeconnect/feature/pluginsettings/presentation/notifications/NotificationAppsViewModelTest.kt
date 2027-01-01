/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.notifications

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.pluginsettings.FakeNotificationAppRepository
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationPrivacy
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.GetNotificationAppsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.GetNotificationPrivacyUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SetAllNotificationAppsEnabledUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SetNotificationAppEnabledUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SetNotificationPrivacyUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationAppsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeNotificationAppRepository(listOf("Calendar", "Mail"))

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(): NotificationAppsViewModel {
        val dispatchers = testDispatchers(dispatcher)
        return NotificationAppsViewModel(
            getNotificationApps = GetNotificationAppsUseCase(repository, dispatchers),
            setNotificationAppEnabled = SetNotificationAppEnabledUseCase(repository, dispatchers),
            setAllNotificationAppsEnabled = SetAllNotificationAppsEnabledUseCase(repository, dispatchers),
            getNotificationPrivacy = GetNotificationPrivacyUseCase(repository, dispatchers),
            setNotificationPrivacy = SetNotificationPrivacyUseCase(repository, dispatchers),
        )
    }

    private val NotificationAppsViewModel.shownNames: List<String>
        get() = state.value.shownApps.map { it.name }

    @Test
    fun looksForApps() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertEquals(listOf("Calendar", "Mail"), viewModel.shownNames)
        viewModel.onAction(NotificationAppsAction.Search(" mai"))
        assertEquals(listOf("Mail"), viewModel.shownNames)
    }

    @Test
    fun turnsAppsOnAndOff() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(NotificationAppsAction.SetEnabled(viewModel.state.value.shownApps.first(), isEnabled = false))
        assertEquals(listOf(false, true), viewModel.state.value.shownApps.map { it.isEnabled })
        assertEquals(setOf("Calendar"), repository.disabled)
        viewModel.onAction(NotificationAppsAction.SetAllEnabled(areEnabled = false))
        assertEquals(listOf(false, false), viewModel.state.value.shownApps.map { it.isEnabled })
        assertFalse(repository.areEnabledByDefault)
    }

    @Test
    fun choosesWhatAnAppHides() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(NotificationAppsAction.OpenOptions(viewModel.state.value.shownApps.last()))
        assertNull(viewModel.state.value.openPrivacy)
        viewModel.onAction(NotificationAppsAction.OpenPrivacy)
        val hidden = NotificationPrivacy(hidesContents = true, hidesImages = false)
        viewModel.onAction(NotificationAppsAction.ChangePrivacy(hidden))
        assertEquals(hidden, viewModel.state.value.openPrivacy)
        assertEquals(mapOf("Mail" to hidden), repository.privacy)
        viewModel.onAction(NotificationAppsAction.CloseOptions)
        assertNull(viewModel.state.value.openApp)
    }
}
