package com.sisyphe.mirror.recyclerGallery

import android.view.MotionEvent
import androidx.recyclerview.widget.RecyclerView

/**
 * 添加addOnItemTouchListener监听则关闭手动滑动功能，移除addOnItemTouchListener监听则开启手动滑动功能
 */
class RecyclerViewDisabler : RecyclerView.OnItemTouchListener {

    override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
        return true
    }

    override fun onTouchEvent(rv: RecyclerView, e: MotionEvent) {
    }

    override fun onRequestDisallowInterceptTouchEvent(disallowIntercept: Boolean) {
    }
}