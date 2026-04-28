package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CultureShareResponse(var data: ShareBean = ShareBean()) : SuperResponse() {

    @Serializable
    data class ShareBean(
        var activityId: String = "",
        var activityName: String = "",
        var areaProvince: String = "",
        var areaCity: String = "",
        var addressDetail: String = "",
        var activityStartTime: String = "",
        var activityEndTime: String = "",
        var activityDescription: String = "",
        var placardImg: String = "",
        var h5Url: String = "",
    )
}