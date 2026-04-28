package com.sisyphe.market.event

/**
 * 商城页根据banner切换颜色
 */
class MarketPickBannerBackgroundEvent(val position: Int, val colorVal: Int, val fontColor: Int, val noData: Boolean = false, val isEnable: Boolean = true)