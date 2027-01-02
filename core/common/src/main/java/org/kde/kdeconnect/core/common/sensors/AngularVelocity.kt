/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.common.sensors

/** How fast the phone turns around each of its axes, in radians per second. */
data class AngularVelocity(val x: Float, val y: Float, val z: Float)
