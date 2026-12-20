package com.example.data

data class AppItem(
    val appName: String,
    val packageName: String,
    val isSystem: Boolean,
    val versionName: String,
    val versionCode: Long,
    val installTime: Long,
    val isShielded: Boolean = false,
    val isPopupBlocked: Boolean = false,
    val category: String = "Utility",
    val permissions: List<String> = emptyList(),
    val isDeviceServiceApp: Boolean = false
)
