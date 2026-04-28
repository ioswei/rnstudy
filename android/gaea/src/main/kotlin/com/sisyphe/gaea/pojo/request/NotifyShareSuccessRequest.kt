package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class NotifyShareSuccessRequest(val integralTaskType: Int, val spuCode: String? = null)