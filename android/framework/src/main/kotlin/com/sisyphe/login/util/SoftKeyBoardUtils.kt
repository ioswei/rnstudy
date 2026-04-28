package com.sisyphe.login.util

import android.app.Activity
import android.content.Context.INPUT_METHOD_SERVICE
import android.graphics.Rect
import android.util.DisplayMetrics
import android.view.View
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.view.inputmethod.InputMethodManager
import com.troy.Trojan


internal class SoftKeyBoardUtils {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    /**
     * activity的根视图
     */
    private var rootView: View? = null

    /**
     * 纪录根视图的显示高度
     */
    private var rootViewVisibleHeight = 0

    private var onSoftKeyBoardChangeListener: OnSoftKeyBoardChangeListener? = null

    fun initKeyBoardListener(activity: Activity): SoftKeyBoardUtils {
        //获取activity的根视图
        rootView = activity.window.decorView
        //监听视图树中全局布局发生改变或者视图树中的某个视图的可视状态发生改变
        rootView?.viewTreeObserver?.addOnGlobalLayoutListener(OnGlobalLayoutListener { //获取当前根视图在屏幕上显示的大小
            val rect = Rect()
            rootView?.getWindowVisibleDisplayFrame(rect)
            val visibleHeight = rect.height()
            if (rootViewVisibleHeight == 0) {
                rootViewVisibleHeight = visibleHeight
                return@OnGlobalLayoutListener
            }

            //根视图显示高度没有变化，可以看作软键盘显示／隐藏状态没有改变
            if (rootViewVisibleHeight == visibleHeight) {
                return@OnGlobalLayoutListener
            }

            trojan.debug("rootViewVisibleHeight:" + rootViewVisibleHeight + " <---> visibleHeight:" + visibleHeight + " <---> rootViewVisibleHeight - visibleHeight:" + (rootViewVisibleHeight - visibleHeight) + " <---> keyBoardHeight:" + keyBoardHeight)
            //根视图显示高度变小超过?，可以看作软键盘显示了
            if (rootViewVisibleHeight - visibleHeight > keyBoardHeight) {
                if (onSoftKeyBoardChangeListener != null) {
                    onSoftKeyBoardChangeListener?.keyBoardShow(rootViewVisibleHeight - visibleHeight)
                }
                rootViewVisibleHeight = visibleHeight
                return@OnGlobalLayoutListener
            }
            //根视图显示高度变大超过?，可以看作软键盘隐藏了
            if (visibleHeight - rootViewVisibleHeight > keyBoardHeight) {
                if (onSoftKeyBoardChangeListener != null) {
                    onSoftKeyBoardChangeListener?.keyBoardHide(visibleHeight - rootViewVisibleHeight)
                }
                rootViewVisibleHeight = visibleHeight
                return@OnGlobalLayoutListener
            }
        })
        return this
    }

    fun setOnSoftKeyBoardChangeListener(onSoftKeyBoardChangeListener: OnSoftKeyBoardChangeListener) {
        this.onSoftKeyBoardChangeListener = onSoftKeyBoardChangeListener
    }


    fun removeSoftKeyboardStateListener() {
        this.onSoftKeyBoardChangeListener = null
    }

    interface OnSoftKeyBoardChangeListener {
        fun keyBoardShow(height: Int)
        fun keyBoardHide(height: Int)
    }


    companion object {
        private const val keyBoardHeight = 300
        val softKeyBoardUtils = SoftKeyBoardUtils()
        var onSoftKeyBoardChangeListener: OnSoftKeyBoardChangeListener? = null
        fun setListener(
            activity: Activity,
            onSoftKeyBoardChangeListener: OnSoftKeyBoardChangeListener
        ) {
            softKeyBoardUtils.initKeyBoardListener(activity).setOnSoftKeyBoardChangeListener(
                onSoftKeyBoardChangeListener
            )
            this.onSoftKeyBoardChangeListener = onSoftKeyBoardChangeListener
        }

        private fun screenHeight(context: Activity): Int {
            val outMetrics = DisplayMetrics()
            context.windowManager.defaultDisplay.getRealMetrics(outMetrics)
            return outMetrics.heightPixels
        }

        /**
         * 判断软键盘是否弹出
         */
        fun isShowKeyboard(activity: Activity): Boolean {
            //val decorView = activity.window.decorView
            //获取当前屏幕内容的高度
            //val screenHeight = decorView.height
            //获取View可见区域的bottom
            val rect = Rect()
            activity.window.decorView.getWindowVisibleDisplayFrame(rect);
            //DecorView即为activity的顶级view
            //decorView.getWindowVisibleDisplayFrame(rect)
            //考虑到虚拟导航栏的情况（虚拟导航栏情况下：screenHeight = rect.bottom + 虚拟导航栏高度）
            //选取screenHeight * 3 / 4 进行判断(screenHeight*2/3谷歌键盘过低导致判断误差)
            //return screenHeight * 3 / 4 > rect.bottom //反复思考还是去近似键盘高度比较合适，当前默认为可见区域之下大于300即为键盘弹出
            return screenHeight(activity) - rect.bottom > keyBoardHeight
        }

        // 隐藏软键盘
        fun hideSoftInput(context: Activity) {
            if (context != null) {
                val manager: InputMethodManager = context.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                manager.hideSoftInputFromWindow(
                    context.window.decorView.windowToken,
                    InputMethodManager.HIDE_NOT_ALWAYS
                )
            }
        }
    }
}