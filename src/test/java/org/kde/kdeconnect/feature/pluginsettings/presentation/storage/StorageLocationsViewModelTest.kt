/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.storage

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.feature.pluginsettings.FakeStorageLocationRepository
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageNameError
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.CheckStorageNameUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.DeleteStorageLocationsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.DescribeStorageFolderUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ObserveStorageLocationsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SaveStorageLocationUseCase
import org.kde.kdeconnect.feature.pluginsettings.storageLocation

@OptIn(ExperimentalCoroutinesApi::class)
class StorageLocationsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val photos = storageLocation("Photos")
    private val music = storageLocation("music")
    private val repository = FakeStorageLocationRepository(photos, music)

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(): StorageLocationsViewModel {
        val dispatchers = testDispatchers(dispatcher)
        return StorageLocationsViewModel(
            deviceId = "a",
            observeStorageLocations = ObserveStorageLocationsUseCase(repository, dispatchers),
            describeStorageFolder = DescribeStorageFolderUseCase(repository),
            checkStorageName = CheckStorageNameUseCase(),
            saveStorageLocation = SaveStorageLocationUseCase(repository, dispatchers),
            deleteStorageLocations = DeleteStorageLocationsUseCase(repository, dispatchers),
        )
    }

    @Test
    fun sortsThemByName() = runTest(dispatcher) {
        assertEquals(listOf(music, photos), viewModel().state.value.locations)
    }

    @Test
    fun addsAFolder() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(StorageLocationsAction.Add)
        assertEquals(false, viewModel.state.value.editor?.canSave)
        viewModel.onAction(StorageLocationsAction.PickFolder("content://Films"))
        viewModel.onAction(StorageLocationsAction.ChangeName("My/films"))
        viewModel.onAction(StorageLocationsAction.Save)
        assertNull(viewModel.state.value.editor)
        assertEquals(storageLocation("My_films", "content://Films").name, repository.locations.value.last().name)
        assertTrue("content://Films" in repository.keptUris)
    }

    @Test
    fun aFolderCanOnlyBeThereOnce() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(StorageLocationsAction.Add)
        viewModel.onAction(StorageLocationsAction.PickFolder(music.folder.uri))
        val editor = viewModel.state.value.editor
        assertEquals(true, editor?.isFolderTaken)
        assertNull(editor?.folder)
        viewModel.onAction(StorageLocationsAction.Save)
        assertEquals(2, repository.locations.value.size)
    }

    @Test
    fun renamesALocation() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(StorageLocationsAction.Press(music))
        viewModel.onAction(StorageLocationsAction.ChangeName("Photos"))
        assertEquals(StorageNameError.AlreadyUsed, viewModel.state.value.editor?.nameError)
        viewModel.onAction(StorageLocationsAction.ChangeName("Songs"))
        viewModel.onAction(StorageLocationsAction.Save)
        assertEquals(listOf(photos, music.copy(name = "Songs")), repository.locations.value)
    }

    @Test
    fun deletesOnlyWhatIsMarked() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(StorageLocationsAction.LongPress(music))
        viewModel.onAction(StorageLocationsAction.Press(photos))
        assertEquals(setOf(music.folder.uri, photos.folder.uri), viewModel.state.value.selectedUris)
        viewModel.onAction(StorageLocationsAction.Press(music))
        viewModel.onAction(StorageLocationsAction.DeleteSelected)
        assertNull(viewModel.state.value.selectedUris)
        assertEquals(listOf(music), repository.locations.value)
        assertEquals(setOf(music.folder.uri), repository.keptUris)
    }
}
