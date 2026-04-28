package com.sisyphe.app.view

import android.os.Bundle
import com.sisyphe.app.component.ReactNativeActivityComponent

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode

class AppActivityForRN : ReactNativeActivityComponent() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
    }

}