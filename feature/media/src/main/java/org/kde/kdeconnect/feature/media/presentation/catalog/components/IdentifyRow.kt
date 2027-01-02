/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogAction

/** Nothing is known about what is playing, but the user can say it. */
@Composable
internal fun IdentifyRow(onCatalogAction: (CatalogAction) -> Unit) =
    CorrectionRow(stringResource(R.string.mpris_catalog_identify), onCatalogAction, hasSource = false)
