/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.net.Uri
import androidx.core.net.toUri

/** The addresses of the messages in the phone that Android doesn't give a name to. */
internal object MessagesUri {
    // The constant Telephony.Mms.Part.CONTENT_URI was added in API 29
    val mmsParts: Uri = "content://mms/part/".toUri()

    val conversations: Uri = "content://mms-sms/conversations?simple=true".toUri()
}
