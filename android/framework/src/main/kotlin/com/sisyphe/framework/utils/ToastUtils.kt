package com.sisyphe.framework.utils

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import com.sisyphe.framework.R

/**
 *Created by chm
 *on 2021/1/13
 */
fun showCenterToast(context: Context, str: String?): Toast? {
    val toast = Toast.makeText(context, str, Toast.LENGTH_SHORT)
    val toastView = LayoutInflater.from(context).inflate(R.layout.lib_framework_common_toast_layout, null)
    val titleTv: TextView = toastView.findViewById(R.id.lib_framework_common_toast_title)
    titleTv.text = String.format("%s", str)
    toast.setGravity(Gravity.CENTER, 0, 0)
    toast.view = toastView
    toast.show()
    return toast
}