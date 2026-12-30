/*
 * SPDX-FileCopyrightText: 2014 Ahmed I. Khalil <ahmedibrahimkhali@gmail.com>
 * SPDX-FileCopyrightText: 2020 Sylvia van Os <sylvia@hackerchick.me>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mousepad

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect.ui.compose.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect.ui.compose.preferences.rememberBooleanPreference
import org.kde.kdeconnect_tp.R

class BigscreenActivity : ComposeActivity() {

    private lateinit var plugin: MousePadPlugin

    private val speechResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            // The results are ordered by confidence, use the first one
            val firstResult = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (firstResult != null) {
                plugin.sendText(firstResult)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        plugin = KdeConnect.getInstance().getDevicePlugin<MousePadPlugin>(intent.getStringExtra(EXTRA_DEVICE_ID))
            ?: return finish()

        setComposeContent {
            val context = LocalContext.current
            val deviceName by plugin.device.nameFlow.collectAsStateWithLifecycle()
            val isReachable by plugin.device.isReachableFlow.collectAsStateWithLifecycle()
            val prefs = plugin.preferences

            val showBack = rememberBooleanPreference(prefs, context.getString(R.string.pref_bigscreen_show_back), true)
            val showHome = rememberBooleanPreference(prefs, context.getString(R.string.pref_bigscreen_show_home), true)
            val showClose = rememberBooleanPreference(prefs, context.getString(R.string.pref_bigscreen_show_close), true)
            val speechAvailable = remember { SpeechRecognizer.isRecognitionAvailable(context) }

            var showMicPermissionDialog by remember { mutableStateOf(false) }

            val micPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    activateSTT()
                }
            }

            Scaffold(
                topBar = {
                    KdeTopAppBar(
                        title = stringResource(R.string.pref_plugin_bigscreen),
                        subTitle = deviceName,
                        navIcon = Icons.AutoMirrored.Filled.ArrowBack,
                        navIconDescription = stringResource(R.string.navigate_up),
                        navIconOnClick = { finish() },
                        actions = {
                            IconButton(onClick = {
                                val intent = Intent(context, MousePadActivity::class.java).apply {
                                    putExtra(MousePadActivity.EXTRA_DEVICE_ID, plugin.device.deviceId)
                                }
                                context.startActivity(intent)
                            }) {
                                Icon(
                                    painter = painterResource(R.drawable.touchpad_plugin_action_24dp),
                                    contentDescription = stringResource(R.string.show_mouse_and_keyboard),
                                )
                            }
                        },
                    )
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(4.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        RemoteRow {
                            RemoteButton(
                                iconRes = R.drawable.ic_home_black_24dp,
                                contentDescription = stringResource(R.string.bigscreen_home),
                                visible = showHome,
                                onClick = { plugin.sendHome() },
                            )
                            RemoteButton(
                                iconRes = R.drawable.outline_arrow_drop_up_24,
                                contentDescription = stringResource(R.string.bigscreen_up),
                                onClick = { plugin.sendUp() },
                            )
                            RemoteButton(
                                iconRes = R.drawable.ic_close,
                                contentDescription = stringResource(R.string.bigscreen_close),
                                visible = showClose,
                                onClick = { plugin.sendClose() },
                            )
                        }
                        RemoteRow {
                            RemoteButton(
                                iconRes = R.drawable.outline_arrow_left_24,
                                contentDescription = stringResource(R.string.bigscreen_left),
                                onClick = { plugin.sendLeft() },
                            )
                            RemoteButton(
                                iconRes = R.drawable.ic_keyboard_return_black_24dp,
                                contentDescription = stringResource(R.string.bigscreen_select),
                                onClick = { plugin.sendSelect() },
                            )
                            RemoteButton(
                                iconRes = R.drawable.outline_arrow_right_24,
                                contentDescription = stringResource(R.string.bigscreen_right),
                                onClick = { plugin.sendRight() },
                            )
                        }
                        RemoteRow {
                            RemoteButton(
                                iconRes = R.drawable.ic_arrow_back_black_24dp,
                                contentDescription = stringResource(R.string.bigscreen_back),
                                visible = showBack,
                                onClick = { plugin.sendBack() },
                            )
                            RemoteButton(
                                iconRes = R.drawable.outline_arrow_drop_down_24,
                                contentDescription = stringResource(R.string.bigscreen_down),
                                onClick = { plugin.sendDown() },
                            )
                            RemoteButton(
                                iconRes = R.drawable.ic_mic_black,
                                contentDescription = stringResource(R.string.bigscreen_mic),
                                visible = speechAvailable,
                                onClick = {
                                    if (plugin.hasMicPermission()) {
                                        activateSTT()
                                    } else {
                                        showMicPermissionDialog = true
                                    }
                                },
                            )
                        }
                    }

                    DeviceDisconnectedOverlay(isReachable = isReachable)
                }
            }

            if (showMicPermissionDialog) {
                AlertDialog(
                    onDismissRequest = { showMicPermissionDialog = false },
                    title = { Text(plugin.displayName) },
                    text = { Text(stringResource(R.string.bigscreen_optional_permission_explanation)) },
                    confirmButton = {
                        TextButton(onClick = {
                            showMicPermissionDialog = false
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }) {
                            Text(stringResource(R.string.ok))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showMicPermissionDialog = false }) {
                            Text(stringResource(R.string.cancel))
                        }
                    },
                )
            }
        }
    }

    fun activateSTT() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_PROMPT, R.string.bigscreen_speech_extra_prompt)
        }
        speechResultLauncher.launch(intent)
    }

    companion object {
        const val EXTRA_DEVICE_ID = "deviceId"
    }
}

@Composable
private fun ColumnScope.RemoteRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        content = content,
    )
}

@Composable
private fun RowScope.RemoteButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    visible: Boolean = true,
) {
    if (!visible) {
        Spacer(modifier = Modifier.weight(1f))
        return
    }
    FilledTonalButton(
        onClick = onClick,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            modifier = Modifier.size(40.dp),
        )
    }
}
