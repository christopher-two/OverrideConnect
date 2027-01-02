/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.model

import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NumberSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting

/** How a setting is shown in a list. */
internal sealed interface SettingRow {

    /** @param summaryWhenOffRes what it says while it's off, if it isn't the same */
    data class Switch(
        val setting: SwitchSetting,
        @param:StringRes val titleRes: Int,
        @param:StringRes val summaryRes: Int? = null,
        @param:StringRes val summaryWhenOffRes: Int? = summaryRes,
        val icon: ImageVector? = null,
    ) : SettingRow

    data class Slider(
        val setting: NumberSetting,
        @param:StringRes val titleRes: Int,
    ) : SettingRow

    /** One of [entriesRes], kept as what is at the same place of [valuesRes]. Without a summary, it shows the chosen one. */
    data class Choice(
        val setting: TextSetting,
        @param:StringRes val titleRes: Int,
        @param:ArrayRes val entriesRes: Int,
        @param:ArrayRes val valuesRes: Int,
        @param:StringRes val summaryRes: Int? = null,
    ) : SettingRow

    data class Typed(
        val setting: TextSetting,
        @param:StringRes val titleRes: Int,
        @param:StringRes val messageRes: Int,
    ) : SettingRow
}
