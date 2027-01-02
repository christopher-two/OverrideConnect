/*
 * SPDX-FileCopyrightText: 2014 Samoilenko Yuri <kinnalru@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import android.os.Build
import org.apache.sshd.common.util.io.PathUtils
import org.apache.sshd.common.util.security.SecurityUtils.SECURITY_PROVIDER_REGISTRARS
import org.slf4j.impl.HandroidLoggerAdapter
import java.nio.file.Path

/** What the library of the server needs to work on Android. */
internal object SshdEnvironment {

    /** Has to be called before using the library. */
    fun prepare() {
        System.setProperty(SECURITY_PROVIDER_REGISTRARS, "") // disable BouncyCastle
        System.setProperty(
            "org.apache.sshd.common.io.IoServiceFactoryFactory",
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                // Use MINA instead NIO2 due to compatibility issues
                // Android 7.1 (API 25) and below have issues with NIO2
                // When we require API 26, we can remove this and the Mina dependency.
                "org.apache.sshd.mina.MinaServiceFactoryFactory"
            } else {
                "org.apache.sshd.common.io.nio2.Nio2ServiceFactoryFactory"
            },
        )
        // Remove it when SSHD Core is fixed.
        // Android has no user home folder, so we need to set it to something.
        // `System.getProperty("user.home")` is not available on Android,
        // but it exists in SSHD Core's `org.apache.sshd.common.util.io.PathUtils.LazyDefaultUserHomeFolderHolder`.
        PathUtils.setUserHomeFolderResolver { Path.of("/") }

        // Disable SSHD logging due to performance degradation and being very noisy even in development
        HandroidLoggerAdapter.DEBUG = false
    }
}
