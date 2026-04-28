package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeBannerEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页Banner焦点图请求响应
 */
@Serializable
data class MarketHomeBannerResponse(var data: ArrayList<MarketHomeBannerEntity> = arrayListOf()) : SuperResponse()
