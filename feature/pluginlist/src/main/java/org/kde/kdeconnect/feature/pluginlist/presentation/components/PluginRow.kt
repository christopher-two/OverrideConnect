/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.components.KdeSwitch
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceRow
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.core.ui.components.pluginIcon
import org.kde.kdeconnect.feature.pluginlist.R
import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginSummary

@Composable
internal fun PluginRow(
    plugin: PluginSummary,
    onClick: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth()) {
        PreferenceRow(
            title = plugin.name,
            summary = shortDescriptionOf(plugin.key)?.let { stringResource(it) } ?: plugin.description,
            icon = pluginIcon(plugin.key),
            onClick = onClick,
            trailing = {
                KdeSwitch(checked = plugin.isEnabled, onCheckedChange = onEnabledChange)
            },
        )
    }
}

/** The descriptions of some plugins are too long for a row. */
@StringRes
private fun shortDescriptionOf(pluginKey: String): Int? = when (pluginKey) {
    PluginKeys.MOUSEPAD -> R.string.plugin_sub_mousepad
    PluginKeys.MPRIS -> R.string.plugin_sub_mpris
    PluginKeys.NOTIFICATIONS -> R.string.plugin_sub_notifications
    PluginKeys.SHARE -> R.string.plugin_sub_share
    PluginKeys.FIND_MY_PHONE -> R.string.plugin_sub_findmyphone
    PluginKeys.SFTP -> R.string.plugin_sub_sftp
    else -> null
}

@KdePortraitThemePreviews
@Composable
private fun PluginRowPreview() {
    KdeTheme {
        PluginRow(
            plugin = PluginSummary(
                key = PluginKeys.MOUSEPAD,
                name = "Remote input",
                description = "",
                isEnabled = true,
                canOpenSettings = true,
            ),
            onClick = {},
            onEnabledChange = {},
        )
    }
}
