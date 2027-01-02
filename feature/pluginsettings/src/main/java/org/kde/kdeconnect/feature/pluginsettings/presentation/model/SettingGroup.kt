/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.model

import androidx.annotation.StringRes

/** Rows that go together, maybe under a title. */
internal data class SettingGroup(
    val rows: List<SettingRow>,
    @param:StringRes val titleRes: Int? = null,
    @param:StringRes val summaryRes: Int? = null,
)
