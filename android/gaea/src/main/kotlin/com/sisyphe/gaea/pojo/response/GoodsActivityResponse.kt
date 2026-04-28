package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 活动详情
 */
@Serializable
data class GoodsActivityResponse(var data: GoodsActivityEntity? = null) : SuperResponse()