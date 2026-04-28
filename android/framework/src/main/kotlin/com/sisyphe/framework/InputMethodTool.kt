package com.sisyphe.framework

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager

/**
 * 键盘管理工具
 */
class InputMethodTool {

    companion object {

        /**
         * 显示软键盘
         *
         * @param context
         */
        fun showSoftInput(context: Context) {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager // 显示软键盘
            imm.toggleSoftInput(0, InputMethodManager.HIDE_NOT_ALWAYS)
        }

        /**
         * 显示软键盘
         *
         * @param context
         */
        fun showSoftInput(context: Context, view: View?) {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager // 显示软键盘
            imm.showSoftInput(view, 0)
        }

        /**
         * 隐藏软键盘
         *
         * @param context
         * @param view
         */
        fun hideSoftInput(context: Context, view: View) {
            // 使失去焦点
            view.clearFocus()

            val immHide = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager // 隐藏软键盘
            immHide.hideSoftInputFromWindow(view.windowToken, 0)
        }

    }
}