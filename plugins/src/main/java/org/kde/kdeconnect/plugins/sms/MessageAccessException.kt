/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.net.Uri

/**
 * Indicate that some error has occurred while reading a message.
 * More useful for logging than catching and handling
 */
class MessageAccessException(uri: Uri, availableColumns: List<String>, cause: Throwable) : RuntimeException(
    "Error getting messages from $uri. Available columns were: $availableColumns",
    cause,
)
