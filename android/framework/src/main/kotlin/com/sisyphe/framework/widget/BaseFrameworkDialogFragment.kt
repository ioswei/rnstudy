package com.sisyphe.framework.widget

import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.Window
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager


/**
 * DialogFragment框架
 * 解决华为手机和Vivo手机状态栏无法全部覆盖达到沉浸模式的理想效果
 * */
open class BaseFrameworkDialogFragment : DialogFragment() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen)
    }


    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val window = dialog?.window
        specialAdaptHuaWeiStatusBar(window)
    }

    fun open(fragmentManager: FragmentManager) {
        show(fragmentManager, BaseFrameworkDialogFragment::class.java.simpleName)
    }

    //华为、Vivo等手机覆盖状态栏适配方案
    private fun specialAdaptHuaWeiStatusBar(window: Window?) {
        window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        window?.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        //设置页面全屏显示
        val lp = window?.attributes
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lp?.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            //设置页面延伸到刘海区显示
            window?.attributes = lp
        }
    }

}