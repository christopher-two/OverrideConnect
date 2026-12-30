/*
 * SPDX-FileCopyrightText: 2021 Daniel Weigl <DanielWeigl@gmx.at>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.mousepad

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.BackgroundService
import org.kde.kdeconnect.Device
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.helpers.SafeTextChecker
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.components.KdeCard
import org.kde.kdeconnect.ui.compose.components.SectionHeader
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.helpers.DefaultPreferences

class SendKeystrokesToHostActivity : ComposeActivity() {

    private var contentIsOkay: Boolean = false
    private var textToSend by mutableStateOf("")
    private var devices by mutableStateOf<List<Device>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setComposeContent {
            Scaffold(
                topBar = {
                    KdeTopAppBar(
                        title = stringResource(R.string.pref_plugin_mousepad_send_keystrokes),
                        navIcon = Icons.AutoMirrored.Filled.ArrowBack,
                        navIconDescription = stringResource(R.string.navigate_up),
                        navIconOnClick = { onBackPressedDispatcher.onBackPressed() },
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    OutlinedTextField(
                        value = textToSend,
                        onValueChange = { textToSend = it },
                        label = { Text(stringResource(R.string.sendkeystrokes_textbox_hint)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                    )
                    SectionHeader(title = stringResource(R.string.sendkeystrokes_send_to))
                    if (devices.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.device_list_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            items(items = devices, key = { it.deviceId }) { device ->
                                KdeCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { deviceClicked(device) },
                                    content = {
                                        androidx.compose.foundation.layout.Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                painter = painterResource(device.iconDrawable),
                                                contentDescription = null,
                                            )
                                            Text(
                                                text = device.name,
                                                style = MaterialTheme.typography.bodyLarge,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(start = 12.dp),
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()

        val prefs = DefaultPreferences.get(this)
        if (!prefs.getBoolean(getString(R.string.pref_sendkeystrokes_enabled), true)) {
            Toast.makeText(applicationContext, R.string.sendkeystrokes_disabled_toast, Toast.LENGTH_LONG).show()
            finish()
        } else {
            val intent = intent
            val type = intent.type

            if ("text/x-keystrokes" == type) {
                val toSend = intent.getStringExtra(Intent.EXTRA_TEXT)
                textToSend = toSend ?: ""

                // if the preference send_safe_text_immediately is true, we will check if exactly one
                // device is connected and send the text to it without user confirmation, to make sending of
                // short and safe text like PINs/TANs very fluent
                //
                // (contentIsOkay gets used in updateDeviceList again)
                contentIsOkay = if (prefs.getBoolean(getString(R.string.pref_send_safe_text_immediately), true)) {
                    val safeTextChecker = SafeTextChecker(SAFE_CHARS, MAX_SAFE_LENGTH)
                    safeTextChecker.isSafe(toSend)
                } else {
                    false
                }

                // If we trust the sending app, check if there is only one device paired / reachable...
                if (contentIsOkay) {
                    val reachableDevices = KdeConnect.getInstance().devices.values
                        .filter { it.isReachable }
                        .take(2) // we only need the first two; if its more than one, we need to show the user the device-selection

                    // if its exactly one just send the text to it
                    if (reachableDevices.size == 1) {
                        // send the text and close this activity
                        sendKeys(reachableDevices[0])
                        finish()
                        return
                    }
                }

                KdeConnect.getInstance().addDeviceListChangedCallback("SendKeystrokesToHostActivity") {
                    runOnUiThread { updateDeviceList() }
                }
                BackgroundService.ForceRefreshConnections(this) // force a network re-discover
                updateDeviceList()
            } else {
                Toast.makeText(applicationContext, R.string.sendkeystrokes_wrong_data, Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    override fun onStop() {
        KdeConnect.getInstance().removeDeviceListChangedCallback("SendKeystrokesToHostActivity")
        super.onStop()
    }

    private fun sendKeys(device: Device) {
        val toSend = textToSend.trim()
        if (toSend.isNotEmpty()) {
            val plugin = KdeConnect.getInstance().getDevicePlugin(device.deviceId, MousePadPlugin::class.java)
            if (plugin == null) {
                finish()
                return
            }
            plugin.sendText(toSend)
            Toast.makeText(
                applicationContext,
                getString(R.string.sendkeystrokes_sent_text, toSend, device.name),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun updateDeviceList() {
        val devicesList = KdeConnect.getInstance().devices.values
            .filter { it.isReachable && it.isPaired }
        devices = devicesList

        // only one device is connected and we trust the text to send -> send it and close the activity.
        // Usually we already check it in `onStart` - but if the BackgroundService was not started/connected to the host
        // it will not have the deviceList in memory. Use this callback as second chance (but it will flicker a bit, because the activity might
        // already been visible and get closed again quickly)
        if (devicesList.size == 1 && contentIsOkay) {
            val device = devicesList[0]
            sendKeys(device)
            finish() // close the activity
        }
    }

    private fun deviceClicked(device: Device) {
        sendKeys(device)
        finish() // close the activity
    }

    companion object {
        // text with these length and content can be send without user confirmation.
        // more or less chosen arbitrarily, so that we allow short PINS and TANS without interruption (if only one device is connected)
        // but also be on the safe side, so that apps cant send any harmful content
        const val MAX_SAFE_LENGTH = 8
        const val SAFE_CHARS = "1234567890"
    }
}
