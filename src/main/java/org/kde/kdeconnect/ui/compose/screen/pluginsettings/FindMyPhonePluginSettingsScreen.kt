/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.pluginsettings

import org.kde.kdeconnect.ui.compose.KdeGroup
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.ui.compose.preferences.PreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.rememberBooleanPreference
import org.kde.kdeconnect.ui.compose.preferences.rememberStringPreference
import org.kde.kdeconnect_tp.R

private fun hasCameraPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
        PackageManager.PERMISSION_GRANTED

@Composable
fun FindMyPhonePluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val activity = context as? Activity
    val prefs = plugin.preferences
    val ringtoneKey = stringResource(R.string.findmyphone_preference_key_ringtone)
    val flashlightKey = stringResource(R.string.findmyphone_preference_key_flashlight)

    val ringtoneValue = rememberStringPreference(
        prefs,
        ringtoneKey,
        Settings.System.DEFAULT_RINGTONE_URI.toString(),
    )
    val flashlight = rememberBooleanPreference(prefs, flashlightKey, false)

    val ringtoneSummary = remember(ringtoneValue) {
        runCatching {
            val uri = ringtoneValue.toUri()
            RingtoneManager.getRingtone(context, uri)?.getTitle(context)
        }.getOrNull() ?: ringtoneValue
    }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val uri = IntentCompat.getParcelableExtra(
                result.data!!,
                RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                Uri::class.java,
            )
            if (uri != null) {
                prefs.edit { putString(ringtoneKey, uri.toString()) }
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            prefs.edit { putBoolean(flashlightKey, true) }
        } else {
            if (activity == null || !ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.CAMERA
                )
            ) {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                Toast.makeText(
                    context,
                    R.string.findmyphone_open_settings_for_camera,
                    Toast.LENGTH_LONG,
                ).show()
                context.startActivity(intent)
            } else {
                Toast.makeText(
                    context,
                    R.string.findmyphone_camera_explanation,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (!hasCameraPermission(context) && prefs.getBoolean(flashlightKey, false)) {
            prefs.edit { putBoolean(flashlightKey, false) }
        }
    }

    // Also sync once when the screen is first shown.
    LaunchedEffect(Unit) {
        if (!hasCameraPermission(context) && prefs.getBoolean(flashlightKey, false)) {
            prefs.edit { putBoolean(flashlightKey, false) }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 120.dp)) {
        item {
            KdeGroup {
                PreferenceRow(
                    title = stringResource(R.string.findmyphone_ringtone_title),
                    summary = ringtoneSummary,
                    icon = AppIcons.MusicNote,
                    onClick = {
                        val existingValue = prefs.getString(ringtoneKey, null)
                        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            putExtra(
                                RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI,
                                Settings.System.DEFAULT_NOTIFICATION_URI
                            )
                            if (existingValue != null) {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingValue.toUri())
                            } else {
                                putExtra(
                                    RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                                    Settings.System.DEFAULT_RINGTONE_URI
                                )
                            }
                        }
                        ringtonePickerLauncher.launch(intent)
                    },
                )
                SwitchPreferenceRow(
                    title = stringResource(R.string.findmyphone_flash_title),
                    summary = stringResource(R.string.findmyphone_camera_explanation),
                    icon = AppIcons.Bolt,
                    checked = flashlight,
                    onCheckedChange = { checked ->
                        if (checked) {
                            if (hasCameraPermission(context)) {
                                prefs.edit { putBoolean(flashlightKey, true) }
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        } else {
                            prefs.edit { putBoolean(flashlightKey, false) }
                        }
                    },
                )
            }
        }
    }
}
