/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.pluginsettings

import org.kde.kdeconnect.helpers.DefaultPreferences
import org.kde.kdeconnect.plugins.mpris.catalog.CatalogStore
import org.kde.kdeconnect.plugins.mpris.catalog.catalogAvailable
import org.kde.kdeconnect.plugins.mpris.lyrics.LyricsConsent
import org.kde.kdeconnect.ui.compose.KdeGroup
import org.kde.kdeconnect.ui.compose.KdeThickSlider
import org.kde.kdeconnect.ui.compose.KdeToggleGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import kotlin.math.roundToInt
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import org.kde.kdeconnect.DeviceType
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.plugins.mousepad.MousePadPlugin
import org.kde.kdeconnect.ui.compose.preferences.ListPreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.LongSummaryPreferenceCategory
import org.kde.kdeconnect.ui.compose.preferences.PreferenceCategory
import org.kde.kdeconnect.ui.compose.preferences.SliderPreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.rememberBooleanPreference
import org.kde.kdeconnect.ui.compose.preferences.rememberIntPreference
import org.kde.kdeconnect.ui.compose.preferences.rememberStringPreference
import org.kde.kdeconnect_tp.R

@Composable
fun ClipboardPluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences
    val key = context.getString(R.string.clipboard_preference_key_skip_sensitive)
    val checked = rememberBooleanPreference(prefs, key, false)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.clipboard_preference_title_skip_sensitive),
                    summary = stringResource(R.string.clipboard_preference_summary_skip_sensitive),
                    checked = checked,
                    onCheckedChange = { prefs.edit { putBoolean(key, it) } },
                )
            }
        }
    }
}

@Composable
fun PresenterPluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences
    val volumeKeysKey = context.getString(R.string.pref_presenter_enable_volume_keys)
    val sensitivityKey = context.getString(R.string.pref_presenter_sensitivity)
    val volumeKeys = rememberBooleanPreference(prefs, volumeKeysKey, true)
    val sensitivity = rememberIntPreference(prefs, sensitivityKey, 50)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.pref_presenter_enable_volume_keys_title),
                    summary = stringResource(R.string.pref_presenter_enable_volume_keys_summary),
                    checked = volumeKeys,
                    onCheckedChange = { prefs.edit { putBoolean(volumeKeysKey, it) } },
                )
                SliderPreferenceRow(
                    title = stringResource(R.string.pref_presenter_sensitivity_title),
                    value = sensitivity,
                    onValueChange = { prefs.edit { putInt(sensitivityKey, it) } },
                )
            }
        }
    }
}

@Composable
fun RemoteKeyboardIMEPluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences
    val key = context.getString(R.string.remotekeyboard_editing_only)
    val checked = rememberBooleanPreference(prefs, key, true)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.remotekeyboard_editing_only_title),
                    checked = checked,
                    onCheckedChange = { prefs.edit { putBoolean(key, it) } },
                )
            }
        }
    }
}

@Composable
fun DigitizerPluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences
    val hideKey = context.getString(R.string.digitizer_preference_key_hide_draw_button)
    val sideKey = context.getString(R.string.digitizer_preference_key_draw_button_side)
    val defaultSide = context.getString(R.string.digitizer_preference_value_default_draw_button_side)
    val hide = rememberBooleanPreference(prefs, hideKey, false)
    val side = rememberStringPreference(prefs, sideKey, defaultSide)
    val entries = stringArrayResource(R.array.digitizer_preference_entries_draw_button_side).toList()
    val values = stringArrayResource(R.array.digitizer_preference_values_draw_button_side).toList()

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.digitizer_preference_title_hide_draw_button),
                    summary = stringResource(R.string.digitizer_preference_summary_hide_draw_button),
                    checked = hide,
                    onCheckedChange = { prefs.edit { putBoolean(hideKey, it) } },
                )
                ListPreferenceRow(
                    title = stringResource(R.string.digitizer_preference_title_draw_button_side),
                    entries = entries,
                    values = values,
                    value = side,
                    onValueChange = { prefs.edit { putString(sideKey, it) } },
                )
            }
        }
    }
}

@Composable
fun MousePadPluginSettingsScreen(plugin: MousePadPlugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences

    val singleTapKey = context.getString(R.string.mousepad_single_tap_key)
    val doubleTapKey = context.getString(R.string.mousepad_double_tap_key)
    val tripleTapKey = context.getString(R.string.mousepad_triple_tap_key)
    val sensitivityKey = context.getString(R.string.mousepad_sensitivity_key)
    val accelerationKey = context.getString(R.string.mousepad_acceleration_profile_key)
    val scrollKey = context.getString(R.string.mousepad_scroll_direction)
    val scrollSensitivityKey = context.getString(R.string.mousepad_scroll_sensitivity)
    val gyroEnabledKey = context.getString(R.string.gyro_mouse_enabled)
    val gyroSensitivityKey = context.getString(R.string.gyro_mouse_sensitivity)
    val mouseButtonsKey = context.getString(R.string.mousepad_mouse_buttons_enabled_pref)
    val doubleTapDragKey = context.getString(R.string.mousepad_doubletap_drag_enabled_pref)
    val keystrokesEnabledKey = context.getString(R.string.pref_sendkeystrokes_enabled)
    val safeTextKey = context.getString(R.string.pref_send_safe_text_immediately)
    val showKeyboardKey = context.getString(R.string.pref_mousepad_show_keyboard)
    val bigscreenBackKey = context.getString(R.string.pref_bigscreen_show_back)
    val bigscreenHomeKey = context.getString(R.string.pref_bigscreen_show_home)
    val bigscreenCloseKey = context.getString(R.string.pref_bigscreen_show_close)
    val bigscreenHideInputKey = context.getString(R.string.pref_bigscreen_hide_mouse_input)

    val singleTap = rememberStringPreference(prefs, singleTapKey, context.getString(R.string.mousepad_default_single))
    val doubleTap = rememberStringPreference(prefs, doubleTapKey, context.getString(R.string.mousepad_default_double))
    val tripleTap = rememberStringPreference(prefs, tripleTapKey, context.getString(R.string.mousepad_default_triple))
    val sensitivity = rememberStringPreference(prefs, sensitivityKey, context.getString(R.string.mousepad_default_sensitivity))
    val acceleration = rememberStringPreference(prefs, accelerationKey, context.getString(R.string.mousepad_default_acceleration_profile))
    val scroll = rememberBooleanPreference(prefs, scrollKey, false)
    val scrollSensitivity = rememberIntPreference(prefs, scrollSensitivityKey, 100)
    val gyroEnabled = rememberBooleanPreference(prefs, gyroEnabledKey, false)
    val gyroSensitivity = rememberIntPreference(prefs, gyroSensitivityKey, 100)
    val mouseButtons = rememberBooleanPreference(prefs, mouseButtonsKey, true)
    val doubleTapDrag = rememberBooleanPreference(prefs, doubleTapDragKey, true)
    val keystrokesEnabled = rememberBooleanPreference(prefs, keystrokesEnabledKey, true)
    val safeText = rememberBooleanPreference(prefs, safeTextKey, true)
    val showKeyboard = rememberBooleanPreference(prefs, showKeyboardKey, false)
    val bigscreenBack = rememberBooleanPreference(prefs, bigscreenBackKey, true)
    val bigscreenHome = rememberBooleanPreference(prefs, bigscreenHomeKey, true)
    val bigscreenClose = rememberBooleanPreference(prefs, bigscreenCloseKey, true)
    val bigscreenHideInput = rememberBooleanPreference(prefs, bigscreenHideInputKey, false)

    val tapEntries = stringArrayResource(R.array.mousepad_tap_entries).toList()
    val tapValues = stringArrayResource(R.array.mousepad_tap_values).toList()
    val sensitivityEntries = stringArrayResource(R.array.mousepad_sensitivity_entries).toList()
    val sensitivityValues = stringArrayResource(R.array.mousepad_sensitivity_values).toList()
    val accelerationEntries = stringArrayResource(R.array.mousepad_acceleration_profile_entries).toList()
    val accelerationValues = stringArrayResource(R.array.mousepad_acceleration_profile_values).toList()

    var scrollSensitivityDraft by remember(scrollSensitivity) { mutableFloatStateOf(scrollSensitivity.toFloat()) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 120.dp)) {
        item {
            PreferenceCategory(title = stringResource(R.string.mousepad_taps_section))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TapChoiceCard(
                    fingers = stringResource(R.string.mousepad_tap_fingers_1),
                    entries = tapEntries,
                    values = tapValues,
                    value = singleTap,
                    onValueChange = { prefs.edit { putString(singleTapKey, it) } },
                    modifier = Modifier.weight(1f),
                )
                TapChoiceCard(
                    fingers = stringResource(R.string.mousepad_tap_fingers_2),
                    entries = tapEntries,
                    values = tapValues,
                    value = doubleTap,
                    onValueChange = { prefs.edit { putString(doubleTapKey, it) } },
                    modifier = Modifier.weight(1f),
                )
                TapChoiceCard(
                    fingers = stringResource(R.string.mousepad_tap_fingers_3),
                    entries = tapEntries,
                    values = tapValues,
                    value = tripleTap,
                    onValueChange = { prefs.edit { putString(tripleTapKey, it) } },
                    modifier = Modifier.weight(1f),
                )
            }

            PreferenceCategory(title = stringResource(R.string.mousepad_sensitivity_settings_title))
            KdeToggleGroup(
                options = sensitivityEntries,
                selectedIndex = sensitivityValues.indexOf(sensitivity),
                onSelect = { prefs.edit { putString(sensitivityKey, sensitivityValues[it]) } },
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            PreferenceCategory(title = stringResource(R.string.mousepad_acceleration_profile_settings_title))
            KdeToggleGroup(
                options = accelerationEntries,
                selectedIndex = accelerationValues.indexOf(acceleration),
                onSelect = { prefs.edit { putString(accelerationKey, accelerationValues[it]) } },
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            PreferenceCategory(title = stringResource(R.string.mousepad_scroll_sensitivity_title))
            KdeThickSlider(
                value = scrollSensitivityDraft,
                onValueChange = { scrollSensitivityDraft = it },
                onValueChangeFinished = { prefs.edit { putInt(scrollSensitivityKey, scrollSensitivityDraft.roundToInt()) } },
                valueRange = 0f..100f,
                icon = null,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            PreferenceCategory(title = stringResource(R.string.mousepad_more_section))
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.mousepad_scroll_direction_title),
                    checked = scroll,
                    onCheckedChange = { prefs.edit { putBoolean(scrollKey, it) } },
                )
                SwitchPreferenceRow(
                    title = stringResource(R.string.gyro_mouse_enabled_title),
                    summary = stringResource(R.string.gyro_mouse_enabled_summary),
                    checked = gyroEnabled,
                    onCheckedChange = { prefs.edit { putBoolean(gyroEnabledKey, it) } },
                )
                SwitchPreferenceRow(
                    title = stringResource(R.string.mousepad_mouse_buttons_title),
                    checked = mouseButtons,
                    onCheckedChange = { prefs.edit { putBoolean(mouseButtonsKey, it) } },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            KdeGroup {
                SwitchPreferenceRow(
                    title = "Drag and drop behavior",
                    summary = stringResource(
                        if (doubleTapDrag) R.string.double_tap_to_drag else R.string.hold_to_drag
                    ),
                    checked = doubleTapDrag,
                    onCheckedChange = { prefs.edit { putBoolean(doubleTapDragKey, it) } },
                )
                SliderPreferenceRow(
                    title = stringResource(R.string.gyro_mouse_sensitivity_title),
                    value = gyroSensitivity,
                    onValueChange = { prefs.edit { putInt(gyroSensitivityKey, it) } },
                )
            }
        }
        item {
            LongSummaryPreferenceCategory(
                title = stringResource(R.string.sendkeystrokes_pref_category_title),
                summary = stringResource(R.string.sendkeystrokes_pref_category_summary),
            )
        }
        item {
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.sendkeystrokes_pref_enabled),
                    summary = stringResource(R.string.sendkeystrokes_pref_enabled_summary),
                    checked = keystrokesEnabled,
                    onCheckedChange = { prefs.edit { putBoolean(keystrokesEnabledKey, it) } },
                )
                SwitchPreferenceRow(
                    title = stringResource(R.string.sendkeystrokes_safe_text_enabled),
                    summary = stringResource(R.string.sendkeystrokes_safe_text_enabled_summary),
                    checked = safeText,
                    onCheckedChange = { prefs.edit { putBoolean(safeTextKey, it) } },
                )
                SwitchPreferenceRow(
                    title = stringResource(R.string.mousepad_show_keyboard),
                    checked = showKeyboard,
                    onCheckedChange = { prefs.edit { putBoolean(showKeyboardKey, it) } },
                )

                if (plugin.device.deviceType == DeviceType.TV) {
                    PreferenceCategory(title = stringResource(R.string.pref_plugin_bigscreen))
                    SwitchPreferenceRow(
                        title = stringResource(R.string.bigscreen_show_back_title),
                        checked = bigscreenBack,
                        onCheckedChange = { prefs.edit { putBoolean(bigscreenBackKey, it) } },
                    )
                    SwitchPreferenceRow(
                        title = stringResource(R.string.bigscreen_show_home_title),
                        checked = bigscreenHome,
                        onCheckedChange = { prefs.edit { putBoolean(bigscreenHomeKey, it) } },
                    )
                    SwitchPreferenceRow(
                        title = stringResource(R.string.bigscreen_show_close_title),
                        checked = bigscreenClose,
                        onCheckedChange = { prefs.edit { putBoolean(bigscreenCloseKey, it) } },
                    )
                    SwitchPreferenceRow(
                        title = stringResource(R.string.bigscreen_hide_mouse_input),
                        checked = bigscreenHideInput,
                        onCheckedChange = { prefs.edit { putBoolean(bigscreenHideInputKey, it) } },
                    )
                }
            }
        }
    }
}

@Composable
fun MprisPluginSettingsScreen(plugin: Plugin, modifier: Modifier = Modifier.fillMaxSize()) {
    val context = LocalContext.current
    val prefs = plugin.preferences

    val timeKey = context.getString(R.string.mpris_time_key)
    val notificationKey = context.getString(R.string.mpris_notification_key)
    val keepWatchingKey = context.getString(R.string.mpris_keepwatching_key)
    val volumeControlKey = context.getString(R.string.pref_mpris_volume_control_key)

    val timeValue = rememberStringPreference(prefs, timeKey, context.getString(R.string.mpris_time_default))
    val notification = rememberBooleanPreference(prefs, notificationKey, true)
    val keepWatching = rememberBooleanPreference(prefs, keepWatchingKey, true)
    val volumeControl = rememberBooleanPreference(prefs, volumeControlKey, true)
    // Lyrics are one choice for the whole app, not per device
    val appPrefs = remember(context) { DefaultPreferences.get(context) }
    val lyrics = rememberBooleanPreference(appPrefs, LyricsConsent.KEY, false)
    val catalog = rememberBooleanPreference(appPrefs, CatalogStore.KEY, false)

    val timeEntries = stringArrayResource(R.array.mpris_time_entries).toList()
    val timeValues = stringArrayResource(R.array.mpris_time_entries_values).toList()

    LazyColumn(modifier = modifier, contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            KdeGroup {
                ListPreferenceRow(
                    title = stringResource(R.string.mpris_time_settings_title),
                    summary = stringResource(R.string.mpris_time_settings_summary),
                    entries = timeEntries,
                    values = timeValues,
                    value = timeValue,
                    onValueChange = { prefs.edit { putString(timeKey, it) } },
                )
                SwitchPreferenceRow(
                    title = stringResource(R.string.mpris_notification_settings_title),
                    summary = stringResource(R.string.mpris_notification_settings_summary),
                    checked = notification,
                    onCheckedChange = { prefs.edit { putBoolean(notificationKey, it) } },
                )
                SwitchPreferenceRow(
                    title = stringResource(R.string.mpris_keepwatching_settings_title),
                    summary = stringResource(R.string.mpris_keepwatching_settings_summary),
                    checked = keepWatching,
                    onCheckedChange = { prefs.edit { putBoolean(keepWatchingKey, it) } },
                )
                SwitchPreferenceRow(
                    title = stringResource(R.string.pref_mpris_volume_control_title),
                    summary = stringResource(R.string.pref_mpris_volume_control_summary),
                    checked = volumeControl,
                    onCheckedChange = { prefs.edit { putBoolean(volumeControlKey, it) } },
                )
                SwitchPreferenceRow(
                    title = stringResource(R.string.mpris_lyrics_settings_title),
                    summary = stringResource(R.string.mpris_lyrics_settings_summary),
                    checked = lyrics,
                    onCheckedChange = { LyricsConsent.set(appPrefs, it) },
                )
                if (catalogAvailable) {
                    SwitchPreferenceRow(
                        title = stringResource(R.string.mpris_catalog_settings_title),
                        summary = stringResource(R.string.mpris_catalog_settings_summary),
                        checked = catalog,
                        onCheckedChange = { CatalogStore.allow(context, it) },
                    )
                }
            }
        }
    }
}

@Composable
fun RunCommandPluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences
    val key = context.getString(R.string.set_runcommand_name_as_title)
    val nameAsTitle = rememberBooleanPreference(prefs, key, true)

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            LongSummaryPreferenceCategory(
                title = stringResource(R.string.runcommand_category_device_controls_title),
                summary = stringResource(R.string.runcommand_device_controls_summary),
            )
        }
        item {
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.runcommand_name_as_title_title),
                    summary = if (nameAsTitle) "Name -> title" else "Name -> subtitle",
                    checked = nameAsTitle,
                    onCheckedChange = { prefs.edit { putBoolean(key, it) } },
                )
            }
        }
    }
}

@Composable
fun SmsPluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences
    val groupKey = context.getString(R.string.set_group_message_as_mms)
    val longKey = context.getString(R.string.set_long_text_as_mms)
    val convertKey = context.getString(R.string.convert_to_mms_after)
    val group = rememberBooleanPreference(prefs, groupKey, true)
    val longText = rememberBooleanPreference(prefs, longKey, false)
    val convertAfter = rememberStringPreference(
        prefs,
        convertKey,
        context.getString(R.string.convert_to_mms_after_default),
    )
    val entries = stringArrayResource(R.array.convert_to_mms_after_entries).toList()
    val values = stringArrayResource(R.array.convert_to_mms_after_values).toList()

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            KdeGroup {
                SwitchPreferenceRow(
                    title = stringResource(R.string.set_group_message_as_mms_title),
                    checked = group,
                    onCheckedChange = { prefs.edit { putBoolean(groupKey, it) } },
                )
                SwitchPreferenceRow(
                    title = stringResource(R.string.set_long_text_as_mms_title),
                    checked = longText,
                    onCheckedChange = { prefs.edit { putBoolean(longKey, it) } },
                )
                ListPreferenceRow(
                    title = stringResource(R.string.convert_to_mms_after_title),
                    entries = entries,
                    values = values,
                    value = convertAfter,
                    onValueChange = { prefs.edit { putString(convertKey, it) } },
                )
            }
        }
    }
}

@Composable
fun TelephonyPluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences
    val key = "telephony_blocked_numbers"
    val value = rememberStringPreference(prefs, key, "")

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
        item {
            KdeGroup {
                org.kde.kdeconnect.ui.compose.preferences.EditTextPreferenceRow(
                    title = stringResource(R.string.telephony_pref_blocked_title),
                    value = value,
                    dialogMessage = stringResource(R.string.telephony_pref_blocked_dialog_desc),
                    singleLine = false,
                    onValueChange = { prefs.edit { putString(key, it) } },
                )
            }
        }
    }
}

/** One tap gesture: shows the chosen action and finger count; tapping it opens the choice list. */
@Composable
private fun TapChoiceCard(
    fingers: String,
    entries: List<String>,
    values: List<String>,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDialog by remember { mutableStateOf(false) }
    val selectedIndex = values.indexOf(value)
    val currentLabel = entries.getOrNull(selectedIndex) ?: value

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceBright)
            .clickable { showDialog = true }
            .padding(horizontal = 8.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = currentLabel,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = fingers,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(fingers) },
            text = {
                Column {
                    entries.forEachIndexed { index, entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    values.getOrNull(index)?.let(onValueChange)
                                    showDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = index == selectedIndex,
                                onClick = {
                                    values.getOrNull(index)?.let(onValueChange)
                                    showDialog = false
                                },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = entry)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

