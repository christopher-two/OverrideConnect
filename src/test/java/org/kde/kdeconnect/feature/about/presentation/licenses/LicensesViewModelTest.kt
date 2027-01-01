/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.licenses

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.about.FakeAboutRepository
import org.kde.kdeconnect.feature.about.domain.usecase.GetLicensesUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class LicensesViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    @Test
    fun readsTheLicenses() = runTest(dispatcher) {
        val repository = FakeAboutRepository(listOf("GPL"))
        val viewModel = LicensesViewModel(GetLicensesUseCase(repository, testDispatchers(dispatcher)))
        assertEquals(LicensesState(isLoading = true), viewModel.state.value)
        advanceUntilIdle()
        assertEquals(LicensesState(isLoading = false, licenses = listOf("GPL")), viewModel.state.value)
    }
}
