package com.sisyphe.framework.dialog

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import com.sisyphe.framework.R

object BasisLoadingDialog {

    private var dialog: AlertDialog? = null
    fun show(context: Context) {
        dismiss() // 先关闭任何已存在的对话框

        // 创建一个AlertDialog
        val builder = AlertDialog.Builder(context)
        // 确定对话框不能被取消
        builder.setCancelable(false)

        // 使用LayoutInflater来加载布局
        val inflater = context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val view = inflater.inflate(R.layout.lib_framework_basis_dialog_view, null)
        builder.setView(view)

        dialog = builder.create()

        // 设置Dialog的窗口尺寸
        dialog?.window?.apply {
            // 设置背景透明，这样我们设置的布局大小就会生效
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            // 设置对话框的尺寸
            setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            // 设置对话框在屏幕中的位置，如果需要的话
            setGravity(Gravity.CENTER)
        }

        dialog?.show()
    }

    fun dismiss() {
        dialog?.dismiss()
        dialog = null
    }
}