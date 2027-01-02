/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.plugins

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.albertvaka.classindexksp.LoadablePlugin as loadablePlugins
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.app.di.appModules
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.koinApplication

@RunWith(AndroidJUnit4::class)
class PluginsModuleTest {

    private val koin = koinApplication {
        androidContext(ApplicationProvider.getApplicationContext<Application>())
        modules(appModules)
    }.koin

    @Test
    fun makesEveryPluginForEachDevice() {
        for (pluginClass in loadablePlugins) {
            val plugin: Plugin = koin.get(pluginClass)
            assertEquals(pluginClass, plugin::class)
            assertNotSame(plugin, koin.get<Plugin>(pluginClass))
        }
    }
}
