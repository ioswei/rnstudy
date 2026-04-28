package com.sisyphe.app.view

import android.os.Bundle
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.app.component.ReactNativeActivityComponent

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.toolkit.Router

@Route(path = Router.ReactNativeScope.HELP_FEED_BACK, name = "帮助与反馈")
class HelpFeedBackActivityForRN : ReactNativeActivityComponent() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
    }

}