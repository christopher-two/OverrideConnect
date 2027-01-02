/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.repository

/** The text that was being written when the screen was left. */
interface TextDraftRepository {

    fun getDraft(): String

    /** Kept at once and written to disk later, so it never waits. */
    fun setDraft(text: String)
}
