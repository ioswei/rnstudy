package com.sisyphe.gaea.pojo.mirror.request

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.response.NearByShopResponse.NearByShopInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AiMirrorListRequest(
    val provinceAddressName: String = "",
    val cityAddressName: String = "",
    val spuCode: String = "",

    @SerialName("glatitude")
    val gLatitude: Double? = null,

    @SerialName("glongitude")
    val gLongitude: Double? = null,
)

@Serializable
data class AiMirrorListResponse(val data: List<NearByShopInfo> = arrayListOf()) : SuperResponse()