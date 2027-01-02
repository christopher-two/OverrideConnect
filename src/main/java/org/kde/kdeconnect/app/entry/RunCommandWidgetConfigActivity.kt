/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.entry

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import org.kde.kdeconnect.core.ui.ComposeActivity
import org.kde.kdeconnect.core.ui.shell.StandaloneShell
import org.kde.kdeconnect.feature.runcommand.presentation.widget.WidgetDeviceRoot
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The launcher opens it when the widget is placed, and the widget itself when its title is tapped. */
class RunCommandWidgetConfigActivity : ComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED) // Unless a device is chosen

        val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return finish()

        setComposeContent {
            StandaloneShell(onBack = ::finish) { paddingValues ->
                WidgetDeviceRoot(
                    viewModel = koinViewModel { parametersOf(widgetId) },
                    paddingValues = paddingValues,
                    onDeviceAssigned = {
                        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
                        finish()
                    },
                )
            }
        }
    }
}
