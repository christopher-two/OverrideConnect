/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.entry

import android.os.Bundle
import android.util.Log
import androidx.core.content.pm.ShortcutManagerCompat
import org.kde.kdeconnect.core.ui.ComposeActivity
import org.kde.kdeconnect.core.ui.shell.StandaloneShell
import org.kde.kdeconnect.feature.share.presentation.ShareRoot
import org.kde.kdeconnect.feature.share.presentation.toSharedContent
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Where the other apps share to. */
class ShareActivity : ComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val content = intent.toSharedContent()
        if (content == null) {
            Log.w(TAG, "There is nothing we know how to share")
            return finish()
        }
        // Android adds the one of the shortcut by itself
        val chosenDeviceId = intent.getStringExtra(EXTRA_DEVICE_ID)
            ?: intent.getStringExtra(ShortcutManagerCompat.EXTRA_SHORTCUT_ID)
        setComposeContent {
            StandaloneShell(onBack = ::finish) { paddingValues ->
                ShareRoot(
                    viewModel = koinViewModel { parametersOf(content, chosenDeviceId) },
                    paddingValues = paddingValues,
                    onFinished = ::finish,
                )
            }
        }
    }

    companion object {
        const val EXTRA_DEVICE_ID = "deviceId"
        private const val TAG = "ShareActivity"
    }
}
