package com.sisyphe.gaea.pojo.mirror.request

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class AiLBSRequest(
    @SerialName("glongitude")
    val gLongitude: Double = 0.0,

    @SerialName("glatitude")
    val gLatitude: Double = 0.0,
)

@Serializable
data class AiLBSResponse(val data: List<AiLBSEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    data class AiLBSEntity(
        var stationCode: String = "",
        var addressDetail: String = "",
        var showName: String = "",
        var distance: Double = 0.0,

        @Transient
        var isSelected: Boolean = false
    )
}