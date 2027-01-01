/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.model

/** @param areEnabledByDefault whether they send their notifications unless they're turned off */
data class NotificationApps(val apps: List<NotificationApp>, val areEnabledByDefault: Boolean)
