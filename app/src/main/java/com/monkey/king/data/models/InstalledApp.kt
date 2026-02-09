package com.monkey.king.data.models

import android.graphics.Bitmap

data class InstalledApp(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val icon: Bitmap?,
    val isSystemApp: Boolean
)
