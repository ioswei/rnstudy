package com.sisyphe.framework.manager

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class LocationPermissionHelper(
    private val context: Context,
    private val onPermissionResult: (isAlwaysAllow: Boolean) -> Unit
) {
    // 前台定位权限请求
    private val foregroundLocationPermissionLauncher =
        (context as? Activity)?.let { _ ->
            androidx.activity.ComponentActivity().registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                if (isGranted) {
                    checkBackgroundLocationPermission()
                } else {
                    onPermissionResult(false)
                }
            }
        }

    // 后台定位权限请求（仅适用于Android 10+）
    private val backgroundLocationPermissionLauncher =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            (context as? Activity)?.let { activity ->
                androidx.activity.ComponentActivity().registerForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    onPermissionResult(isGranted)
                }
            }
        } else null

    /**
     * 检查定位权限状态
     * @return true如果已经拥有"始终允许"权限
     */
    fun checkLocationPermission(): Boolean {
        return if (hasForegroundLocationPermission()) {
            checkBackgroundLocationPermission()
        } else {
            false
        }
    }

    /**
     * 请求定位权限
     */
    fun requestLocationPermission() {
        foregroundLocationPermissionLauncher?.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            ?: onPermissionResult(false)
    }

    /**
     * 检查是否有前台定位权限
     */
    private fun hasForegroundLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * 检查是否有后台定位权限（即"始终允许"）
     */
    private fun checkBackgroundLocationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val hasBackgroundPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            onPermissionResult(hasBackgroundPermission)
            hasBackgroundPermission
        } else {
            // Android 9及以下，只要有定位权限就相当于"始终允许"
            onPermissionResult(true)
            true
        }
    }

    /**
     * 请求后台定位权限（"始终允许"）
     */
    fun requestBackgroundLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            backgroundLocationPermissionLauncher?.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                ?: onPermissionResult(false)
        } else {
            // Android 9及以下不需要单独请求
            onPermissionResult(true)
        }
    }
}