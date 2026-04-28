package com.sisyphe.framework.jsBridge

import android.Manifest
import android.content.pm.PackageManager
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.amap.api.location.AMapLocation
import com.amap.api.location.AMapLocationClient
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.location
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@JsRegister
class GetCurrentPosition : JsApi() {

    private lateinit var resultHandler: ActivityResultLauncher<String>

    private lateinit var mCallPermissionListener: CallPermissionListener

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        if (webView.mActivity is AppCompatActivity) {
            val mActivity = webView.mActivity as AppCompatActivity
            resultHandler = mActivity.registerForActivityResult(ActivityResultContracts.RequestPermission()) {
                if (it) {
                    mActivity.location { aMapLocation ->
                        mCallPermissionListener.onCallPermission(true, aMapLocation)
                    }
                } else {
                    mCallPermissionListener.onCallPermission(false, null)
                }
            }
            checkPermission(mActivity) { isGrant, aMapLocation ->

                if (isGrant) {
                    val latitude = aMapLocation?.latitude ?: 0.0
                    val longitude = aMapLocation?.longitude ?: 0.0
                    val cityName = aMapLocation?.city ?: ""
                    val cityCode = aMapLocation?.cityCode ?: ""
                    val adCode = aMapLocation?.adCode ?: ""

                    //有权限(返回H5端信息：{"code":200,data:{lat:$latitude,lng:$longitude}})
                    CoroutineScope(Dispatchers.IO).launch {
                        val content = "{\"code\": 200,\"data\": {\"lat\": $latitude,\"lng\": $longitude,\"cityName\":\"$cityName\",\"cityCode\":\"$cityCode\",\"adCode\":\"$adCode\"}}"
                        withContext(Dispatchers.Main) {
                            jsCallParam.finish(webView, JsBridgeAbsRequest(content).toJsonString())
                        }
                    }
                } else {
                    //无权限(返回H5端信息：{code:401})
                    CoroutineScope(Dispatchers.IO).launch {
                        val content = "{\"code\": 401}"
                        withContext(Dispatchers.Main) {
                            JsBridgeAbsRequest
                            jsCallParam.finish(webView, JsBridgeAbsRequest(content).toJsonString())
                        }
                    }
                }
            }
        } else {
            jsCallParam.fail(webView)
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    /**
     * 检查本地设备位置权限
     */
    fun checkPermission(activity: AppCompatActivity, block: (Boolean, AMapLocation?) -> Unit) {
        AMapLocationClient.updatePrivacyShow(activity.applicationContext, true, true)
        AMapLocationClient.updatePrivacyAgree(activity.applicationContext, true)
        //检查权限
        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)) {
            //有权限
            activity.location {
                block.invoke(true, it)
            }
        } else {
            // 无权限（用户未拒绝）
            if (::resultHandler.isInitialized) {
                mCallPermissionListener = object : CallPermissionListener {
                    override fun onCallPermission(isGrant: Boolean, aMapLocation: AMapLocation?) {
                        //申请权限回调（包括：同意、拒绝）
                        block.invoke(isGrant, aMapLocation)
                    }

                }
                //申请权限
                resultHandler.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }
}

interface CallPermissionListener {
    fun onCallPermission(isGrant: Boolean, aMapLocation: AMapLocation?)
}