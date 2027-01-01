/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 * SPDX-FileCopyrightText: 2018 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.contacts


/**
 * This is a cheap ripoff of com.android.vcard.VCardBuilder.
 *
 * Maybe in the future that library will be made public and we can switch to using that!
 *
 * The main similarity is the usage of .toString() to produce the finalized VCard and the
 * usage of .appendLine(String, String) to add stuff to the vcard.
 *
 * @param vcardBody the vcard to build upon. It is taken over (and modified) rather than copied,
 * so the caller must not use it afterwards.
 */
class VCardBuilder internal constructor(private val vcardBody: StringBuilder) {
    init {
        // Remove the end tag in place. We will add it back on in .toString()
        // Throws if VCARD_END is missing, so a malformed vcard fails closed rather than being silently accepted.
        val endIndex = vcardBody.indexOf(VCARD_END)
        require(endIndex >= 0) { "VCard is missing $VCARD_END" }
        vcardBody.setLength(endIndex)
    }

    /**
     * Appends one line with a given property name and value.
     *
     * Please note that this method does not check the validity of the property name and value.
     * So, you need to make sure that the property name and value are valid.
     *
     * @param propertyName the name of the property to append.
     * @param rawValue the value of the property to append.
     */
    fun appendLine(propertyName: String, rawValue: String) {
        vcardBody.append(propertyName)
            .append(VCARD_DATA_SEPARATOR)
            .append(rawValue)
            .append("\n")
    }

    /**
     * Converts the VCard to standard VCard format.
     *
     * Please note that this method does not check the validity of the VCard.
     * So, you need to make sure that the VCard is valid.
     *
     * @return the VCard in standard VCard format.
     */
    override fun toString(): String {
        // Temporarily append the end tag so the final String is produced with a single copy,
        // instead of copying the body and then copying it again to concatenate VCARD_END.
        val bodyLength = vcardBody.length
        vcardBody.append(VCARD_END)
        return vcardBody.toString().also { vcardBody.setLength(bodyLength) }
    }

    companion object {
        const val VCARD_END: String = "END:VCARD" // Written to terminate the vcard
        const val VCARD_DATA_SEPARATOR: String = ":"
    }
}
