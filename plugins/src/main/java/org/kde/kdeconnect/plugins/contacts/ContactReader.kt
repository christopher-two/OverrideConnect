/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 * SPDX-FileCopyrightText: 2018 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.contacts

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import android.util.Log

/** Reads the contacts of the phone as vCards. */
object ContactReader {
    /**
     * The tag used for logging.
     */
    private const val TAG: String = "ContactReader"

    /**
     * Get VCards using serial database lookups. This is tragically slow, so call only when needed.
     *
     * There is a faster API specified using ContactsContract.Contacts.CONTENT_MULTI_VCARD_URI,
     * but there does not seem to be a way to figure out which ID resulted in which VCard using that API.
     *
     * @param context [android.content.Context] running the request.
     * @param ids collection of uIDs to look up.
     * @return lazy sequence of uIDs paired with the corresponding VCard. Each VCard is only read
     * when the sequence reaches it, so callers that consume it one by one never hold every VCard in memory.
     */
    private fun getVCardsSlow(context: Context, ids: Collection<ContactId>): Sequence<Pair<ContactId, VCardBuilder>> {
        return ids.asSequence().mapNotNull { id ->
            val lookupKey = id.toString()
            val vcardURI =
                Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_VCARD_URI, lookupKey)

            try {
                context.contentResolver.openInputStream(vcardURI).use { input ->
                    if (input == null) {
                        Log.w("Contacts", "ContentResolver did not give us a stream for the VCard for ContactId $id")
                        return@mapNotNull null
                    }
                    val vcard = StringBuilder()
                    input.reader().use { reader ->
                        val buffer = CharArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val read = reader.read(buffer)
                            if (read < 0) break
                            vcard.appendRange(buffer, 0, read)
                        }
                    }
                    id to VCardBuilder(vcard)
                }
            } catch (e: Exception) {
                Log.e("Contacts", "Exception while fetching vcards", e)
                null
            }
        }
    }

    /**
     * Get the VCard for every specified raw contact ID.
     *
     * @param context [android.content.Context] running the request.
     * @param ids collection of raw contact IDs to look up.
     * @return lazy sequence of raw contact IDs paired with the corresponding VCard.
     */
    fun getVCardsForContactIDs(context: Context, ids: Collection<ContactId>): Sequence<Pair<ContactId, VCardBuilder>> {
        return getVCardsSlow(context, ids)
    }

    /**
     * Get the last-modified timestamp for every contact in the database.
     *
     * @param context [android.content.Context] running the request.
     * @return map of contact ContactId to last-modified timestamp.
     */
    fun getAllContactTimestamps(context: Context): Map<ContactId, Long> {
        val projection = arrayOf(ContactId.COLUMN, ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP)
        val toReturn = HashMap<ContactId, Long>()
        context.contentResolver.query(ContactsContract.Contacts.CONTENT_URI, projection, null, null, null)?.use { cursor ->
            val uIDIndex = cursor.getColumnIndexOrThrow(ContactId.COLUMN)
            val timestampIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP)
            while (cursor.moveToNext()) {
                val lookupKey: String? = cursor.getString(uIDIndex)
                if (lookupKey == null) {
                    Log.w(TAG, "Got a contact without a lookup key, skipping it")
                    continue
                }
                val timestamp = if (cursor.isNull(timestampIndex)) 0L else cursor.getLong(timestampIndex)
                toReturn[ContactId(lookupKey)] = timestamp
            }
        }
        return toReturn
    }

}
