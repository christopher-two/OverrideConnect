/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.runcommand

import kotlinx.serialization.Serializable

/** A command as the other device describes it. Its key goes apart. */
@Serializable
internal class CommandPayload(val name: String, val command: String)
