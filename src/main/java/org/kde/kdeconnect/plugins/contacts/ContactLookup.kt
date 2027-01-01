/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 * SPDX-FileCopyrightText: 2018 Simon Redman <simon@ergotech.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.contacts

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract.PhoneLookup
import android.util.Base64
import android.util.Base64OutputStream
import android.util.Log
import androidx.core.net.toUri
import java.io.ByteArrayOutputStream

/** Finds who a phone number belongs to. */
object ContactLookup {
    private const val TAG: String = "ContactLookup"

    /**
     * Lookup the name and photoID of a contact given a phone number.
     *
     * Only the first match is returned.
     *
     * @param context the context running the request.
     * @param number the phone number to lookup.
     *
     * @return a map containing the `name` and `photoID` of the contact, or an empty map if the contact could not be found.
     */
    fun phoneNumberLookup(
        context: Context,
        number: String
    ): PhoneNumberLookupResult {
        val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
        val columns = arrayOf(
            PhoneLookup.DISPLAY_NAME,
            PhoneLookup.PHOTO_URI,
        )
        try {
            context.contentResolver.query(uri, columns, null, null, null).use { cursor ->
                // Take the first match only
                if (cursor != null && cursor.moveToFirst()) {
                    val name = cursor.getColumnIndex(PhoneLookup.DISPLAY_NAME).takeIf { it != -1 }?.let {
                        cursor.getString(it)
                    }
                    val photoId = cursor.getColumnIndex(PhoneLookup.PHOTO_URI).takeIf { it != -1 }?.let {
                        cursor.getString(it)
                    }
                    return PhoneNumberLookupResult(name, photoId)
                }
            }
        } catch (e: Exception) {
            // Without the permission, or with a provider that fails, the number is shown without a name
            Log.w(TAG, "Could not look up who a number belongs to", e)
        }
        return PhoneNumberLookupResult()
    }

    /**
     * Get the base64 encoded photo for a contact.
     *
     * @param context the context running the request.
     * @param photoId the photoId of the contact.
     *
     * @return the base64 encoded photo, or null if the photo could not be encoded.
     */
    fun photoId64Encoded(
        context: Context,
        photoId: String
    ): String? {
        val photoUri = photoId.toUri()
        val encodedPhoto = ByteArrayOutputStream()
        return try {
            context.contentResolver.openInputStream(photoUri)!!.use { input ->
                Base64OutputStream(encodedPhoto, Base64.DEFAULT).use { output ->
                    input.copyTo(output, 1024)
                }
            }
            encodedPhoto.toString()
        } catch (ex: Exception) {
            Log.e(TAG, "Error encoding photo", ex)
            null
        }
    }
}
