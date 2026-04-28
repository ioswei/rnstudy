package com.sisyphe.gaea.pojo.user.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.user.bean.IntegralConversionEntity
import kotlinx.serialization.Serializable

@Serializable
data class UserIntegralProductResponse(var `data`: IntegralConversionEntity? = null) :
    SuperResponse()
