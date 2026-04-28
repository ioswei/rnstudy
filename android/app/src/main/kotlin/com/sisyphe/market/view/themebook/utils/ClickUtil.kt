package com.sisyphe.market.view.themebook.utils

import android.os.Handler
import android.os.Looper


/**
 * 随便看看按钮
 * 是否可以再次点击
 */
class ClickUtil {

    var mHasShowRandom = false

    companion object {
        fun getInstance() = InstanceHelper.sSingle
    }


    object InstanceHelper {
        val sSingle = ClickUtil()
    }


    fun isAbleToClick(): Boolean {
        return !mHasShowRandom
    }


    /**
     * 点击动画的时候设置不能点击随便看看
     */
    fun disabledClickRandom() {
        mHasShowRandom = true
        Handler(Looper.getMainLooper()).postDelayed({
            mHasShowRandom = false
        }, 1000)
    }


}