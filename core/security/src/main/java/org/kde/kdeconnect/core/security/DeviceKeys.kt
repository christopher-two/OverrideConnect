/*
 * SPDX-FileCopyrightText: 2015 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.security

import android.content.SharedPreferences
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.spec.ECGenParameterSpec
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec

/** The keys of this device, which are created the first time and never change. */
class DeviceKeys(private val preferences: SharedPreferences) {

    val keyPair: KeyPair by lazy { if (areStored()) read() else create() }

    private fun areStored(): Boolean = preferences.contains(KEY_PUBLIC) && preferences.contains(KEY_PRIVATE)

    private fun read(): KeyPair {
        // The first versions used RSA, and didn't store the algorithm
        val algorithm = preferences.getString(KEY_ALGORITHM, null) ?: KeyProperties.KEY_ALGORITHM_RSA
        val factory = KeyFactory.getInstance(algorithm)
        return KeyPair(
            factory.generatePublic(X509EncodedKeySpec(readBytes(KEY_PUBLIC))),
            factory.generatePrivate(PKCS8EncodedKeySpec(readBytes(KEY_PRIVATE))),
        )
    }

    private fun readBytes(key: String): ByteArray = Base64.decode(preferences.getString(key, ""), Base64.DEFAULT)

    private fun create(): KeyPair {
        val algorithm = KeyProperties.KEY_ALGORITHM_EC
        val generator = KeyPairGenerator.getInstance(algorithm)
        generator.initialize(ECGenParameterSpec(CURVE))
        val keyPair = generator.generateKeyPair()
        preferences.edit {
            putString(KEY_PUBLIC, Base64.encodeToString(keyPair.public.encoded, Base64.DEFAULT))
            putString(KEY_PRIVATE, Base64.encodeToString(keyPair.private.encoded, Base64.DEFAULT))
            putString(KEY_ALGORITHM, algorithm)
        }
        return keyPair
    }

    private companion object {
        const val KEY_PUBLIC = "publicKey"
        const val KEY_PRIVATE = "privateKey"
        const val KEY_ALGORITHM = "keyAlgorithm"
        const val CURVE = "secp384r1"
    }
}
