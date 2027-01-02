/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.findmyphone

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceRow
import org.kde.kdeconnect.core.designsystem.components.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.pluginsettings.R
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingValues
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextValue
import org.kde.kdeconnect.feature.pluginsettings.presentation.components.SettingsColumn

@Composable
internal fun FindMyPhoneSettingsScreen(
    values: SettingValues,
    onChange: (SettingChange) -> Unit,
    snackbarHostState: SnackbarHostState,
    paddingValues: PaddingValues,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val coroutineScope = rememberCoroutineScope()
    val cameraExplanation = stringResource(R.string.findmyphone_camera_explanation)
    val cameraInSettings = stringResource(R.string.findmyphone_open_settings_for_camera)
    val openSettings = stringResource(UiR.string.open_settings)

    val ringtonePicker = rememberLauncherForActivityResult(PickRingtoneContract()) { uri ->
        if (uri != null) onChange(SettingChange.Text(TextSetting.Ringtone, uri.toString()))
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        val canAskAgain = activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
        when {
            isGranted -> onChange(SettingChange.Switch(SwitchSetting.FlashWhenRinging, isOn = true))
            canAskAgain -> coroutineScope.launch { snackbarHostState.showSnackbar(cameraExplanation) }
            else -> coroutineScope.launch {
                if (snackbarHostState.showSnackbar(cameraInSettings, openSettings) == SnackbarResult.ActionPerformed) {
                    context.openAppSettings()
                }
            }
        }
    }

    // The permission can be taken away in the settings of Android
    val isFlashOn = values.isOn(SwitchSetting.FlashWhenRinging)
    val currentOnChange by rememberUpdatedState(onChange)
    LifecycleResumeEffect(isFlashOn) {
        if (isFlashOn && !context.canUseCamera()) {
            currentOnChange(SettingChange.Switch(SwitchSetting.FlashWhenRinging, isOn = false))
        }
        onPauseOrDispose {}
    }

    SettingsColumn(paddingValues) {
        KdeGroup {
            val ringtone = values.texts[TextSetting.Ringtone]
            PreferenceRow(
                title = stringResource(R.string.findmyphone_ringtone_title),
                summary = ringtone?.let { it.label ?: it.value },
                icon = AppIcons.MusicNote,
                onClick = { ringtonePicker.launch(ringtone?.value?.toUri()) },
            )
            SwitchPreferenceRow(
                title = stringResource(R.string.findmyphone_flash_title),
                summary = cameraExplanation,
                icon = AppIcons.Bolt,
                checked = isFlashOn,
                onCheckedChange = { isOn ->
                    if (isOn && !context.canUseCamera()) {
                        cameraPermission.launch(Manifest.permission.CAMERA)
                    } else {
                        onChange(SettingChange.Switch(SwitchSetting.FlashWhenRinging, isOn))
                    }
                },
            )
        }
    }
}

private fun Context.canUseCamera(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private fun Context.openAppSettings() {
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
}

@KdeThemePreviews
@Composable
private fun FindMyPhoneSettingsPreview() {
    KdeTheme {
        FindMyPhoneSettingsScreen(
            values = SettingValues(
                switches = mapOf(SwitchSetting.FlashWhenRinging to false),
                texts = mapOf(TextSetting.Ringtone to TextValue("content://x", label = "Argon")),
            ),
            onChange = {},
            snackbarHostState = SnackbarHostState(),
            paddingValues = PaddingValues(),
        )
    }
}
