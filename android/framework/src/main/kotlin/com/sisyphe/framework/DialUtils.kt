@file:JvmName("Dial")
@file:JvmMultifileClass

package com.sisyphe.framework

import android.content.Intent
import android.net.Uri
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.sisyphe.framework.view.SisypheBottomSheetDialog
import com.sisyphe.toolkit.roundDp

/**
 * 拨打电话
 * @param phoneNumber 电话号码
 * @param isNeedDialog 是否需要弹窗提示
 * @param isApplyPermission 是否需要申请权限
 */
@JvmOverloads
fun AppCompatActivity.dial(phoneNumber: String, isNeedDialog: Boolean = true, isApplyPermission: Boolean = false) {
    dial(isNeedDialog, phoneNumber)
}

private fun AppCompatActivity.dial(isNeedDialog: Boolean, phoneNumber: String) {
    if (isNeedDialog) {
        SisypheBottomSheetDialog(
            t = phoneNumber,
            mHeight = 120f.roundDp(),
            layoutRes = R.layout.lib_framework_layout_dial
        ) { phoneNum, view, that ->
            view.findViewById<TextView?>(R.id.lib_framework_layout_dial_phone_number)?.apply {
                text = String.format("%s", phoneNum)
                setOnClickListener {
                    that.dismiss()
                    startActivity(Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:$phoneNumber")
                    })
                }
            }
            view.findViewById<TextView?>(R.id.lib_framework_layout_dial_cancel_button)?.setOnClickListener { that.dismiss() }
        }.open(supportFragmentManager)
    } else {
        startActivity(Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
        })
    }
}
