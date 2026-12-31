/*
 * SPDX-FileCopyrightText: 2023 Dmitry Yudin <dgyudin@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.plugins.mousepad

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.ui.compose.KdeTheme
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.helpers.DefaultPreferences
import org.kde.kdeconnect.ui.compose.icons.AppIcons

private const val INPUT_CACHE_KEY = "compose_send_input_cache"

class ComposeSendActivity : ComposeActivity() {
    private lateinit var plugin: MousePadPlugin
    private val userInput = mutableStateOf(String())
    private val prefs by lazy { DefaultPreferences.get(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs.getString(INPUT_CACHE_KEY, null)?.let { userInput.value = it }

        plugin = KdeConnect.getInstance().getDevicePlugin<MousePadPlugin>(intent.getStringExtra(EXTRA_DEVICE_ID))
            ?: return finish()

        setContent { ComposeSendScreen() }
    }

    override fun onStop() {
        super.onStop()
        prefs.edit {
            if (userInput.value.isNotBlank()) putString(INPUT_CACHE_KEY,userInput.value)
            else remove(INPUT_CACHE_KEY)
        }
    }

    private fun sendComposed() {
        if (!plugin.device.isReachable) {
            // Keep the text so it can be sent once the device reconnects
            Toast.makeText(this, R.string.error_not_reachable, Toast.LENGTH_SHORT).show()
            return
        }
        plugin.sendText(userInput.value)
        clearComposeInput()
    }

    private fun clearComposeInput() {
        userInput.value = String()
    }

    @Composable
    private fun ComposeSendScreen() {
        val focusRequester = remember { FocusRequester() }

        LaunchedEffect(Unit) {
            focusRequester.requestFocus()
        }

        KdeTheme(this) {
            Scaffold(
                modifier = Modifier.imePadding(),
                topBar = {
                    KdeTopAppBar(
                        title = stringResource(R.string.compose_title),
                        subTitle = stringResource(R.string.compose_subtitle),
                        navIconOnClick = { onBackPressedDispatcher.onBackPressed() },
                        navIconDescription = getString(R.string.navigate_up),
                        actions = {
                            FilledTonalButton(
                                onClick = { clearComposeInput() },
                                modifier = Modifier.padding(horizontal = 8.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceBright,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                            ) {
                                Text(stringResource(R.string.clear_compose))
                            }
                        }
                    )
                },
            ) { scaffoldPadding ->
                Column(
                    modifier = Modifier
                        .padding(scaffoldPadding)
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Large text area with big corners; the content is the same plain text state as before.
                    TextField(
                        value = userInput.value,
                        onValueChange = { userInput.value = it },
                        modifier = Modifier
                            .focusRequester(focusRequester)
                            .fillMaxWidth()
                            .weight(1f),
                        placeholder = { Text(stringResource(R.string.compose_placeholder)) },
                        textStyle = MaterialTheme.typography.titleLarge,
                        shape = RoundedCornerShape(32.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceBright,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceBright,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                        ),
                    )
                    Button(
                        onClick = { sendComposed() },
                        enabled = userInput.value.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp),
                        shape = RoundedCornerShape(36.dp),
                    ) {
                        Icon(
                            imageVector = AppIcons.Upload,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                        Text(
                            text = stringResource(R.string.send_compose),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_DEVICE_ID = "deviceId"
    }
}
