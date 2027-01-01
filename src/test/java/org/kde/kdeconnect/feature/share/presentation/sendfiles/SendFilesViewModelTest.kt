/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation.sendfiles

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.share.FakeShareRepository
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.domain.usecase.ShareContentUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class SendFilesViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeShareRepository()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel() = SendFilesViewModel("a", ShareContentUseCase(repository, testDispatchers(dispatcher)))

    @Test
    fun finishesOnceTheFilesAreOpened() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(SendFilesAction.Send(listOf("content://1")))
        assertEquals(SendFilesEvent.Finished, viewModel.events.first())
        assertEquals(listOf("a" to SharedContent.Files(listOf("content://1"))), repository.shared)
    }

    @Test
    fun finishesIfNothingIsChosen() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(SendFilesAction.Send(emptyList()))
        assertEquals(SendFilesEvent.Finished, viewModel.events.first())
        assertTrue(repository.shared.isEmpty())
    }
}
