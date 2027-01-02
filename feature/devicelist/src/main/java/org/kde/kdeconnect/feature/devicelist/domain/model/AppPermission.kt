/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.model

/** A permission that the app itself needs, and not one of its plugins. */
enum class AppPermission(val androidName: String) {
    LocalNetwork("android.permission.ACCESS_LOCAL_NETWORK"),
    Notifications("android.permission.POST_NOTIFICATIONS"),
}
