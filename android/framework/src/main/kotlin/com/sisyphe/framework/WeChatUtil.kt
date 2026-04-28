@file:JvmName("WeChatUtil")
@file:JvmMultifileClass

package com.sisyphe.framework

import android.app.Application
import com.sisyphe.toolkit.CommonConstant
import com.tencent.mm.opensdk.openapi.IWXAPI
import com.tencent.mm.opensdk.openapi.WXAPIFactory

var iWXApi: IWXAPI? = null
    private set

fun initWeChat(application: Application) {
    iWXApi = WXAPIFactory.createWXAPI(application, CommonConstant.WX_APP_ID, true).apply {
        registerApp(CommonConstant.WX_APP_ID)
    }

}