/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.about.components

import androidx.annotation.StringRes
import org.kde.kdeconnect.feature.about.R
import org.kde.kdeconnect.feature.about.domain.model.ContributorRole

@get:StringRes
internal val ContributorRole.nameRes: Int
    get() = when (this) {
        ContributorRole.Developer -> R.string.developer
        ContributorRole.DevelopmentCompany -> R.string.development_company
        ContributorRole.MaintainerAndDeveloper -> R.string.maintainer_and_developer
        ContributorRole.AppleSupport -> R.string.apple_support
        ContributorRole.BugFixes -> R.string.bug_fixes_and_general_improvements
        ContributorRole.SamoilenkoYuri -> R.string.samoilenko_yuri_task
        ContributorRole.AniketKumar -> R.string.aniket_kumar_task
        ContributorRole.AlexFiestas -> R.string.alex_fiestas_task
        ContributorRole.MaximLeshchenko -> R.string.maxim_leshchenko_task
        ContributorRole.HolgerKaelberer -> R.string.holger_kaelberer_task
        ContributorRole.SaikrishnaArcot -> R.string.saikrishna_arcot_task
        ContributorRole.ShellWenChen -> R.string.shellwen_chen_task
    }
