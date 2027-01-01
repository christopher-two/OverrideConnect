/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

/**
 * Represent an ID used to uniquely identify a message thread
 */
@JvmInline
value class ThreadID(val threadID: Long) {
    override fun toString(): String = threadID.toString()

    companion object {
        /**
         * Define a value against which we can compare others, which should never be returned from
         * a valid thread.
         */
        val invalidThreadId = ThreadID(-1)
    }
}
