/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.pluginsettings

import org.kde.kdeconnect.ui.compose.KdeGroup
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.net.toUri
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.plugins.share.ShareDestination
import org.kde.kdeconnect.ui.compose.preferences.PreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.rememberBooleanPreference
import org.kde.kdeconnect.ui.compose.preferences.rememberStringPreference
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.helpers.DefaultPreferences

@Composable
fun SharePluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = remember(context) { DefaultPreferences.get(context) }

    val customized = rememberBooleanPreference(
        prefs,
        ShareDestination.PREFERENCE_CUSTOMIZE_DESTINATION,
        false,
    )
    val destination = rememberStringPreference(
        prefs,
        ShareDestination.PREFERENCE_DESTINATION,
        "",
    )
    val notificationPref = rememberBooleanPreference(
        prefs,
        "share_notification_preference",
        true,
    )

    val openDocumentTreeLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            ShareDestination.saveStorageLocationPreference(context, uri)
        }
    }

    val folderSummary = if (customized && destination.isNotEmpty()) {
        destination.toUri().path ?: destination
    } else {
        ShareDestination.getDefaultDestinationDirectory().absolutePath
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 120.dp)) {
        item {
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.share_destination_custom_title),
                    summary = stringResource(
                        if (customized) {
                            R.string.share_destination_customize_summary_enabled
                        } else {
                            R.string.share_destination_customize_summary_disabled
                        }
                    ),
                    checked = customized,
                    icon = AppIcons.Folder,
                    onCheckedChange = { checked ->
                        prefs.edit { putBoolean(ShareDestination.PREFERENCE_CUSTOMIZE_DESTINATION, checked) }
                    },
                )
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                    SwitchPreferenceRow(
                        title = stringResource(R.string.share_notification_preference),
                        summary = stringResource(R.string.share_notification_preference_summary),
                        checked = notificationPref,
                        onCheckedChange = { checked ->
                            prefs.edit { putBoolean("share_notification_preference", checked) }
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            KdeGroup {
                PreferenceRow(
                    title = stringResource(R.string.share_destination_folder_title),
                    summary = folderSummary,
                    enabled = customized,
                    onClick = {
                        openDocumentTreeLauncher.launch(null)
                    },
                    // The mockup shows this row without an action circle; the row stays clickable.
                    trailing = {},
                )
            }
        }
    }
}
