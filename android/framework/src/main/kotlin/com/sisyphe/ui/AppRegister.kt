package com.sisyphe.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sisyphe.authorization.Authorization
import com.tencent.mm.opensdk.openapi.WXAPIFactory

class AppRegister : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        val api = WXAPIFactory.createWXAPI(context, null, false)
        api.registerApp(Authorization.WECHAT_APPID)
    }
}