package com.sisyphe.market.event

import com.sisyphe.gaea.entity.GoodsEntity

/**
 * 主题找书主题列表
 */
data class ThemeBookSearchThemeListEvent(
    var needScrollToTop: Boolean = false,
    var goodsList: MutableList<GoodsEntity>? = null,
    var categoryCode: String = "",
    var type: Int = 0,
    var sortType: Int = 0,
    var hasData: Boolean = true
)
