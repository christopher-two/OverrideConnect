/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.usecase

import org.kde.kdeconnect.feature.remoteinput.domain.repository.TextDraftRepository

class SaveTextDraftUseCase(private val textDraftRepository: TextDraftRepository) {
    /** It doesn't suspend, so that it can be the last thing that a screen does. */
    operator fun invoke(text: String) = textDraftRepository.setDraft(text)
}
