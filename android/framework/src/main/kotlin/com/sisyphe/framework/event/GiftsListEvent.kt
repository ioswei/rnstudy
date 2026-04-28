package com.sisyphe.framework.event

import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity

/**
 * 赠品列表
 */
data class GiftsListEvent(
    var goodsActivityCode: String? = null,
    var skuCodes: MutableList<String>? = null,
    var goodsList: MutableList<ActivityGiftGoodsEntity> = arrayListOf(),
)
