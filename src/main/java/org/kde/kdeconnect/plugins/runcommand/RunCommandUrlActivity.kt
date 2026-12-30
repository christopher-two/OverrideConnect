/*
 * SPDX-FileCopyrightText: 2018 Nicolas Fella <nicolas.fella@gmx.de>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.runcommand

import android.os.Bundle
import android.os.Vibrator
import android.util.Log
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect_tp.R

class RunCommandUrlActivity : ComposeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent.action != null) {
            try {
                val uri = intent.data ?: return
                val deviceId = uri.pathSegments[0]

                val device = KdeConnect.getInstance().getDevice(deviceId)

                if (device == null) {
                    error(R.string.runcommand_nosuchdevice)
                    return
                }

                if (!device.isPaired) {
                    error(R.string.runcommand_notpaired)
                    return
                }

                if (!device.isReachable) {
                    error(R.string.runcommand_notreachable)
                    return
                }

                val plugin = device.getPlugin<RunCommandPlugin>()
                if (plugin == null) {
                    error(R.string.runcommand_noruncommandplugin)
                    return
                }

                plugin.runCommand(uri.pathSegments[1])
                finish()

                val vibrator = getSystemService<Vibrator>()
                if (vibrator != null && vibrator.hasVibrator()) {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(100)
                }
            } catch (e: Exception) {
                Log.e("RuncommandPlugin", "Exception", e)
            }
        }
    }

    private fun error(@StringRes message: Int) {
        setComposeContent {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(message),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
