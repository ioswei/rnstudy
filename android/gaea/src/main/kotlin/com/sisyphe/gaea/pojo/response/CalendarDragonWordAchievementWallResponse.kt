package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CalendarDragonWordAchievementWallResponse(var data: List<CalendarDragonWordAchievementWallEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    data class CalendarDragonWordAchievementWallEntity(
        var calendarDate: String = "",
        var litUpTime: String = "",
        var shengxiaoUrl: String = "",
        var litUpTimeFormat: String = "",
    )
}