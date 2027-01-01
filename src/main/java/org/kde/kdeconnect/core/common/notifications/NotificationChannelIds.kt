/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.common.notifications


object NotificationChannelIds {
    const val PERSISTENT: String = "persistent"
    const val DEFAULT: String = "default"
    const val MEDIA_CONTROL: String = "media_control"

    const val FILETRANSFER_DOWNLOAD: String = "filetransfer"
    const val FILETRANSFER_UPLOAD: String = "filetransfer_upload"
    const val FILETRANSFER_ERROR: String = "filetransfer_error"
    const val FILETRANSFER_COMPLETE: String = "filetransfer_complete"

    const val RECEIVENOTIFICATION: String = "receive"
    const val HIGHPRIORITY: String = "highpriority"
    const val CONTINUEWATCHING: String = "continuewatching"
}
