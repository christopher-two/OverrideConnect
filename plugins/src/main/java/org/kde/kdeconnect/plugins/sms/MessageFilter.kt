/*
 * SPDX-FileCopyrightText: 2021 Simon Redman <simon@ergotech.com>
 * SPDX-FileCopyrightText: 2020 Aniket Kumar <anikketkumar786@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

/** The conditions that the messages of a query have to meet, all of them. */
internal class MessageFilter {
    private val conditions = mutableListOf<String>()
    private val values = mutableListOf<String>()

    val selection: String
        get() = conditions.joinToString(" AND ")

    val arguments: Array<String>
        get() = values.toTypedArray()

    /** [condition] has a "?" in the place of [value]. */
    fun and(condition: String, value: Long): MessageFilter = apply {
        conditions += condition
        values += value.toString()
    }
}
