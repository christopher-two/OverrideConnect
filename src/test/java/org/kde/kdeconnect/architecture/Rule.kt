/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import org.junit.Assert.assertEquals

/**
 * Checks every file of the app and fails with the list of those that break the rule.
 *
 * @param exceptions why each file may break it, by its path. One that is no longer needed also fails, so the list
 * never says more than what there is.
 */
internal fun checkRule(exceptions: Map<String, String> = emptyMap(), problemIn: (KotlinSource) -> String?) {
    val problems = KotlinSource.all.mapNotNull { source -> problemIn(source)?.let { source.path to it } }.toMap()
    val broken = (problems - exceptions.keys).map { (path, problem) -> "$path: $problem" }
    val unneeded = (exceptions.keys - problems.keys).map { "$it: the exception is no longer needed" }
    assertEquals("", (broken + unneeded).sorted().joinToString("\n"))
}
