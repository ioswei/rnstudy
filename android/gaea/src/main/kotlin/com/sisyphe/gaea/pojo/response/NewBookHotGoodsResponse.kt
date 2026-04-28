package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 新品速递人气新品商品
 */
@Serializable
data class NewBookHotGoodsResponse(var data: MutableList<GoodsEntity> = mutableListOf()) : SuperResponse()