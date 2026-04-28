package com.sisyphe.ui

import android.content.Context
import com.geetest.onelogin.config.OneLoginThemeConfig

interface OneKeyThemeConfig {

    fun config(context: Context, block: () -> Unit): OneLoginThemeConfig
}