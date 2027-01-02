/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput

import org.kde.kdeconnect.feature.remoteinput.domain.repository.TextDraftRepository

class FakeTextDraftRepository(var saved: String = "") : TextDraftRepository {

    override fun getDraft(): String = saved

    override fun setDraft(text: String) {
        saved = text
    }
}
