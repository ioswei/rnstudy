package com.sisyphe.gaea.pojo.valuecard.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 是否开启亲情卡
 */
@Serializable
data class FamilyCardEnableResponse(var data: Boolean = false) : SuperResponse()
