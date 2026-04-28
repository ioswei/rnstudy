package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CalendarAnimActivityAnimResponse(var data: CalendarAnimEntity = CalendarAnimEntity()) : SuperResponse() {

    @Serializable
    data class CalendarAnimEntity(
        var clickBeforeEffect: Int = 0,
        var clickEffect: Int = 0,
        var clickErrorEffect: Int = 0,
        var triggerArea: Int = 0,
    )


}