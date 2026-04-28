package com.sisyphe.login.util

import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import java.math.BigDecimal


internal class PixelUtils {
    companion object {

        fun dealLowResolution(): BigDecimal {
            val width = screenWidth
            val height = screenHeight
            return BigDecimal(width).divide(BigDecimal(height), 2, BigDecimal.ROUND_HALF_UP)
        }

    }

}