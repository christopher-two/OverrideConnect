/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.runcommand

import android.content.SharedPreferences
import androidx.core.content.edit
import java.util.Locale

/**
 * Whether the name of a command is its title in the device controls of Android.
 *
 * Its key was translated by mistake, so each language had its own and the choice was lost with a change of language.
 */
object CommandTitlePreference {
    const val KEY = "set_runcommand_name_as_title"

    /** By language. Those that aren't here used the right one. Hebrew has two codes. */
    private val translatedKeys = mapOf(
        "ar" to "اجعل اسم الأمر كعنوان",
        "ca" to "estableix_nom_ordre_executar_com_a_títol",
        "es" to "mostrar_nombre_de_la_orden_como_título",
        "eu" to "ezarri_exekuziokomando_izena_titulu_gisa",
        "fi" to "aseta_komennon_nimi_otsikoksi",
        "iw" to "הגדרת_שם_פקודת_ההרצה_ככותרת",
        "pl" to "ustaw_nazwę_polecenia_jako_tytuł",
        "ru" to "использовать имя команды запуска как заголовок",
        "sl" to "nastavi_ukaz_ime_kot_naslov",
        "tr" to "çalıştırılacak_komut_adını_başlık_olarak_ayarla",
        "he" to "הגדרת_שם_פקודת_ההרצה_ככותרת",
    )

    /** Keeps the choice made under a translated key. The one of [language] goes first, as it was the one in use. */
    fun restoreTranslated(preferences: SharedPreferences, language: String = Locale.getDefault().language) {
        val saved = translatedKeys.values.distinct().filter(preferences::contains)
        if (saved.isEmpty()) return
        val inUse = translatedKeys[language]?.takeIf { it in saved }
        preferences.edit {
            if (inUse != null || !preferences.contains(KEY)) {
                putBoolean(KEY, preferences.getBoolean(inUse ?: saved.first(), true))
            }
            saved.forEach(::remove)
        }
    }
}
