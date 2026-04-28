package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页通用请求响应
 */
@Serializable
data class MarketHomeCommonResponse(var data: ArrayList<MarketHomeCommonEntity> = arrayListOf()) : SuperResponse()
