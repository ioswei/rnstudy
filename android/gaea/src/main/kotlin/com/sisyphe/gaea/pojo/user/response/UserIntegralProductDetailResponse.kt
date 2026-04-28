package com.sisyphe.gaea.pojo.user.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.user.bean.IntegralProductInfoEntity
import kotlinx.serialization.Serializable

@Serializable
data class UserIntegralProductDetailResponse(var `data`: IntegralProductInfoEntity? = null) :
    SuperResponse()

