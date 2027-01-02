/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import org.kde.kdeconnect.core.device.PairState

internal class PairStatePreviewProvider : PreviewParameterProvider<PairState> {
    override val values: Sequence<PairState> =
        sequenceOf(PairState.NotPaired, PairState.Requested, PairState.RequestedByPeer)
}
