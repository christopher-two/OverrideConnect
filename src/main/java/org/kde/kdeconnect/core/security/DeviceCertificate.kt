/*
 * SPDX-FileCopyrightText: 2015 Vineet Garg <grg.vineet@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.security

import android.content.SharedPreferences
import android.util.Base64
import android.util.Log
import androidx.core.content.edit
import java.math.BigInteger
import java.security.cert.Certificate
import java.security.cert.X509Certificate
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.asn1.x500.X500NameBuilder
import org.bouncycastle.asn1.x500.style.BCStyle
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import org.kde.kdeconnect.core.device.LocalDeviceId
import org.kde.kdeconnect.core.device.TrustedDevices

/** The certificate that identifies this device to the others. */
class DeviceCertificate(
    private val preferences: SharedPreferences,
    private val deviceKeys: DeviceKeys,
    private val deviceId: LocalDeviceId,
    private val trustedDevices: TrustedDevices,
) {
    val certificate: Certificate by lazy { readStored()?.takeIf(::isUsable) ?: create() }

    /** To call before the remembered devices are loaded, as if it has to create another certificate it forgets them. */
    fun initialize() {
        Log.i(TAG, "Key algorithm: ${certificate.publicKey.algorithm}")
    }

    private fun readStored(): X509Certificate? {
        val encoded = preferences.getString(KEY_CERTIFICATE, null) ?: return null
        return try {
            CertificateReader.parse(Base64.decode(encoded, Base64.DEFAULT)) as X509Certificate
        } catch (e: Exception) {
            // Whatever is wrong with it, it's better to have another than not to start
            Log.e(TAG, "Exception reading own certificate", e)
            null
        }
    }

    private fun isUsable(stored: X509Certificate): Boolean {
        val now = Date()
        val problem = when {
            CertificateReader.getCommonName(stored) != deviceId.value -> "is from a different device id"
            stored.notAfter < now -> "expired: ${stored.notAfter}"
            stored.notBefore > now -> "is not effective yet: ${stored.notBefore}"
            else -> return true
        }
        Log.e(TAG, "The stored certificate $problem")
        return false
    }

    /** The devices that were paired trust the previous one, so they have to be paired again. */
    private fun create(): Certificate {
        Log.i(TAG, "Generating a certificate")
        val bytes = withEnglishLocale(::generate)
        preferences.edit { putString(KEY_CERTIFICATE, Base64.encodeToString(bytes, Base64.DEFAULT)) }
        trustedDevices.removeAll()
        return CertificateReader.parse(bytes)
    }

    private fun generate(): ByteArray {
        val (publicKey, privateKey) = deviceKeys.keyPair.run { public to private }
        val name = createName()
        val today = LocalDate.now()
        val builder = JcaX509v3CertificateBuilder(
            name,
            BigInteger.ONE,
            today.minusYears(1).toDate(),
            today.plusYears(VALID_YEARS).toDate(),
            name,
            publicKey,
        )
        val signatureAlgorithm = if (privateKey.algorithm == "RSA") "SHA512withRSA" else "SHA512withECDSA"
        return builder.build(JcaContentSignerBuilder(signatureAlgorithm).build(privateKey)).encoded
    }

    private fun createName(): X500Name = X500NameBuilder(BCStyle.INSTANCE)
        .addRDN(BCStyle.CN, deviceId.value)
        .addRDN(BCStyle.OU, "Override Connect")
        .addRDN(BCStyle.O, "Override")
        .build()

    private fun LocalDate.toDate(): Date = Date.from(atStartOfDay(ZoneId.systemDefault()).toInstant())

    /** Dates are written wrong with some languages: https://issuetracker.google.com/issues/37095309 */
    private fun <T> withEnglishLocale(block: () -> T): T {
        val initialLocale = Locale.getDefault()
        Locale.setDefault(Locale.ENGLISH)
        try {
            return block()
        } finally {
            Locale.setDefault(initialLocale)
        }
    }

    private companion object {
        const val TAG = "KDE/DeviceCertificate"
        const val KEY_CERTIFICATE = "certificate"
        const val VALID_YEARS = 10L
    }
}
