package com.sisyphe.market.activity.view

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.AppBarLayout


class RecyclerViewBehavior(context: Context?, attrs: AttributeSet?) : AppBarLayout.ScrollingViewBehavior(context, attrs) {
    private var mRecyclerView: RecyclerView? = null

    override fun onInterceptTouchEvent(parent: CoordinatorLayout, child: View, ev: MotionEvent): Boolean {
        when (ev.action) {
            MotionEvent.ACTION_DOWN -> {
                if (!onTouchedSelf(child, ev)) {
                    (mRecyclerView ?: getNestedScrollingChild(child))?.let {
                        it.stopNestedScroll()
                        it.stopScroll()
                        mRecyclerView = it
                    }
                }
            }
        }
        return super.onInterceptTouchEvent(parent, child, ev)
    }

    private fun onTouchedSelf(view: View, ev: MotionEvent): Boolean {
        val selfRect = IntArray(2)
        view.getLocationOnScreen(selfRect)
        return ev.rawY > selfRect[1]
    }

    private fun getNestedScrollingChild(parentView: View?): RecyclerView? {
        when (parentView) {
            is RecyclerView -> {
                return parentView
            }

            is ViewGroup -> {
                for (index in 0 until parentView.childCount) {
                    (parentView.getChildAt(index) as? ViewGroup)?.let {
                        getNestedScrollingChild(it)?.let { recyclerView ->
                            return recyclerView
                        }
                    }
                }
                return null
            }

            else -> {
                return null
            }
        }
    }
}