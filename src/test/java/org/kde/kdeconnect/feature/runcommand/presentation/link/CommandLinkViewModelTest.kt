/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.link

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.runcommand.FakeRunCommandRepository
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandLinkResult
import org.kde.kdeconnect.feature.runcommand.domain.usecase.RunCommandFromLinkUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class CommandLinkViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val repository = FakeRunCommandRepository(null)

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel() =
        CommandLinkViewModel("a", "1", RunCommandFromLinkUseCase(repository, testDispatchers(dispatcher)))

    @Test
    fun runsTheCommandOfTheLink() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertEquals(CommandLinkEvent.CommandSent, viewModel.events.first())
        assertEquals(listOf("link a 1"), repository.calls)
        assertNull(viewModel.state.value.failure)
    }

    @Test
    fun tellsWhyItCouldNot() = runTest(dispatcher) {
        repository.linkResult = CommandLinkResult.NotReachable
        assertEquals(CommandLinkResult.NotReachable, viewModel().state.value.failure)
    }
}
