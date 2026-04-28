package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class CalendarEasterEggRecordResponse(var data: PageEntity<CalendarEasterEggRecordEntity> = PageEntity()) : SuperResponse() {

    @Serializable
    data class CalendarEasterEggRecordEntity(
        var imgUrl: String = "",
        var receiveSource: String = "",
        var receiveTime: String = "",
        var receiveTitle: String = "",
        /**
         * 1 积分； 2 券； 3 图文推荐； DIVISION 日期
         */
        var receiveType: String = "DIVISION",
        var receiveUserCode: String = "",
        var linkType: String = "",
        var skipName: String = "",
        var skipValue: String = "",
        var subSkipType: String = "",
        var subSkipValue: String = "",
    )
}