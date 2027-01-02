/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

/** The screens that the tools of the plugins open. Only `app` knows how to show each one. */
enum class ToolScreen {
    RunCommand,
    Presenter,
    RemoteInput,
    Bigscreen,
    Digitizer,
    Player,
    SendFiles,
}
