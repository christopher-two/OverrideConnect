/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.data.apps

import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.os.Build
import android.os.Process
import android.os.UserManager
import android.util.Log
import androidx.core.content.getSystemService
import androidx.core.graphics.createBitmap
import org.kde.kdeconnect.core.picture.BitmapPicture
import org.kde.kdeconnect.core.picture.Picture

/** The apps of this phone, those of its work profile included. */
internal class InstalledApps(private val context: Context) {

    /** Only those that can show notifications. */
    fun findNotifying(): List<ApplicationInfo> =
        (context.packageManager.getInstalledApplications(0) + findInOtherProfiles())
            .distinctBy { it.packageName }
            .filter(::canNotify)

    fun iconOf(app: ApplicationInfo): Picture {
        val size = (ICON_SIZE_DP * context.resources.displayMetrics.density).toInt()
        val bitmap = createBitmap(size, size)
        app.loadIcon(context.packageManager).run {
            setBounds(0, 0, size, size)
            draw(Canvas(bitmap))
        }
        return BitmapPicture(bitmap)
    }

    private fun findInOtherProfiles(): List<ApplicationInfo> {
        val launcherApps = context.getSystemService<LauncherApps>() ?: return emptyList()
        val profiles = context.getSystemService<UserManager>()?.userProfiles.orEmpty() - Process.myUserHandle()
        return try {
            profiles.flatMap { launcherApps.getActivityList(null, it) }.map { it.applicationInfo }
        } catch (e: RuntimeException) {
            // The launcher services of some vendors fail in ways of their own
            Log.e("InstalledApps", "The apps of the work profile can't be read", e)
            emptyList()
        }
    }

    private fun canNotify(app: ApplicationInfo): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            app.targetSdkVersion < Build.VERSION_CODES.TIRAMISU
        ) {
            return true
        }
        return try {
            val flags = PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong())
            context.packageManager.getPackageInfo(app.packageName, flags).requestedPermissions
                ?.contains(Manifest.permission.POST_NOTIFICATIONS) == true
        } catch (_: PackageManager.NameNotFoundException) {
            // Nothing can be known of an app that is only in another profile
            true
        }
    }

    private companion object {
        const val ICON_SIZE_DP = 48
    }
}
