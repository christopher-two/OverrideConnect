/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.domain.model

enum class SetAnyNetworkTrustedResult {
    Saved,

    /** Networks can't be told apart without the location permission, so nothing was saved. */
    LocationPermissionRequired,
}
