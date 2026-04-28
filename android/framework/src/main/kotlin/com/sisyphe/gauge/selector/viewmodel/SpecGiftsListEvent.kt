package com.sisyphe.gauge.selector.viewmodel

import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity

data class SpecGiftsListEvent(
    var goodsActivityCode: String? = null,
    var skuCodes: MutableList<String>? = null,
    var goodsList: MutableList<ActivityGiftGoodsEntity>? = null,
)
