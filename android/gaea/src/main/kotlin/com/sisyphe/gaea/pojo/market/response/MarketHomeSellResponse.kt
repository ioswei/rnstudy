package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeSellEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页营销（促销）楼层请求响应
 */
@Serializable
data class MarketHomeSellResponse(var data: MutableList<MarketHomeSellEntity> = mutableListOf()) : SuperResponse()
