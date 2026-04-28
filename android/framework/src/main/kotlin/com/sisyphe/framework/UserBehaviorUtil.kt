package com.sisyphe.framework

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast

/**
 *Created by chm
 *on 2021/2/18
 */
object UserBehaviorUtil {

    const val BEHAVIOR_ORDER = "BEHAVIOR_ORDER"
    const val BEHAVIOR_COMMENT = "BEHAVIOR_COMMENT"

    private var behaviors: MutableList<String> = mutableListOf()

    fun setUserBehaviors(list: MutableList<String>) {
        behaviors = list
    }

    /**
     * 判断是否被禁用功能
     */
    fun getForbiddenBehavior(behavior: String): Boolean {
        var isForbidden = false
        if (behaviors.size > 0) {
            for (str: String in behaviors) {
                if (str == behavior) {
                    isForbidden = true
                    break
                }
            }
        }
        return isForbidden
    }


    /**
     * 居中展示toast
     */
    fun showCenterBlackToast(str: String, context: Context) {
        val view = LayoutInflater.from(context).inflate(R.layout.lib_framework_center_black_toast_layout, null)
        val textView = view.findViewById<TextView>(R.id.lib_framework_center_black_toast_text)
        textView.text = str
        val toast = Toast(context)
        toast.apply {
            setGravity(Gravity.CENTER, 0, 0)
            duration = Toast.LENGTH_SHORT
            setView(view)
            show()
        }
    }
}