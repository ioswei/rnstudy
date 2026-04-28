package com.sisyphe.market.util

import com.sisyphe.mobile.R
import com.sisyphe.toolkit.PaletteEnum
import com.sisyphe.toolkit.getThemeColorTemplate


/**
 * 分享处理
 */
object ColorUtils {

    /**
     * 获取UGC主题色色值(榜单新书畅销)
     */
    suspend fun getNewBookCoverImageColor(url: String): Int {
        return when (url.getThemeColorTemplate()) {
            PaletteEnum.BLUE -> {
                R.drawable.lib_market_view_brand_home_new_book_fragment_blue
            }
            PaletteEnum.GREEN -> {
                R.drawable.lib_market_view_brand_home_new_book_fragment_green
            }
            PaletteEnum.PURPLE -> {
                R.drawable.lib_market_view_brand_home_new_book_fragment_purple
            }
            PaletteEnum.RED -> {
                R.drawable.lib_market_view_brand_home_new_book_fragment_red
            }
            PaletteEnum.YELLOW -> {
                R.drawable.lib_market_view_brand_home_new_book_fragment_yellow
            }
            PaletteEnum.DEFAULT -> {
                R.drawable.lib_market_view_brand_home_new_book_fragment_gray
            }
        }
    }

    /**
     * 获取UGC主题色色值(榜单分类（主题）畅销)
     */
    suspend fun getCategoryThemeCoverImageColor(url: String): Int {
        return when (url.getThemeColorTemplate()) {
            PaletteEnum.BLUE -> {
                R.drawable.lib_market_view_brand_home_category_gradient_blue
            }
            PaletteEnum.GREEN -> {
                R.drawable.lib_market_view_brand_home_category_gradient_green
            }
            PaletteEnum.PURPLE -> {
                R.drawable.lib_market_view_brand_home_category_gradient_purple
            }
            PaletteEnum.RED -> {
                R.drawable.lib_market_view_brand_home_category_gradient_red
            }
            PaletteEnum.YELLOW -> {
                R.drawable.lib_market_view_brand_home_category_gradient_yellow
            }
            PaletteEnum.DEFAULT -> {
                R.drawable.lib_market_view_brand_home_category_gradient_gray
            }
        }
    }
}
