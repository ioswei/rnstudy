package com.sisyphe.framework.manager

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Parcelable
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.sisyphe.framework.location
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


/**
 * 定位管理简单封装
 */
class LocationManage(
    var activity: AppCompatActivity
) {

     var lastLocationData = AiLocationCity()

    private var locationCallback: LocationCallback? = null

    private var permissionLauncher: ActivityResultLauncher<String>? = null

    private var locationCity = AiLocationCity()

    var storeVisitMode: String = "OPTIONAL"

    /**
     * 请求定位权限
     */
    fun requestAiLocation() {
        checkPermission()
    }

    /**
     * 设置权限监听
     */
    fun setLocationCallback(locationCallback: LocationCallback) {
        this.locationCallback = locationCallback
    }

    /**
     * 定位回调监听
     */
    fun initPermissionLauncherListener() {
        permissionLauncher =
            activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGrant ->
                if (isGrant) {
                    requestLocation(
                        failure = {
                            locationCallback?.isLocationSuccess(true, lastLocationData)
//                          locationCallback?.isLocationSuccess(false)
                        },
                        finish = {
                            locationCallback?.isLocationSuccess(true, it)
                        }
                    )
                } else {
                    locationCallback?.isLocationSuccess(false)
                }
            }
    }

    interface LocationCallback {
        fun isLocationSuccess(isLocation: Boolean, data: AiLocationCity = AiLocationCity())
    }

    /**
     * 发起定位
     */
    private fun requestLocation(failure: () -> Unit = {}, finish: (AiLocationCity) -> Unit) {
        activity.location(isMock = false,
            error = {
                failure()
            },
            success = { aMapLocation ->
                with(locationCity) {
                    cityName = aMapLocation.city
                    provinceName = aMapLocation.province
                    latitude = aMapLocation.latitude
                    longitude = aMapLocation.longitude
                }
                finish(locationCity)
                lastLocationData.longitude = aMapLocation.longitude
                lastLocationData.latitude = aMapLocation.latitude
                lastLocationData.provinceName = aMapLocation.province
                lastLocationData.cityName = aMapLocation.city
                lastLocationData.longitude = aMapLocation.longitude
            }
        )
    }

    private fun checkPermission(): Boolean {
        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(
                activity,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        ) {
            requestLocation(
                failure = {
                    locationCallback?.isLocationSuccess(false)
                },
                finish = {
                    locationCallback?.isLocationSuccess(true, it)
                }
            )
            return true
        } else {
            permissionLauncher?.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            return false
        }
    }


    /**
     * 是否有定位权限
     */
    fun hasPermission(): Boolean {
        return PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(
            activity,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }


    /**
     * 检查定位权限状态
     * @return LocationPermissionStatus 枚举，表示权限状态
     */
    fun checkLocationPermissionStatus(): LocationPermissionStatus {
        val hasForegroundPermission = ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasForegroundPermission) {
            return LocationPermissionStatus.DENIED
        }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val hasBackgroundPermission = ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (hasBackgroundPermission) {
                LocationPermissionStatus.ALWAYS_ALLOW
            } else {
                LocationPermissionStatus.WHILE_IN_USE
            }
        } else {
            // Android 9及以下版本，只要有定位权限就相当于"始终允许"
            LocationPermissionStatus.ALWAYS_ALLOW
        }
    }

    enum class LocationPermissionStatus {
        ALWAYS_ALLOW,    // 始终允许
        WHILE_IN_USE,    // 仅在使用时允许（每次询问）
        DENIED           // 已拒绝
    }

    /**
     * 定位城市信息
     */
    @Serializable
    @Parcelize
    data class AiLocationCity(
        var cityName: String = "北京市",
        var provinceName: String = "北京市",
        var latitude: Double = 0.0,
        var longitude: Double = 0.0,
    ) : Parcelable
}