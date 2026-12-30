/*
 * SPDX-FileCopyrightText: 2019 Juan David Vega <jdvr.93@hotmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui

import android.os.Bundle
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.ui.compose.screen.trustednetworks.TrustedNetworksScreen

class TrustedNetworksActivity : ComposeActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setComposeContent {
            TrustedNetworksScreen(
                onNavigateUp = { onBackPressedDispatcher.onBackPressed() }
            )
        }
    }
}
