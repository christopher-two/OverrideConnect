/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.model

/** The notification that keeps the service running. */
enum class ServiceNotification {
    Shown,
    Hidden,

    /** It can't be avoided, but the user can silence it in the settings of Android. */
    ManagedBySystem,
}
