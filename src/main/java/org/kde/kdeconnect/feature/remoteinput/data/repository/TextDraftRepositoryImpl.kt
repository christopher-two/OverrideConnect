/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.kde.kdeconnect.feature.remoteinput.domain.repository.TextDraftRepository
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences

class TextDraftRepositoryImpl(private val context: Context) : TextDraftRepository {

    private val preferences: SharedPreferences
        get() = DefaultPreferences.get(context)

    override fun getDraft(): String = preferences.getString(KEY_DRAFT, null).orEmpty()

    override fun setDraft(text: String) = preferences.edit {
        if (text.isBlank()) remove(KEY_DRAFT) else putString(KEY_DRAFT, text)
    }

    private companion object {
        const val KEY_DRAFT = "compose_send_input_cache"
    }
}
