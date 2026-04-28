package com.sisyphe.gaea.pojo.user.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class STTTokenResponse(val data: STTTokenEntity = STTTokenEntity()) : SuperResponse() {

    @Serializable
    data class STTTokenEntity(
        val token: String = "",
        val expireTime: Long = 0L,
    )
}