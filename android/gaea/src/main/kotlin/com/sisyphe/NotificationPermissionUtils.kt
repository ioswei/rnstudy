package com.sisyphe

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.activity.result.ActivityResultLauncher

/**
 * 通知权限处理
 */
object NotificationPermissionUtils {

    /**
     * 检查是否有通知权限
     */
    fun Context.checkNotificationPermission(permissionLauncher: ActivityResultLauncher<String>, permissionGranted: () -> Unit) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notificationManager.areNotificationsEnabled()) {
            permissionGranted()
        } else {
            requestNotificationPermission(permissionLauncher)
        }
    }

    /**
     * 申请授权通知权限
     */
    private fun requestNotificationPermission(permissionLauncher: ActivityResultLauncher<String>) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

}