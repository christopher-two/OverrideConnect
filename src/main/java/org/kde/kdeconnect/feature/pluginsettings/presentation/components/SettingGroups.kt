/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.components.KdeGroup
import org.kde.kdeconnect.core.designsystem.components.preferences.LongSummaryPreferenceCategory
import org.kde.kdeconnect.core.designsystem.components.preferences.PreferenceCategory
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.navigation.routes.titleRes
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingValues
import org.kde.kdeconnect.feature.pluginsettings.presentation.model.SettingGroup

/** Shows the settings of [groups] that are in [values]. */
@Composable
internal fun SettingGroups(
    groups: List<SettingGroup>,
    values: SettingValues,
    onChange: (SettingChange) -> Unit,
) {
    groups.forEachIndexed { index, group ->
        if (group.rows.none { it.isIn(values) }) return@forEachIndexed
        when {
            group.titleRes == null -> if (index > 0) Spacer(modifier = Modifier.height(SpacingTokens.sm))
            group.summaryRes == null -> PreferenceCategory(title = stringResource(group.titleRes))
            else -> LongSummaryPreferenceCategory(
                title = stringResource(group.titleRes),
                summary = stringResource(group.summaryRes),
            )
        }
        KdeGroup {
            SettingRows(rows = group.rows, values = values, onChange = onChange)
        }
    }
}
