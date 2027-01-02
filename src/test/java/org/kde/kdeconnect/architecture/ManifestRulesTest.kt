/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

/** What Android asks of the manifest, and only tells when the user taps something and nothing opens. */
class ManifestRulesTest {

    /** Without the category, an intent that doesn't name the class, like the one of the widget, finds nothing. */
    @Test
    fun `an activity can be opened by its action`() {
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File("src/main/AndroidManifest.xml"))
        val broken = listOf("activity", "activity-alias").flatMap { manifest.documentElement.children(it) }.filterNot { activity ->
            activity.children("intent-filter").all { filter ->
                filter.names("category").contains("android.intent.category.DEFAULT") ||
                    filter.names("action").all(openedByTheSystem::contains)
            }
        }
        assertEquals("", broken.joinToString("\n") { it.getAttribute("android:name") })
    }

    private companion object {
        /** The system looks for the class of these, and opens it by its name. */
        val openedByTheSystem = setOf(
            "android.intent.action.MAIN",
            "android.service.quicksettings.action.QS_TILE_PREFERENCES",
        )

        fun Element.children(tag: String): List<Element> {
            val found = getElementsByTagName(tag)
            return List(found.length) { found.item(it) as Element }
        }

        fun Element.names(tag: String): Set<String> = children(tag).map { it.getAttribute("android:name") }.toSet()
    }
}
