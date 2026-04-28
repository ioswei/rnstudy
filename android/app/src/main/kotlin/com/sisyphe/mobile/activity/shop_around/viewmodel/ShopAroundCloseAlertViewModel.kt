package com.sisyphe.mobile.activity.shop_around.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel

/**
 * Ai 模式弹窗
 */
class ShopAroundCloseAlertViewModel(
    application: Application,
) : AndroidViewModel(application) {

    var countTime = mutableStateOf(3L)

}