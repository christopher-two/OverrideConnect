/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device.plugin

import androidx.annotation.StringRes
import org.kde.kdeconnect.core.common.R

/**
 * UI-agnostic description of a dialog a plugin wants to show (for example to request permissions).
 * The Compose UI layer renders it and performs the requested actions.
 */
data class PluginDialogSpec(
    @StringRes val titleRes: Int? = null,
    val title: String? = null,
    @StringRes val messageRes: Int? = null,
    val message: String? = null,
    @StringRes val positiveButtonRes: Int? = R.string.ok,
    @StringRes val negativeButtonRes: Int? = R.string.cancel,
    val permissions: Array<String> = emptyArray(),
    val intentAction: String? = null,
    val intentUri: String? = null,
    val reloadPluginsOnResult: Boolean = false,
    val openPluginSettings: Boolean = false,
    val onPositive: (() -> Unit)? = null,
    val onDismiss: (() -> Unit)? = null,
)
