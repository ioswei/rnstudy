package com.sisyphe.share.listener

import android.graphics.Bitmap

interface ClickShareListener {

    fun onShareToWx(bitmap: Bitmap?) {}
    fun onShareToFr(bitmap: Bitmap?) {}
    fun onShareToWb(bitmap: Bitmap?) {}
    fun onShareToDw(bitmap: Bitmap?) {}
}