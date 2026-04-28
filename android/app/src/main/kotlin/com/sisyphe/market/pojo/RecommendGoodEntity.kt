package com.sisyphe.market.pojo

import com.sisyphe.gaea.entity.GoodsEntity

data class RecommendGoodEntity(var index:Int = 0,var goods:MutableList<GoodsEntity> = mutableListOf())
