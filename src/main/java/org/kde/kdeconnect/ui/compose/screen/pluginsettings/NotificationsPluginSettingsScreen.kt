/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.pluginsettings

import androidx.compose.ui.graphics.Color
import androidx.compose.material3.TextFieldDefaults
import android.Manifest
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Canvas
import android.os.Build
import android.os.Process
import android.util.Log
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.content.getSystemService
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.kde.kdeconnect.plugins.Plugin
import org.kde.kdeconnect.plugins.notifications.AppDatabase
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.ui.text.font.FontWeight
import org.kde.kdeconnect.ui.compose.KdeRowIcon
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect.ui.compose.KdeGroup
import org.kde.kdeconnect.ui.compose.segmentShape
import org.kde.kdeconnect.ui.compose.preferences.SwitchPreferenceRow
import org.kde.kdeconnect.ui.compose.preferences.rememberBooleanPreference
import org.kde.kdeconnect_tp.R

private data class AppListInfo(
    val pkg: String,
    val name: String,
    val icon: ImageBitmap,
    val isEnabled: Boolean,
)

@Composable
fun NotificationsPluginSettingsScreen(plugin: Plugin) {
    val context = LocalContext.current
    val prefs = plugin.preferences
    val screenOffKey = context.getString(R.string.pref_notification_screen_off_key)
    val screenOffOnly = rememberBooleanPreference(prefs, screenOffKey, false)

    val appDatabase = remember(context) { AppDatabase.getInstance(context) }
    var allApps by remember { mutableStateOf<List<AppListInfo>?>(null) }
    var query by remember { mutableStateOf("") }
    var allEnabled by remember { mutableStateOf(appDatabase.allEnabled) }
    var extraOptionsApp by remember { mutableStateOf<AppListInfo?>(null) }
    var privacyOptionsApp by remember { mutableStateOf<AppListInfo?>(null) }

    LaunchedEffect(Unit) {
        allApps = withContext(Dispatchers.IO) {
            loadInstalledApps(context, appDatabase)
        }
    }

    val filteredApps = remember(allApps, query) {
        val apps = allApps.orEmpty()
        if (query.isBlank()) apps else apps.filter { it.name.contains(query.trim(), ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        KdeGroup {
            SwitchPreferenceRow(
                title = stringResource(R.string.notifications_only_screen_off),
                checked = screenOffOnly,
                onCheckedChange = { prefs.edit { putBoolean(screenOffKey, it) } },
            )
        }
        Text(
            text = stringResource(R.string.filter_apps_info),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        TextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.notifications_search_apps)) },
            leadingIcon = { Icon(imageVector = AppIcons.Search, contentDescription = null) },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )
        Spacer(modifier = Modifier.height(8.dp))

        val apps = allApps
        if (apps == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            val totalRows = filteredApps.size + 1
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                item(key = "__all__") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(segmentShape(0, totalRows))
                            .background(MaterialTheme.colorScheme.surfaceBright),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val newValue = !allEnabled
                                    allEnabled = newValue
                                    appDatabase.allEnabled = newValue
                                    allApps = apps.map { it.copy(isEnabled = newValue) }
                                }
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            KdeRowIcon(icon = AppIcons.Notifications)
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = stringResource(R.string.notifications_all_apps),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Checkbox(
                                checked = allEnabled,
                                onCheckedChange = { checked ->
                                    allEnabled = checked
                                    appDatabase.allEnabled = checked
                                    allApps = apps.map { it.copy(isEnabled = checked) }
                                },
                            )
                        }
                    }
                }

                itemsIndexed(items = filteredApps, key = { _, app -> app.pkg }) { index, app ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(segmentShape(index + 1, totalRows))
                            .background(MaterialTheme.colorScheme.surfaceBright),
                    ) {
                        AppFilterRow(
                            app = app,
                            onToggle = { checked ->
                                appDatabase.setEnabled(app.pkg, checked)
                                allApps = apps.map {
                                    if (it.pkg == app.pkg) it.copy(isEnabled = checked) else it
                                }
                            },
                            onLongClick = { extraOptionsApp = app },
                        )
                    }
                }
            }
        }
    }

    extraOptionsApp?.let { app ->
        AlertDialog(
            onDismissRequest = { extraOptionsApp = null },
            title = { Text(stringResource(R.string.extra_options)) },
            text = {
                Text(
                    text = stringResource(R.string.privacy_options),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            extraOptionsApp = null
                            privacyOptionsApp = app
                        }
                        .padding(vertical = 12.dp),
                )
            },
            confirmButton = {
                TextButton(onClick = { extraOptionsApp = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    privacyOptionsApp?.let { app ->
        var blockContents by remember(app) {
            mutableStateOf(appDatabase.getPrivacy(app.pkg, AppDatabase.PrivacyOptions.BLOCK_CONTENTS))
        }
        var blockImages by remember(app) {
            mutableStateOf(appDatabase.getPrivacy(app.pkg, AppDatabase.PrivacyOptions.BLOCK_IMAGES))
        }
        AlertDialog(
            onDismissRequest = { privacyOptionsApp = null },
            title = { Text(stringResource(R.string.privacy_options)) },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.set_privacy_options),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val newValue = !blockContents
                                blockContents = newValue
                                appDatabase.setPrivacy(
                                    app.pkg,
                                    AppDatabase.PrivacyOptions.BLOCK_CONTENTS,
                                    newValue
                                )
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = blockContents,
                            onCheckedChange = { checked ->
                                blockContents = checked
                                appDatabase.setPrivacy(
                                    app.pkg,
                                    AppDatabase.PrivacyOptions.BLOCK_CONTENTS,
                                    checked
                                )
                            },
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.block_contents))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val newValue = !blockImages
                                blockImages = newValue
                                appDatabase.setPrivacy(
                                    app.pkg,
                                    AppDatabase.PrivacyOptions.BLOCK_IMAGES,
                                    newValue
                                )
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = blockImages,
                            onCheckedChange = { checked ->
                                blockImages = checked
                                appDatabase.setPrivacy(
                                    app.pkg,
                                    AppDatabase.PrivacyOptions.BLOCK_IMAGES,
                                    checked
                                )
                            },
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.block_images))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { privacyOptionsApp = null }) {
                    Text(stringResource(R.string.ok))
                }
            },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppFilterRow(
    app: AppListInfo,
    onToggle: (Boolean) -> Unit,
    onLongClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onToggle(!app.isEnabled) },
                onLongClick = onLongClick,
            )
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The real app icon sits in the same 44dp tile as the other rows.
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                bitmap = app.icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = app.name,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Checkbox(
            checked = app.isEnabled,
            onCheckedChange = onToggle,
        )
    }
}

private fun loadInstalledApps(context: Context, appDatabase: AppDatabase): List<AppListInfo> {
    val packageManager = context.packageManager
    val resources = context.resources
    val appList = packageManager.getInstalledApplications(0)
    val count = appList.size
    val allPackageNames = HashSet<String>(count)
    val allApps = ArrayList<AppListInfo>(count)

    for (appInfo in appList) {
        if (!canPostNotifications(packageManager, appInfo)) {
            continue
        }
        val appListInfo = AppListInfo(
            pkg = appInfo.packageName,
            name = appInfo.loadLabel(packageManager).toString(),
            icon = resizeIcon(resources, appInfo.loadIcon(packageManager)),
            isEnabled = appDatabase.isEnabled(appInfo.packageName),
        )
        allApps.add(appListInfo)
        allPackageNames.add(appInfo.packageName)
    }

    // Find apps from work profile
    try {
        val currentUser = Process.myUserHandle()
        val launcher = context.getSystemService<android.content.pm.LauncherApps>()
        val userManager = context.getSystemService<android.os.UserManager>()
        val userProfiles = userManager?.userProfiles ?: emptyList()
        for (userProfile in userProfiles) {
            if (userProfile == currentUser) {
                continue
            }
            val userActivityList = launcher?.getActivityList(null, userProfile) ?: emptyList()
            for (app in userActivityList) {
                val appInfo = app.applicationInfo
                if (allPackageNames.contains(appInfo.packageName)) {
                    continue
                }
                if (!canPostNotifications(packageManager, appInfo)) {
                    continue
                }
                val appListInfo = AppListInfo(
                    pkg = appInfo.packageName,
                    name = appInfo.loadLabel(packageManager).toString(),
                    icon = resizeIcon(resources, appInfo.loadIcon(packageManager)),
                    isEnabled = appDatabase.isEnabled(appInfo.packageName),
                )
                allApps.add(appListInfo)
                allPackageNames.add(appInfo.packageName)
            }
        }
    } catch (e: Exception) {
        Log.e("NotificationFilter", "Failed to get apps from work profile", e)
    }

    allApps.sortWith { lhs, rhs ->
        lhs.name.compareTo(rhs.name, ignoreCase = true)
    }
    return allApps
}

private fun canPostNotifications(packageManager: PackageManager, appInfo: ApplicationInfo): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || appInfo.targetSdkVersion < Build.VERSION_CODES.TIRAMISU) {
        return true
    }
    return try {
        val packageInfo = packageManager.getPackageInfo(
            appInfo.packageName,
            PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()),
        )
        val requestedPermissions = packageInfo.requestedPermissions ?: return false
        requestedPermissions.contains(Manifest.permission.POST_NOTIFICATIONS)
    } catch (_: PackageManager.NameNotFoundException) {
        // Fail open: expected for apps installed only in another profile (e.g. work profile)
        true
    }
}

private fun resizeIcon(res: Resources, icon: android.graphics.drawable.Drawable, maxSize: Int = 48): ImageBitmap {
    val pixelSize = (maxSize * res.displayMetrics.density).toInt()
    val bitmap = createBitmap(pixelSize, pixelSize)
    val canvas = Canvas(bitmap)
    icon.setBounds(0, 0, canvas.width, canvas.height)
    icon.draw(canvas)
    return bitmap.asImageBitmap()
}
