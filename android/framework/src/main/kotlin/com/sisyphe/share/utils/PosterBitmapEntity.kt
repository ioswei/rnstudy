package com.sisyphe.share.utils

import android.graphics.Bitmap


/**
 * 海报的样式
 */
data class PosterBitmapEntity(var type: PosterStyleWay = PosterStyleWay.STYLE_ONE, var bitmap: Bitmap? = null)


enum class PosterStyleWay(val type: Int) {
    STYLE_ONE(0),
    STYLE_TWO(1),
    STYLE_THREE(2),
}