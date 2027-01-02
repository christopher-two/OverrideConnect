/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.data.repository

import org.kde.kdeconnect.feature.about.domain.model.Contributor
import org.kde.kdeconnect.feature.about.domain.model.ContributorRole

internal val MAIN_DEVELOPERS = listOf(
    Contributor("Christopher Alejandro Maldonado Chavez", ContributorRole.Developer),
    Contributor("Override", ContributorRole.DevelopmentCompany),
)

// Have you made some contributions and think your name should be here? Open a MR to add yourself to the list :)
internal val AUTHORS = listOf(
    Contributor("Albert Vaca Cintora", ContributorRole.MaintainerAndDeveloper, "albertvaka+kde@gmail.com"),
    Contributor("Aleix Pol", ContributorRole.Developer, "aleixpol@kde.org"),
    Contributor("Inoki Shaw", ContributorRole.AppleSupport, "veyx.shaw@gmail.com"),
    Contributor("Matthijs Tijink", ContributorRole.Developer, "matthijstijink@gmail.com"),
    Contributor("Nicolas Fella", ContributorRole.Developer, "nicolas.fella@gmx.de"),
    Contributor("Philip Cohn-Cort", ContributorRole.Developer, "cliabhach@gmail.com"),
    Contributor("Piyush Aggarwal", ContributorRole.Developer, "piyushaggarwal002@gmail.com"),
    Contributor("Simon Redman", ContributorRole.Developer, "simon@ergotech.com"),
    Contributor("Erik Duisters", ContributorRole.Developer, "e.duisters1@gmail.com"),
    Contributor("Isira Seneviratne", ContributorRole.Developer, "isirasen96@gmail.com"),
    Contributor("Vineet Garg", ContributorRole.Developer, "grg.vineet@gmail.com"),
    Contributor("Anjani Kumar", ContributorRole.BugFixes, "anjanik012@gmail.com"),
    Contributor("Samoilenko Yuri", ContributorRole.SamoilenkoYuri, "kinnalru@gmail.com"),
    Contributor("Aniket Kumar", ContributorRole.AniketKumar, "anikketkumar786@gmail.com"),
    Contributor("Àlex Fiestas", ContributorRole.AlexFiestas, "afiestas@kde.org"),
    Contributor("Daniel Tang", ContributorRole.BugFixes, "danielzgtg.opensource@gmail.com"),
    Contributor("Maxim Leshchenko", ContributorRole.MaximLeshchenko, "cnmaks90@gmail.com"),
    Contributor("Holger Kaelberer", ContributorRole.HolgerKaelberer, "holger.k@elberer.de"),
    Contributor("Saikrishna Arcot", ContributorRole.SaikrishnaArcot, "saiarcot895@gmail.com"),
    Contributor("ShellWen Chen", ContributorRole.ShellWenChen, "me@shellwen.com"),
)
