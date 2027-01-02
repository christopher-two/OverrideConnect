/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.entry

import android.os.Bundle
import android.os.Vibrator
import android.util.Log
import androidx.core.content.getSystemService
import org.kde.kdeconnect.core.ui.ComposeActivity
import org.kde.kdeconnect.feature.runcommand.presentation.link.CommandLinkRoot
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Runs the command of a link, a shortcut or an NFC tag. It's only seen if it can't. */
class RunCommandUrlActivity : ComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val path = intent.data?.pathSegments.orEmpty()
        if (path.size < 2) {
            Log.w(TAG, "This link has no command: ${intent.data}")
            return finish()
        }
        val (deviceId, commandKey) = path
        setComposeContent {
            CommandLinkRoot(
                viewModel = koinViewModel { parametersOf(deviceId, commandKey) },
                onCommandSent = {
                    confirmWithVibration()
                    finish()
                },
            )
        }
    }

    private fun confirmWithVibration() {
        val vibrator = getSystemService<Vibrator>()?.takeIf { it.hasVibrator() } ?: return
        @Suppress("DEPRECATION")
        vibrator.vibrate(VIBRATION_MS)
    }

    private companion object {
        const val TAG = "RunCommandUrlActivity"
        const val VIBRATION_MS = 100L
    }
}
