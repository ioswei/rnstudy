package com.sisyphe.framework.event

import com.sisyphe.gaea.entity.GoodsEntity
import java.util.UUID

class ProductDetailGoodsEvent(var goodsEntity: GoodsEntity?, var uuid: String? = null)
