package com.sisyphe.framework.widget

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.OverScroller
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.google.android.material.appbar.AppBarLayout
import java.lang.reflect.Field

/**
 * 解决原生CoordinatorLayout + CollapsingToolbarLayout的抖动问题
 * 使用方法:在AppBarLayout属性中添加 app:layout_behavior="包名全路径+AppBarFixBehavior"
 */
class AppBarFixBehavior @JvmOverloads constructor(context: Context, attrs: AttributeSet) : AppBarLayout.Behavior() {
    private var isFlinging = false
    private var shouldBlockNestedScroll = false

    override fun onInterceptTouchEvent(parent: CoordinatorLayout, child: AppBarLayout, ev: MotionEvent): Boolean {
        shouldBlockNestedScroll = isFlinging
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN ->//手指触摸屏幕的时候停止fling事件
                stopAppbarLayoutFling(child)
        }
        return super.onInterceptTouchEvent(parent, child, ev)
    }

    override fun onStartNestedScroll(parent: CoordinatorLayout, child: AppBarLayout, directTargetChild: View, target: View, nestedScrollAxes: Int, type: Int): Boolean {
        stopAppbarLayoutFling(child)
        return super.onStartNestedScroll(parent, child, directTargetChild, target, nestedScrollAxes, type)
    }

    override fun onNestedPreScroll(coordinatorLayout: CoordinatorLayout, child: AppBarLayout, target: View, dx: Int, dy: Int, consumed: IntArray, type: Int) {
        //type返回1时，表示当前target处于非touch的滑动，
        //该bug的引起是因为appbar在滑动时，CoordinatorLayout内的实现NestedScrollingChild2接口的滑动
        //子类还未结束其自身的fling
        //所以这里监听子类的非touch时的滑动，然后block掉滑动事件传递给AppBarLayout
        if (type == 1) isFlinging = true

        if (!shouldBlockNestedScroll) {
            super.onNestedPreScroll(coordinatorLayout, child, target, dx, dy, consumed, type)
        }
    }

    override fun onNestedScroll(
        coordinatorLayout: CoordinatorLayout,
        child: AppBarLayout,
        target: View,
        dxConsumed: Int,
        dyConsumed: Int,
        dxUnconsumed: Int,
        dyUnconsumed: Int,
        type: Int,
        consumed: IntArray
    ) {
        if (!shouldBlockNestedScroll) {
            super.onNestedScroll(coordinatorLayout, child, target, dxConsumed, dyConsumed, dxUnconsumed, dyUnconsumed, type, consumed)
        }
    }

    override fun onStopNestedScroll(coordinatorLayout: CoordinatorLayout, abl: AppBarLayout, target: View, type: Int) {
        super.onStopNestedScroll(coordinatorLayout, abl, target, type)
        isFlinging = false
        shouldBlockNestedScroll = false
    }

    /**
     * 反射获取私有的flingRunnable 属性，考虑support 28以后变量名修改的问题
     * @return Field
     */
    @Throws(NoSuchFieldException::class)
    private fun getFlingRunnableField(): Field? {
        val superclass: Class<*>? = this.javaClass.superclass
        return try {
            // support design 27及一下版本
            var headerBehaviorType: Class<*>? = null
            if (superclass != null) {
                headerBehaviorType = superclass.superclass
            }
            headerBehaviorType?.getDeclaredField("mFlingRunnable")
        } catch (e: NoSuchFieldException) {
            e.printStackTrace()
            // 可能是28及以上版本
            val headerBehaviorType = superclass!!.superclass.superclass
            headerBehaviorType?.getDeclaredField("flingRunnable")
        }
    }

    /**
     * 反射获取私有的scroller 属性，考虑support 28以后变量名修改的问题
     * @return Field
     */
    @Throws(NoSuchFieldException::class)
    private fun getScrollerField(): Field? {
        val superclass: Class<*>? = this.javaClass.superclass
        return try {
            // support design 27及一下版本
            var headerBehaviorType: Class<*>? = null
            if (superclass != null) {
                headerBehaviorType = superclass.superclass
            }
            headerBehaviorType?.getDeclaredField("mScroller")
        } catch (ignore: NoSuchFieldException) {
            // 可能是28及以上版本
            val headerBehaviorType = superclass!!.superclass.superclass
            headerBehaviorType?.getDeclaredField("scroller")
        }
    }

    /**
     * 停止appbarLayout的fling事件
     * @param appBarLayout
     */
    private fun stopAppbarLayoutFling(appBarLayout: AppBarLayout) {
        //通过反射拿到HeaderBehavior中的flingRunnable变量
        try {
            val flingRunnableField = getFlingRunnableField()
            val flingRunnable: Runnable?
            if (flingRunnableField != null) {
                flingRunnableField.isAccessible = true
                flingRunnable = flingRunnableField[this] as Runnable?
                if (flingRunnable != null) {
                    appBarLayout.removeCallbacks(flingRunnable)
                    flingRunnableField[this] = null
                }
            }
            val scrollerField = getScrollerField()
            if (scrollerField != null) {
                scrollerField.isAccessible = true
                val overScroller = scrollerField[this] as OverScroller?
                if (overScroller != null && !overScroller.isFinished) {
                    overScroller.abortAnimation()
                }
            }
        } catch (e: NoSuchFieldException) {
            e.printStackTrace()
        } catch (e: IllegalAccessException) {
            e.printStackTrace()
        }
    }
}