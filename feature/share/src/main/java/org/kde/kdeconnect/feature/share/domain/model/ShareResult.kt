/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.domain.model

enum class ShareResult {
    Sent,
    /** It will be delivered when the device is back. */
    SavedForLater,
    NotReachable,
    UnknownDevice,
    PluginDisabled,
}
