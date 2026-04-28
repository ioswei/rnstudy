package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CheckHeavyWantedStatusResponse(val data: List<CheckHeavyWantedStatusEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    data class CheckHeavyWantedStatusEntity(
        /**
         * 发售日历Id
         */
        var releaseCalendarId: Int = 0,

        /**
         * 想要状态
         */
        var wanted: Boolean = false,

        /**
         * 想要人数
         */
        var wantedNum: Int = 0,

        /**
         * 想要人数头像
         */
        var wantedAvatarUrl: List<HeavyProductListResponse.HeavyProductListEntity.HeavyProductEntity.WantedAvatarEntity> = arrayListOf()
    )
}