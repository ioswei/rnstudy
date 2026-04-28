package com.sisyphe.login.widget

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.TextView
import com.sisyphe.framework.R

/**
 * 手机/微信绑定（第三方注册）
 * */
object LoginBindPhoneNotifyDialog {
    /**
     * 显示弹窗
     * */
    fun show(context: Context?, desc: String? = "该手机号已绑定其他微信账号", onClickListener: () -> Unit = {}) {
        val dialog = Dialog(context as Activity, R.style.lib_login_Dialog_Center_Screen)
        val view: View = LayoutInflater.from(context).inflate(R.layout.lib_login_dialog_simple_bottom_notify, null)
        dialog.setContentView(view)
        try {
            val parent = view.parent as ViewGroup
            parent.setBackgroundResource(android.R.color.transparent)//去掉默认的白色背景
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 按返回键是否取消
        dialog.setCancelable(true)
        val lp: WindowManager.LayoutParams? = dialog.window?.attributes
        // 设置居中
        dialog.window?.attributes?.gravity = Gravity.CENTER
        val d = context.getResources().displayMetrics // 获取屏幕宽、高用
        lp?.dimAmount = 0.6f;//外围遮罩透明度0.0f-1.0f
        lp?.width = (d.widthPixels * 0.9).toInt()
        dialog.window?.attributes = lp

        view.findViewById<TextView>(R.id.lib_login_dialog_simple_bottom_notify_content).text = desc
        view.findViewById<TextView>(R.id.lib_login_dialog_simple_bottom_notify_commit).text = "关闭"
        view.findViewById<View>(R.id.lib_login_dialog_simple_bottom_notify_commit).setOnClickListener {
            onClickListener()
            dialog.dismiss()
        }
        dialog.show()
    }
}
