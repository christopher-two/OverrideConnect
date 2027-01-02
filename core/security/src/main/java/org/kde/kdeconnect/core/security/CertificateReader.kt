/*
 * SPDX-FileCopyrightText: 2015 Vineet Garg <grg.vineet@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.security

import java.io.ByteArrayInputStream
import java.security.MessageDigest
import java.security.cert.Certificate
import java.security.cert.CertificateException
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.asn1.x500.style.BCStyle
import org.bouncycastle.asn1.x500.style.IETFUtils

/** Understands the certificates, both the one of this device and those of the others. */
object CertificateReader {

    @Throws(CertificateException::class)
    fun parse(bytes: ByteArray): Certificate =
        CertificateFactory.getInstance("X.509").generateCertificate(ByteArrayInputStream(bytes))

    /** For the user to compare it with the one that the other device shows. */
    fun getFingerprint(certificate: Certificate): String =
        MessageDigest.getInstance("SHA-256").digest(certificate.encoded).joinToString("") { "%02x:".format(it) }

    /** The id of the device that it belongs to. */
    fun getCommonName(certificate: X509Certificate): String {
        val commonName = X500Name(certificate.subjectX500Principal.name).getRDNs(BCStyle.CN).first()
        return IETFUtils.valueToString(commonName.first.value)
    }
}
