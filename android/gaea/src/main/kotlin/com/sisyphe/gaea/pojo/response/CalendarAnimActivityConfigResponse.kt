package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CalendarAnimActivityConfigResponse(var data: CalendarActivityEntity = CalendarActivityEntity()) : SuperResponse() {

    @Serializable
    data class CalendarActivityEntity(
        /**
         * 活动结束时间
         */
        var activityEndDate: String = "",
        /**
         * 活动开始时间
         */
        var activityStartDate: String = "",
        /**
         * 能否申请 true =可以  false 不可以
         */
        var canApply: Boolean = true
    )


}