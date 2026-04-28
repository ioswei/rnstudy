package com.sisyphe.read.utils

import com.sisyphe.mobile.R
import com.sisyphe.toolkit.PaletteEnum
import com.sisyphe.toolkit.getThemeColorTemplate


/**
 * 分享处理
 */
object ColorUtils {

    /**
     * 获取UGC分享主题色色值
     */
    suspend fun getCoverImageColor(url: String): Int {
        return when (url.getThemeColorTemplate()) {
            PaletteEnum.BLUE -> {
                R.drawable.lib_read_shape_hue_blue_top
            }

            PaletteEnum.GREEN -> {
                R.drawable.lib_read_shape_hue_green_top
            }

            PaletteEnum.PURPLE -> {
                R.drawable.lib_read_shape_hue_purple_top
            }

            PaletteEnum.RED -> {
                R.drawable.lib_read_shape_hue_red_top
            }

            PaletteEnum.YELLOW -> {
                R.drawable.lib_read_shape_hue_yellow_top
            }

            PaletteEnum.DEFAULT -> {
                R.drawable.lib_read_shape_hue_gray_top
            }
        }
    }
}
