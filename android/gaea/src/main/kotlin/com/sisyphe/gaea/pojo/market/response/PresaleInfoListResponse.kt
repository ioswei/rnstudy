package com.sisyphe.gaea.pojo.market.response

import com.sisyphe.gaea.entity.PreSaleEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class PresaleInfoListResponse(var data: PreSaleEntity = PreSaleEntity()) : SuperResponse()