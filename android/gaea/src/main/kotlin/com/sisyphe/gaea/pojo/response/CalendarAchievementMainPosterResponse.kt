package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CalendarAchievementMainPosterResponse(var data: CalendarAchievementMainPosterEntity = CalendarAchievementMainPosterEntity()) : SuperResponse() {

    @Serializable
    data class CalendarAchievementMainPosterEntity(
        var linkType: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: String = "1",
        var subSkipValue: String = "",
        var topImageUrl: String = "",
    )
}