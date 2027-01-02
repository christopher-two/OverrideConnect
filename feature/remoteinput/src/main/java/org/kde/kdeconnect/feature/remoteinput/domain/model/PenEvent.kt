/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.model

/** What changed in the pen. What is null stays as it was. */
data class PenEvent(
    val isActive: Boolean? = null,
    val isTouching: Boolean? = null,
    val tool: DrawingTool? = null,
    val x: Int? = null,
    val y: Int? = null,
    val pressure: Double? = null,
)
