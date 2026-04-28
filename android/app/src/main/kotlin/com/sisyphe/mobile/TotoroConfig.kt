package com.sisyphe.mobile

import com.sisyphe.config.SisypheConfig
import com.sisyphe.toolkit.CommonConstant
import com.totoro.annotation.TotoroConfig
import com.totoro.tracker.TotoroConfigWrapper

@TotoroConfig
class TotoroConfig : TotoroConfigWrapper {

    override fun getSinaAppId(): String {
        return CommonConstant.WEIBO_APP_ID
    }

    override fun getWechatAppId(): String {
        return CommonConstant.WX_APP_ID
    }

    override fun openDebug(): Boolean {
        return SisypheConfig.DEBUG
    }
}