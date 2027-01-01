/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.di

import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.controller.NavigationControllerImpl
import org.kde.kdeconnect.feature.navigation.navigator.MainNavigator
import org.kde.kdeconnect.feature.navigation.navigator.NavigationStateSaver
import org.kde.kdeconnect.feature.navigation.navigator.RootNavigator
import org.koin.androidx.scope.dsl.activityRetainedScope
import org.koin.dsl.module

/**
 * Lives as long as the activity that holds the shell, through configuration changes. It's not a
 * singleton because a notification can open a second one over the activity of a plugin.
 */
val navigationModule = module {
    activityRetainedScope {
        scoped { RootNavigator() }
        scoped { MainNavigator() }
        scoped<NavigationController> { NavigationControllerImpl(get(), get()) }
        scoped { NavigationStateSaver(get(), get()) }
    }
}
