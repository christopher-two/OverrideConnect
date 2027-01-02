/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.model

/** How to ask the user for a permission of the app. */
enum class PermissionRequest {
    AskForIt,

    /** Android no longer shows the question, so the user has to grant it in the settings. */
    OpenAppSettings,
}
