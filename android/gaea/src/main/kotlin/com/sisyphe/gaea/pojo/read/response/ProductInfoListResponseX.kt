package com.sisyphe.gaea.pojo.read.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ProductInfoListResponseX(var data: ArrayList<GoodsEntity> = arrayListOf()) : SuperResponse()