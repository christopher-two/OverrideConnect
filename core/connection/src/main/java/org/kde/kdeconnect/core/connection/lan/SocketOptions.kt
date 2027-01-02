/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.os.Build
import android.os.ParcelFileDescriptor
import android.system.Os
import android.system.OsConstants
import android.util.Log
import java.net.Socket
import java.net.SocketException

private const val TAG = "KDE/LanLink"
private const val HANDSHAKE_TIMEOUT_MILLIS = 10 * 1000

// Linux values, not all of them are exposed in OsConstants
private const val TCP_KEEPIDLE = 4
private const val TCP_KEEPINTVL = 5
private const val TCP_KEEPCNT = 6
private const val TCP_USER_TIMEOUT = 18

/** For the socket of a new link. */
internal fun Socket.configureForLink() {
    try {
        tcpNoDelay = true
        soTimeout = HANDSHAKE_TIMEOUT_MILLIS
    } catch (e: SocketException) {
        Log.e(TAG, "Failed to configure the socket", e)
    }
    enableKeepAlive()
}

/**
 * Detect dead connections in ~60s instead of the system default (~2h for
 * idle sockets, ~15 min for sockets with unacknowledged data), eg: when
 * the other device disappears because it was suspended or left the network.
 * Must be called on a connected socket.
 */
internal fun Socket.enableKeepAlive() {
    try {
        keepAlive = true
        // Before Android 10, fromSocket() wraps the socket's own FileDescriptor
        // instead of dup'ing it: close() and the finalizer close the socket, and
        // detachFd() sets the socket's fd to -1. There's no safe way to use it.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return
        }
        ParcelFileDescriptor.fromSocket(this).use { pfd ->
            val fd = pfd.fileDescriptor
            Os.setsockoptInt(fd, OsConstants.IPPROTO_TCP, TCP_KEEPIDLE, 30) // seconds before first keepalive probe
            Os.setsockoptInt(fd, OsConstants.IPPROTO_TCP, TCP_KEEPINTVL, 10) // seconds between probes
            Os.setsockoptInt(fd, OsConstants.IPPROTO_TCP, TCP_KEEPCNT, 3) // failed probes before connection is dropped
            // Abort if sent data is unacknowledged for 60s (matches idle + intvl * cnt)
            Os.setsockoptInt(fd, OsConstants.IPPROTO_TCP, TCP_USER_TIMEOUT, 60 * 1000)
        }
    } catch (e: Exception) {
        // The link works without it, it only takes longer to notice that it's dead
        Log.e(TAG, "Failed to configure keepalive", e)
    }
}
