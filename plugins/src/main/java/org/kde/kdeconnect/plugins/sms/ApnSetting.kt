/*
 * SPDX-FileCopyrightText: 2019 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

/**
 * Light copy of https://developer.android.com/reference/android/telephony/data/ApnSetting so
 * that we can support older API versions. Delete this when API 28 becomes our supported version.
 */
internal class ApnSetting(
    val mmsc: String,
    val mmsProxyAddress: String?,
    val mmsProxyPort: Int,
)
