package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

@Serializable
data class CampaignMirrorStoreDetailRequest(
    var glatitude: String = "",
    var glongitude: String = "",
    var id: String = "",
    /**
     * 是否已定位
     */
    var located: Boolean = true,
)