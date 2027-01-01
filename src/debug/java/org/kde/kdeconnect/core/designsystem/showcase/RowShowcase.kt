/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.showcase

import androidx.compose.runtime.Composable
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceRow
import org.kde.kdeconnect.core.designsystem.components.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme

@Composable
fun RowShowcase() {
    ShowcaseSection("Rows") {
        KdeGroup {
            PreferenceRow(
                title = "Opens another screen",
                summary = "With a summary",
                icon = AppIcons.Settings,
                onClick = {},
            )
            PreferenceRow(
                title = "A title so long that it does not fit in one line on a phone held upright",
                summary = "And a summary that also needs more than one line, as happens in some translations",
                icon = AppIcons.Info,
                onClick = {},
            )
            PreferenceRow(
                title = "Disabled",
                summary = "Can't be pressed",
                enabled = false,
                icon = AppIcons.Lock,
                onClick = {},
            )
            PreferenceRow(title = "Only information", summary = "No action")
            SwitchPreferenceRow(title = "On", checked = true, onCheckedChange = {})
            SwitchPreferenceRow(title = "Off", checked = false, onCheckedChange = {})
        }
    }
}

@KdeThemePreviews
@Composable
private fun RowShowcasePreview() {
    KdeTheme { RowShowcase() }
}
