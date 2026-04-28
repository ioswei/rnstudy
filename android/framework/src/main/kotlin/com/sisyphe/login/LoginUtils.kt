package com.sisyphe.login

import android.app.Application
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.login.widget.initTypeface

object LoginUtils {

    @JvmOverloads
    fun init(application: Application, debug: Boolean = false) {
        if (debug) {
            ARouter.openLog()
            ARouter.openDebug()
            ARouter.printStackTrace()
        }
        ARouter.init(application)

        initTypeface(application)
    }

}