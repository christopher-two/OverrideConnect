/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.network.HttpClientImpl
import org.kde.kdeconnect.core.testing.MockSharedPreference
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowBuild

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class DeviceNameFetcherTest {

    private val localDevice = mockk<LocalDevice>(relaxed = true)
    private val preferences = MockSharedPreference()
    private val dispatchers = AppDispatchers(io = UnconfinedTestDispatcher())

    private fun fetch(status: HttpStatusCode = HttpStatusCode.OK) {
        ShadowBuild.setModel("SM-1")
        val database = "Retail Branding,Marketing Name,Device,Model\nA,Other,x,SM-0\nSamsung,Galaxy One,y,sm-1\n"
        // The one of Google comes in UTF-16 with its byte order mark
        val engine = MockEngine { respond(database.toByteArray(Charsets.UTF_16), status) }
        DeviceNameFetcher(localDevice, preferences, HttpClientImpl(engine, dispatchers), dispatchers).fetchIfNeeded()
    }

    @Test
    fun thePhoneIsCalledByItsCommercialName() {
        fetch()
        verify(timeout = 5_000, exactly = 1) { localDevice.rename("Galaxy One") }
    }

    @Test
    fun itTriesAgainAnotherDayIfItCannotBeDownloaded() {
        fetch(HttpStatusCode.InternalServerError)
        verify(exactly = 0) { localDevice.rename(any()) }
        assertEquals(false, preferences.getBoolean("device_name_downloaded_preference", false))
    }
}
