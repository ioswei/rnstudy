package com.sisyphe.gaea.pojo.mirror.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class MirrorHatsuneAdResponse(var data: ArrayList<banners> = arrayListOf()) : SuperResponse() {


    @Serializable
    data class banners(
        var bannerName: String = "",
        var imgUrl: String = "",
        var linkType: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var stationCode: String = "",
        var stationName: String = "",
        var subSkipType: String = "",
        var subSkipValue: String = "",
    )
}