/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import org.junit.Test

/** Where the work is done. */
class CoroutineRulesTest {

    @Test
    fun `dispatchers are injected`() = checkRule(
        mapOf("core/common/dispatchers/AppDispatchers.kt" to "the ones that are injected"),
    ) { source -> source.find(Regex("""\bDispatchers\.\w+""")) }

    @Test
    fun `no threads are made by hand`() = checkRule(
        mapOf(
            "feature/share/presentation/ShareChooserTargetService.kt" to
                "Android calls it out of the main thread and waits for the answer",
        ),
    ) { source ->
        source.find(
            Regex("""\b(GlobalScope|runBlocking|HandlerThread|AsyncTask|Executors\.\w+|new\w*ThreadContext)\b|(?<![\w.])(Timer|Thread)\(|(?<![\w.])thread\s*[({]"""),
        )
    }
}
