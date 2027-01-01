/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme

/**
 * Base class for screens whose whole UI is implemented with Jetpack Compose.
 * Applies edge-to-edge and wraps the content in [KdeTheme].
 */
abstract class ComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
    }

    protected fun setComposeContent(content: @Composable () -> Unit) {
        setContent {
            KdeTheme(this) {
                content()
            }
        }
    }
}
