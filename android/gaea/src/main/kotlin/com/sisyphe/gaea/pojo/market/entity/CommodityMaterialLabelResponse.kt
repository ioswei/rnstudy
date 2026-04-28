package com.sisyphe.gaea.pojo.market.entity

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity.CommodityLabelEntity
import kotlinx.serialization.Serializable

@Serializable
data class CommodityMaterialLabelResponse(
    var data: CommodityLabelEntity? = null
) : SuperResponse()