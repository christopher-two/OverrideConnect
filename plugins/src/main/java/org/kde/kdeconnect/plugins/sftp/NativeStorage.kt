/*
 * SPDX-FileCopyrightText: 2014 Samoilenko Yuri <kinnalru@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast

/** Whether the files of the phone can be shared as they are, instead of through the file picker of Android. */
internal object NativeStorage {
    @get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.R)
    val isSupported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
}
