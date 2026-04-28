package com.sisyphe.framework

import android.content.Context
import androidx.recyclerview.widget.LinearSmoothScroller

/**
 * 此函数解决直接调用ScrollToPosition滚动不到顶部的问题
 */
class LinearTopSmoothScroller(context: Context?) : LinearSmoothScroller(context) {
    override fun getVerticalSnapPreference(): Int {
        return SNAP_TO_START
    }
}