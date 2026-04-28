package com.sisyphe.framework.view.blur.realtimeimpl

import android.content.Context
import android.graphics.Bitmap


class BlurEmpty : BlurIf {

    override fun prepare(context: Context?, buffer: Bitmap?, radius: Float): Boolean {
        return false
    }

    override fun release() {}

    override fun blur(input: Bitmap?, output: Bitmap?) {}
}
