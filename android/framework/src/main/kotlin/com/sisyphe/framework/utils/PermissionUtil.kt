package com.sisyphe.framework.utils

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings

object PermissionUtil {

    private val MARK = Build.MANUFACTURER.lowercase()

    fun gotoPermissionSettings(context: Context, newTask: Boolean, permissionType: PermissionType = PermissionType.PERMISSION) {
        var intent: Intent? = null
        when {
            MARK.contains("huawei") -> {
                intent = google(context)
            }
            MARK.contains("xiaomi") -> {
                intent = xiaomi(context, permissionType)
            }
            MARK.contains("oppo") -> {
                intent = oppo(context, permissionType)
            }
            MARK.contains("vivo") -> {
                intent = vivo(context, permissionType)
            }
            MARK.contains("meizu") -> {
                intent = meizu(context, permissionType)
            }
        }
        if (intent == null || !hasIntent(context, intent)) {
            intent = google(context)
        }
        if (newTask) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (ignored: Exception) {
            intent = google(context)
            context.startActivity(intent)
        }
    }

    private fun google(context: Context): Intent {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.fromParts("package", context.packageName, null)
        return intent
    }

    private fun huawei(context: Context, permissionType: PermissionType): Intent {
        versionCheck(context, permissionType)?.let {
            return it
        }
        val intent = Intent()
        intent.component = ComponentName("com.huawei.systemmanager", "com.huawei.permissionmanager.ui.MainActivity")
        if (hasIntent(context, intent)) return intent
        intent.component = ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.addviewmonitor.AddViewMonitorActivity")
        if (hasIntent(context, intent)) return intent
        intent.component = ComponentName("com.huawei.systemmanager", "com.huawei.notificationmanager.ui.NotificationManagmentActivity")
        return intent
    }

    private fun xiaomi(context: Context, permissionType: PermissionType): Intent {
        versionCheck(context, permissionType)?.let {
            return it
        }
        val intent = Intent("miui.intent.action.APP_PERM_EDITOR")
        intent.putExtra("extra_pkgname", context.packageName)
        if (hasIntent(context, intent)) return intent
        intent.setPackage("com.miui.securitycenter")
        if (hasIntent(context, intent)) return intent
        intent.setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.AppPermissionsEditorActivity")
        if (hasIntent(context, intent)) return intent
        intent.setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")
        return intent
    }

    private fun oppo(context: Context, permissionType: PermissionType): Intent {
        versionCheck(context, permissionType)?.let {
            return it
        }
        val intent = Intent()
        intent.putExtra("packageName", context.packageName)
        intent.setClassName("com.color.safecenter", "com.color.safecenter.permission.floatwindow.FloatWindowListActivity")
        if (hasIntent(context, intent)) return intent
        intent.setClassName("com.coloros.safecenter", "com.coloros.safecenter.sysfloatwindow.FloatWindowListActivity")
        if (hasIntent(context, intent)) return intent
        intent.setClassName("com.oppo.safe", "com.oppo.safe.permission.PermissionAppListActivity")
        return intent
    }

    private fun vivo(context: Context, permissionType: PermissionType): Intent {
        versionCheck(context, permissionType)?.let {
            return it
        }
        val intent = Intent()
        intent.setClassName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.FloatWindowManager")
        intent.putExtra("packagename", context.packageName)
        if (hasIntent(context, intent)) return intent
        intent.component = ComponentName("com.iqoo.secure", "com.iqoo.secure.safeguard.SoftPermissionDetailActivity")
        return intent
    }

    private fun meizu(context: Context, permissionType: PermissionType): Intent {
        versionCheck(context, permissionType)?.let {
            return it
        }
        val intent = Intent("com.meizu.safe.security.SHOW_APPSEC")
        intent.putExtra("packageName", context.packageName)
        intent.component = ComponentName("com.meizu.safe", "com.meizu.safe.security.AppSecActivity")
        return intent
    }

    private fun versionCheck(context: Context, permissionType: PermissionType): Intent? {
        return if (permissionType == PermissionType.NOTIFY && Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            google(context)
        } else {
            null
        }
    }

    private fun hasIntent(context: Context, intent: Intent): Boolean {
        return context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY).size > 0
    }

    enum class PermissionType(val describe: String) {
        NOTIFY("通知"),
        PERMISSION("权限"),
    }
}