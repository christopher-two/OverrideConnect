/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.entry

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import org.kde.kdeconnect.core.ui.ComposeActivity
import org.kde.kdeconnect.core.ui.shell.StandaloneShell
import org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes.SendKeystrokesRoot
import org.kde.kdeconnect_tp.R
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Lets other apps write a text with the keyboard of a device, such as the code of an authenticator. */
class SendKeystrokesActivity : ComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.type != MIME_TYPE) {
            Toast.makeText(this, R.string.sendkeystrokes_wrong_data, Toast.LENGTH_LONG).show()
            return finish()
        }
        val text = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        setComposeContent {
            StandaloneShell(onBack = ::finish) { paddingValues ->
                SendKeystrokesRoot(
                    viewModel = koinViewModel { parametersOf(text) },
                    paddingValues = paddingValues,
                    onFinished = ::finish,
                )
            }
        }
    }

    private companion object {
        const val MIME_TYPE = "text/x-keystrokes"
    }
}
