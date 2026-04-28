package com.sisyphe.gaea.pojo.user.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.user.bean.UserIntegralRecordConversionBean
import kotlinx.serialization.Serializable

/**
 * 积分兑换记录
 */
@Serializable
data class UserIntegralRecordConversionResponse(var `data`: UserIntegralRecordConversionBean? = null) :
    SuperResponse()