package com.sisyphe.framework.event

import com.sisyphe.toolkit.annotation.ProductType

/**
 * 商品规格切换事件
 */
data class ProductPropertiesSwitchEvent(
    val newSkuCode: String,
    val newSpuCode: String,
    @ProductType val newSpuType: Int,
    val primaryProperty: String,
    val uuid: String
)