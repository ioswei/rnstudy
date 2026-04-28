package com.sisyphe.market.event

import com.sisyphe.toolkit.annotation.ProductType

/**
 * 图书商品规格切换事件
 */
data class ProductBookRefreshEvent(val newSkuCode: String, val newSpuCode: String, @ProductType val newSpuType: Int, val uuid: String)