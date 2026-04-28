package com.sisyphe.mobile.activity.ai

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Parcelable
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.sisyphe.framework.location
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


/**
 * 聊天定位管理
 */
class AiLocationManage(
    var aiIntentViewModel: AiIntentViewModel? = null,
    var aiMessageViewModel: AiMessageViewModel? = null,
    var activity: AppCompatActivity
) {

    private var permissionLauncher: ActivityResultLauncher<String>? = null

    private var locationCity = AiLocationCity()

    /**
     * 请求定位权限
     */
    fun requestAiLocation() {
        //权限的申请只能走onCreate,如果有权限，变会走isGrant方法
        checkPermission()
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
                            aiIntentViewModel?.isLocationSuccess?.value = false
                        },
                        finish = {
                            aiIntentViewModel?.isLocationSuccess?.value = true
                        }
                    )
                } else {
                    aiIntentViewModel?.isLocationPermissionSuccess?.value = false
                    //定位失败
                    aiIntentViewModel?.isLocationSuccess?.value = false
                }
            }

    }


    /**
     * 发起定位
     */
    private fun requestLocation(failure: () -> Unit = {}, finish: (AiLocationCity) -> Unit) {
        activity.location(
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
                aiIntentViewModel?.setLocationData(locationCity)
                aiMessageViewModel?.setLocationData(locationCity)
                finish(locationCity)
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
                    aiIntentViewModel?.isLocationSuccess?.value = false
                },
                finish = {
                    aiIntentViewModel?.isLocationSuccess?.value = true
                }
            )
            return true
        } else {
            permissionLauncher?.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            return false
        }
    }


    fun hasPermission(): Boolean {
        return PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(
            activity,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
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
    ): Parcelable
}