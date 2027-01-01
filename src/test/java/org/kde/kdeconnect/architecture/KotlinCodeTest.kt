/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KotlinCodeTest {

    @Test
    fun `comments and texts are left out`() {
        assertEquals("val a = 1 \nval b = \"\"", KotlinCode.strip("val a = 1 // Color(0xFF)\nval b = \"Color(0xFF)\""))
        assertEquals("a  b", KotlinCode.strip("a /* one /* inside */ another */ b"))
        assertEquals("a\n\nb", KotlinCode.strip("a/*\n\n*/b"))
    }

    @Test
    fun `a quote inside a text doesn't end it`() {
        assertEquals("f(\"\", x)", KotlinCode.strip("""f("a \" b", x)"""))
        assertEquals("f(\"\", x)", KotlinCode.strip("f(\"a \${g(\"b\", { \"c\" })} d\", x)"))
        assertEquals("f(, x)", KotlinCode.strip("f('\"', x)"))
    }

    @Test
    fun `a raw text is one even with quotes at its end`() {
        val quotes = "\"\"\""
        assertEquals("f(\"\", x)", KotlinCode.strip("f(${quotes}a \"b\"$quotes, x)"))
    }

    @Test
    fun `the code of the app is found`() {
        val device = KotlinSource.all.single { it.path == "core/device/Device.kt" }
        assertEquals(listOf("Device"), device.topLevelTypes)
        assertTrue("androidx.annotation.WorkerThread" in device.imports)
        assertTrue(KotlinSource.all.size > 1000)
    }
}
