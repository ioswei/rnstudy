package com.sisyphe.gaea.pojo.market.response

import com.sisyphe.gaea.entity.FilterCodeEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 筛选过滤标签响应体
 */
@Serializable
data class MarketProductFilterCodesResponse(var data: MutableList<FilterCodeEntity> = mutableListOf()) : SuperResponse()