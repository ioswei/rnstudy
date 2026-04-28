package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class PresaleRemindResponse(var data: Boolean = false) : SuperResponse()