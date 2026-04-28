package com.sisyphe.framework

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * 网络可用性检测
 */
fun Context?.networkAvailable(): Boolean {
    return try {
        val connectManager = this?.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager?
        val network = connectManager?.activeNetwork
        val networkCapabilities = connectManager?.getNetworkCapabilities(network)
        true == networkCapabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (ex: Exception) {
        false
    }
}