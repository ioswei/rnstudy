package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.view.View
import android.widget.TextView
import androidx.fragment.app.FragmentManager
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.SimpleTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.sisyphe.framework.R
import com.sisyphe.framework.manager.PhotoManager
import com.sisyphe.toolkit.roundDp
import com.sisyphe.toolkit.toast
import java.text.SimpleDateFormat
import java.util.*

/**
 *Created by chm
 *on 2021/3/17
 */
class BottomSheetSaveImage {
    companion object {
        fun saveImageShow(context: Context, imageUrl: String, superFragmentManager: FragmentManager) {
            SisypheBottomSheetDialog<Unit>(
                mHeight = 400f.roundDp(),
                layoutRes = R.layout.lib_framework_dialog_save_image
            ) { _: Unit?, view: View, dialogFragment: BottomSheetDialogFragment ->
                view.findViewById<TextView>(R.id.lib_framework_dialog_image_save_commit).setOnClickListener {
                    if (imageUrl.isNullOrEmpty()) {
                        context.applicationContext.toast("图片不存在,无法保存")
                        dialogFragment.dismiss()
                        return@setOnClickListener
                    }
                    val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA)
                    Glide.with(context)
                        .asBitmap()
                        .load(imageUrl)
                        .into(object : SimpleTarget<Bitmap?>() {
                            override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap?>?) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                    PhotoManager.saveImage2Gallery(context, resource, "Sisyphe_" + sdf.format(System.currentTimeMillis()))
                                } else {
                                    PhotoManager.saveBmp2Gallery(context, resource, "Sisyphe_" + sdf.format(System.currentTimeMillis()))
                                }
                                dialogFragment.dismiss()
                            }
                        })
                }
                view.findViewById<TextView>(R.id.lib_framework_dialog_image_save_cancel).setOnClickListener {
                    dialogFragment.dismiss()
                }
            }.open(superFragmentManager)
        }
    }
}