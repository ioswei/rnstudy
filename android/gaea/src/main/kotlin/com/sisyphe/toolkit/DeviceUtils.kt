package com.sisyphe.toolkit

import android.os.Build

fun deviceBrand(): String {
    return String.format("%s %s", Build.BRAND, Build.MODEL)
}

fun osVersion(): String {
    return Build.VERSION.SDK_INT.osVersionName()
}

private fun Int.osVersionName(): String {
    return when (this) {
//        Build.VERSION_CODES.VANILLA_ICE_CREAM -> "Android 15"
        Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> "Android 14"
        Build.VERSION_CODES.TIRAMISU -> "Android 13"
        Build.VERSION_CODES.S_V2 -> "Android 12L"
        Build.VERSION_CODES.S -> "Android 12"
        Build.VERSION_CODES.R -> "Android 11"
        Build.VERSION_CODES.Q -> "Android 10"
        Build.VERSION_CODES.P -> "Android 9.0"
        Build.VERSION_CODES.O_MR1 -> "Android 8.1"
        Build.VERSION_CODES.O -> "Android 8.0"
        else -> "Unknown"
    }
}