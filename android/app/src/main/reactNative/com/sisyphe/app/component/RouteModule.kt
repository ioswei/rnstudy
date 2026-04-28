package com.sisyphe.app.component

import android.net.Uri
import android.os.Bundle
import android.util.Log
import com.alibaba.android.arouter.launcher.ARouter
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.ReadableMap
import com.sisyphe.toolkit.CommonConstant

/**
 * React Native 调用 native 路由
 */
class RouteModule(reactContext: ReactApplicationContext) : ReactContextBaseJavaModule(reactContext) {

    override fun getName(): String {
        return "Route"
    }

    @Suppress("unused")
    @ReactMethod
    fun navigate(name: String, params: ReadableMap) {
        //name 格式为v1/order/orderList，需要提取v1为version，path为name的其余部分，为/order/orderList
        val uri = Uri.parse(name)
        val version = uri.pathSegments[0]
        Log.d("TAG", "navigate: $version")
        val path = "/" + uri.pathSegments.subList(1, uri.pathSegments.size).joinToString("/")
        //params转换为bundle
        val paramsBundle = Bundle()

        params.toHashMap().forEach { (key, value) ->
            if (value is Number) {
                paramsBundle.putInt(key, value.toInt())
            } else {
                paramsBundle.putString(key, value.toString())
            }
        }

        ///这个是RN页面使用的Initial Properties
        val initialPropertiesBundle = Bundle()
        params.getMap(CommonConstant.BundleKey.INITIAL_PROPERTIES)?.toHashMap()?.forEach { (key, value) ->
            initialPropertiesBundle.putString(key, value.toString())
        }

        Log.d("TAG", "navigate: $path params: $params")

        if (!initialPropertiesBundle.isEmpty) {
            paramsBundle.putBundle(CommonConstant.BundleKey.INITIAL_PROPERTIES, initialPropertiesBundle)
        }

        ARouter
            .getInstance()
            .build(path)
            .with(paramsBundle)
            .navigation()

    }

    @Suppress("unused")
    @ReactMethod
    fun push(module: String, initialProperties: ReadableMap?) {

    }

    @Suppress("unused")
    @ReactMethod
    fun back() {
        currentActivity?.finish()
    }

}