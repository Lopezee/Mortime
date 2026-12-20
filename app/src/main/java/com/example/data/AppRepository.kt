package com.example.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {

    suspend fun getInstalledApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val packages = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
        }

        val appList = mutableListOf<AppItem>()

        // Add the requested "Device Service App" explicitly at the top or in the list
        appList.add(
            AppItem(
                appName = "Device Service App",
                packageName = "com.aistudio.deviceservice.core",
                isSystem = true,
                versionName = "2.6.4",
                versionCode = 2640,
                installTime = System.currentTimeMillis() - 86400000L * 30,
                isShielded = true,
                isPopupBlocked = true,
                category = "System Core",
                permissions = listOf(
                    "android.permission.QUERY_ALL_PACKAGES",
                    "android.permission.SYSTEM_ALERT_WINDOW",
                    "android.permission.FOREGROUND_SERVICE",
                    "android.permission.WAKE_LOCK"
                ),
                isDeviceServiceApp = true
            )
        )

        for (pkg in packages) {
            val appInfo = pkg.applicationInfo ?: continue
            val appName = pm.getApplicationLabel(appInfo).toString()
            val packageName = pkg.packageName ?: continue
            
            // Skip self
            if (packageName == context.packageName) continue

            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                    (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

            val versionName = pkg.versionName ?: "1.0"
            val versionCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                pkg.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkg.versionCode.toLong()
            }
            val installTime = pkg.firstInstallTime

            val permissions = pkg.requestedPermissions?.toList() ?: emptyList()
            
            val category = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                when (appInfo.category) {
                    ApplicationInfo.CATEGORY_AUDIO -> "Audio"
                    ApplicationInfo.CATEGORY_GAME -> "Game"
                    ApplicationInfo.CATEGORY_IMAGE -> "Image"
                    ApplicationInfo.CATEGORY_MAPS -> "Maps"
                    ApplicationInfo.CATEGORY_NEWS -> "News"
                    ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Productivity"
                    ApplicationInfo.CATEGORY_SOCIAL -> "Social"
                    ApplicationInfo.CATEGORY_VIDEO -> "Video"
                    else -> if (isSystem) "System" else "User App"
                }
            } else {
                if (isSystem) "System" else "User App"
            }

            appList.add(
                AppItem(
                    appName = appName,
                    packageName = packageName,
                    isSystem = isSystem,
                    versionName = versionName,
                    versionCode = versionCode,
                    installTime = installTime,
                    isShielded = isSystem, // Shield default for system stability
                    isPopupBlocked = true, // Default popup protection enabled
                    category = category,
                    permissions = permissions
                )
            )
        }

        appList.sortedBy { !it.isDeviceServiceApp }
    }
}
