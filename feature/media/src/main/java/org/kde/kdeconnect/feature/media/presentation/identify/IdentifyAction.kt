/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.identify

import org.kde.kdeconnect.feature.media.domain.model.CatalogResult

sealed interface IdentifyAction {
    data class ChangeName(val name: String) : IdentifyAction
    data class ToggleResult(val result: CatalogResult) : IdentifyAction
    data class ChooseSeason(val number: Int) : IdentifyAction
    data class ChooseEpisode(val number: Int) : IdentifyAction
    data object Confirm : IdentifyAction
    data class SetConsent(val isAllowed: Boolean) : IdentifyAction
}
