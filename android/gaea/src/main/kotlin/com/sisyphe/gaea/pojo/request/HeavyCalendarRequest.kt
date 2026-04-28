package com.sisyphe.gaea.pojo.request

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class HeavyCalendarRequest(
    val categoryId: Int? = null,
    val dateMonth: String
)

@Serializable
data class HeavyCalendarResponse(val data: HeavyCalendarEntity = HeavyCalendarEntity()) : SuperResponse() {

    @Serializable
    data class HeavyCalendarEntity(
        val minDate: String = "99",
        val maxDate: String = "99",
        val list: List<HeavyCalendar> = arrayListOf()
    ) {

        @Serializable
        data class HeavyCalendar(
            val countNum: Int = 0,
            val releaseCalendarId: Int = 0,
            val releaseDate: String = "",
            val releaseTag: String = "",
        )
    }
}