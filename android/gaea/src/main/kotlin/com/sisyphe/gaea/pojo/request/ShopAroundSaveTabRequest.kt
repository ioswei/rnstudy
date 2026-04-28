package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundSaveTabRequest(
    var stationCode: String = "",
    var categoryCodeList: ArrayList<String?> = arrayListOf(),
)