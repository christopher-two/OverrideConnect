/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.entry

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import org.kde.kdeconnect.feature.settings.R
import org.kde.kdeconnect.feature.share.presentation.sendfiles.SendFilesAction
import org.kde.kdeconnect.feature.share.presentation.sendfiles.SendFilesEvent
import org.kde.kdeconnect.feature.share.presentation.sendfiles.SendFilesViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

/**
 * Asks for the files to send. It has nothing to show of its own, but it has to stay until they have been opened:
 * the permission to read them goes away with it.
 */
class SendFilesActivity : ComponentActivity() {

    private val viewModel: SendFilesViewModel by viewModel {
        parametersOf(intent.getStringExtra(EXTRA_DEVICE_ID).orEmpty())
    }

    private val chooseFiles = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        viewModel.onAction(SendFilesAction.Send(uris.map(Uri::toString)))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!intent.hasExtra(EXTRA_DEVICE_ID)) return finish()
        lifecycleScope.launch {
            viewModel.events.collect { event ->
                when (event) {
                    SendFilesEvent.Finished -> finish()
                }
            }
        }
        if (savedInstanceState == null) openChooser()
    }

    private fun openChooser() {
        try {
            chooseFiles.launch("*/*")
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_file_browser, Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    companion object {
        private const val EXTRA_DEVICE_ID = "deviceId"

        fun createIntent(context: Context, deviceId: String): Intent =
            Intent(context, SendFilesActivity::class.java).putExtra(EXTRA_DEVICE_ID, deviceId)
    }
}
