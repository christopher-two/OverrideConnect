/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 * SPDX-FileCopyrightText: 2021 Ilmaz Gumerov <ilmaz1309@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.clipboard

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.content.getSystemService
import java.util.concurrent.CopyOnWriteArraySet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers

/** The clipboard of the phone, which all the devices share. */
class ClipboardListener(private val context: Context, dispatchers: AppDispatchers) {

    private val observers = CopyOnWriteArraySet<ClipboardObserver>()

    /** Null until the main thread gets it, as some versions of Android only give it there. */
    @Volatile
    private var clipboardManager: ClipboardManager? = null

    var currentContent: String? = null
        private set
    var currentContentType: ClipboardContentType = ClipboardContentType.Text
        private set
    var updateTimestamp: Long = 0
        private set

    init {
        CoroutineScope(dispatchers.main).launch {
            clipboardManager = context.getSystemService<ClipboardManager>()?.also {
                it.addPrimaryClipChangedListener(::onClipboardChanged)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && ClipboardPlugin.canSyncAutomatically(context)) {
            CoroutineScope(dispatchers.connections).launch {
                ClipboardLogWatcher(context.packageName) {
                    context.startActivity(ClipboardFloatingActivity.getIntent(context, false))
                }.watch()
            }
        }
    }

    fun registerObserver(observer: ClipboardObserver) {
        observers.add(observer)
    }

    fun removeObserver(observer: ClipboardObserver) {
        observers.remove(observer)
    }

    fun onClipboardChanged() {
        val clip = readClip() ?: return
        val content = clip.getItemAt(0).coerceToText(context).toString()
        val contentType = detectContentType(clip)
        if (content == currentContent && contentType == currentContentType) {
            return
        }
        setCurrent(content, contentType)
        observers.forEach { it.clipboardChanged(content, contentType) }
    }

    /** Null if the clipboard is empty, or if Android doesn't let it be read now. */
    private fun readClip(): ClipData? = try {
        clipboardManager?.primaryClip?.takeIf { it.itemCount > 0 }
    } catch (e: RuntimeException) {
        // Some manufacturers throw instead of returning null, and the content may be too big for a transaction
        Log.w(TAG, "Couldn't read the clipboard", e)
        null
    }

    fun setText(text: String?) {
        val clipboardManager = clipboardManager ?: return
        if (text == currentContent) {
            return
        }
        setCurrent(text, ClipboardContentType.Text)
        clipboardManager.setPrimaryClip(ClipData.newPlainText(null, text))
    }

    private fun setCurrent(content: String?, contentType: ClipboardContentType) {
        updateTimestamp = System.currentTimeMillis()
        currentContent = content
        currentContentType = contentType
    }

    private fun detectContentType(clip: ClipData): ClipboardContentType {
        val isSensitive = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N &&
            clip.description?.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false) == true
        return if (isSensitive) ClipboardContentType.Password else ClipboardContentType.Text
    }

    private companion object {
        const val TAG = "ClipboardListener"
    }
}
