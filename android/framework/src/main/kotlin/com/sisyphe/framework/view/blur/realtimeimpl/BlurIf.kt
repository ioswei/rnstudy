package com.sisyphe.framework.view.blur.realtimeimpl

import android.content.Context
import android.graphics.Bitmap


internal interface BlurIf {
    fun prepare(context: Context?, buffer: Bitmap?, radius: Float): Boolean
    fun release()
    fun blur(input: Bitmap?, output: Bitmap?)
}
