/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.about

import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import org.kde.kdeconnect.ui.about.AboutKDEActivity
import org.kde.kdeconnect.ui.about.EasterEggActivity
import org.kde.kdeconnect.ui.about.LicensesActivity
import org.kde.kdeconnect.ui.about.applicationAboutData
import org.kde.kdeconnect.ui.compose.KdeTopAppBar
import org.kde.kdeconnect_tp.R

@Composable
fun AboutRoute(onOpenDrawer: () -> Unit) {
    val context = LocalContext.current
    val aboutData = applicationAboutData

    fun openUrl(url: String?) {
        url?.let { context.startActivity(Intent(Intent.ACTION_VIEW, it.toUri())) }
    }

    Scaffold(
        topBar = {
            KdeTopAppBar(
                title = stringResource(R.string.about),
                navIcon = Icons.Default.Menu,
                navIconDescription = stringResource(R.string.open),
                navIconOnClick = onOpenDrawer,
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AboutScreen(
                aboutData = aboutData,
                onEasterEggTriggered = {
                    context.startActivity(Intent(context, EasterEggActivity::class.java))
                },
                onReportBugClicked = { openUrl(aboutData.bugURL) },
                onDonateClicked = { openUrl(aboutData.donateURL) },
                onSourceCodeClicked = { openUrl(aboutData.sourceCodeURL) },
                onLicensesClicked = {
                    context.startActivity(Intent(context, LicensesActivity::class.java))
                },
                onAboutKdeClicked = {
                    context.startActivity(Intent(context, AboutKDEActivity::class.java))
                },
                onWebsiteClicked = { openUrl(aboutData.websiteURL) },
            )
        }
    }
}
