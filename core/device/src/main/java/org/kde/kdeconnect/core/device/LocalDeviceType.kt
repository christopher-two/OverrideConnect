/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.content.res.Configuration
import android.content.res.Resources
import org.kde.kdeconnect.core.protocol.DeviceType

/** What kind of device the app is running on. */
class LocalDeviceType {

    val isTablet: Boolean by lazy {
        val size = Resources.getSystem().configuration.screenLayout and Configuration.SCREENLAYOUT_SIZE_MASK
        // This assumes that the values for the screen sizes are consecutive, so XXLARGE > XLARGE > LARGE
        size >= Configuration.SCREENLAYOUT_SIZE_LARGE
    }

    val isTv: Boolean by lazy {
        val mode = Resources.getSystem().configuration.uiMode and Configuration.UI_MODE_TYPE_MASK
        mode == Configuration.UI_MODE_TYPE_TELEVISION
    }

    val type: DeviceType
        get() = when {
            isTv -> DeviceType.TV
            isTablet -> DeviceType.TABLET
            else -> DeviceType.PHONE
        }
}
