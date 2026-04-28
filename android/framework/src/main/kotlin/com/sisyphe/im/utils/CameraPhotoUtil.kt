package com.sisyphe.im.utils

import android.app.Activity
import com.luck.picture.lib.basic.PictureSelector
import com.luck.picture.lib.config.SelectMimeType
import com.luck.picture.lib.entity.LocalMedia
import com.luck.picture.lib.interfaces.OnResultCallbackListener

fun camera(activity: Activity, cancel: () -> Unit = {}, result: (ArrayList<LocalMedia>) -> Unit) {
    PictureSelector.create(activity)
        .openCamera(SelectMimeType.ofImage())
        .forResult(object : OnResultCallbackListener<LocalMedia> {
            override fun onResult(result: ArrayList<LocalMedia>?) {
                result(result ?: arrayListOf())
            }

            override fun onCancel() {
                cancel.invoke()
            }
        })
}

fun gallery(activity: Activity, maxSelectNum: UInt = 9u, isDisplayCamera: Boolean = true, cancel: () -> Unit = {}, result: (ArrayList<LocalMedia>) -> Unit) {
    PictureSelector.create(activity)
        .openGallery(SelectMimeType.ofImage())
        .isDisplayCamera(isDisplayCamera)
        .setMaxSelectNum(maxSelectNum.toInt())
        .setImageEngine(GalleryImageEngine.createGlideEngine())
        .forResult(object : OnResultCallbackListener<LocalMedia> {
            override fun onResult(result: java.util.ArrayList<LocalMedia>?) {
                result(result ?: arrayListOf())
            }

            override fun onCancel() {
                cancel.invoke()
            }
        })
}