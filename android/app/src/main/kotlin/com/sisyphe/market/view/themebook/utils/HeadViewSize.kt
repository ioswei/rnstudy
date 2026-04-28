package com.sisyphe.market.view.themebook.utils

import com.sisyphe.toolkit.roundPx

class HeadViewSize {

    /**
     * 普通按钮大小
     */
    private val BIG_SIZE = 96
    /**
     * 动画中心，用户头像按钮大小
     */
    private val CENTER_VIEW_SIZE = 68

    /**
     * 带外圈的最大按钮大小
     */
    private val CENTER_BIG_SIZE = 110

    fun getBigViewSize(): Int {
        return BIG_SIZE.roundPx()
    }

    fun getCenterViewSize(): Int {
        return CENTER_VIEW_SIZE.roundPx()
    }


    fun getCenterBigViewSize(): Int {
        return CENTER_BIG_SIZE.roundPx()
    }


    companion object {
        fun getInstance() = InstanceHelper.sSingle
    }

    object InstanceHelper {
        val sSingle = HeadViewSize()
    }

}