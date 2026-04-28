package com.sisyphe.market.event


/**
 * 通屏式颜色事件
 * 类型:
 * 0展台式
 * 1通屏式
 */
data class MarketThemeColorEvent(val bannerType: Int, val themeColor: Int)