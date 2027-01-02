/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 * SPDX-FileCopyrightText: 2018 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.contacts

import android.provider.ContactsContract

/**
 * Essentially a typedef of the type used for a unique identifier.
 *
 * @param contactLookupKey the lookup key of the contact.
 * We use the LOOKUP_KEY column of the Contacts table as a unique ID, since that's what it's.
 */
class ContactId(val contactLookupKey: String) {
    override fun toString(): String = this.contactLookupKey

    override fun hashCode(): Int = contactLookupKey.hashCode()

    override fun equals(other: Any?): Boolean {
        if (other is ContactId) {
            return contactLookupKey == other.contactLookupKey
        }
        return contactLookupKey == other
    }

    companion object {
        /**
         * Which Contacts column this ContactId is pulled from
         */
        const val COLUMN: String = ContactsContract.Contacts.LOOKUP_KEY
    }
}
