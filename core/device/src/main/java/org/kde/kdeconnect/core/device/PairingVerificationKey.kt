/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import java.security.MessageDigest
import java.security.cert.Certificate
import org.bouncycastle.util.Arrays

/** The code that both devices show while pairing, so that the user can check that there is nobody in between. */
object PairingVerificationKey {
    private const val LENGTH = 8

    fun create(certificateA: Certificate, certificateB: Certificate, timestamp: Long): String =
        humanReadableHash(joinKeys(certificateA, certificateB) + timestamp.toString().toByteArray())

    /** For the devices with version 7 of the protocol, which don't tell when they asked. */
    fun createV7(certificateA: Certificate, certificateB: Certificate): String =
        humanReadableHash(joinKeys(certificateA, certificateB))

    // In a deterministic order, so that the result is the same on both devices
    private fun joinKeys(certificateA: Certificate, certificateB: Certificate): ByteArray {
        val a = certificateA.publicKey.encoded
        val b = certificateB.publicKey.encoded
        return if (Arrays.compareUnsigned(a, b) < 0) b + a else a + b
    }

    private fun humanReadableHash(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
            .take(LENGTH)
            .uppercase()
}
