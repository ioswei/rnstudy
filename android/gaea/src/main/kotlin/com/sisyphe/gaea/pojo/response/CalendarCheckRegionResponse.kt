package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CalendarCheckRegionResponse(var data: CalendarCheckRegionResponseEntity = CalendarCheckRegionResponseEntity()) : SuperResponse() {

    @Serializable
    data class CalendarCheckRegionResponseEntity(
        var activityId: Int = 0,
        var isShow: Boolean = false,
    )
}