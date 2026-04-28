package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class SpecialCalendarListResponse(var data: MutableList<SpecialDayEntity> = mutableListOf()) : SuperResponse() {

    @Serializable
    data class SpecialDayEntity(
        var id: Int = 0,
        var calendarDate: Long = 0L,
        var specialDay: String = "",
        var whetherThereIsSpecialDay: Boolean = false,
    )
}