package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CultureApplySuccessResponse(var data: CultureApplySuccessEntity = CultureApplySuccessEntity()) : SuperResponse() {

    @Serializable
    data class CultureApplySuccessEntity(
        var code: String = "",
        var activityName: String = "",
        var activityStartTime: String = "",
        var activityEndTime: String = "",
        var addressDetail: String = "",
        var seatType: SeatType = SeatType.NORMAL,
        var entryInstructions: String = "",
        var activityStatus: CultureDetailResponse.ActivityStatus = CultureDetailResponse.ActivityStatus.NOT_START,
        /**
         * 活动上架状态
         */
        var publishStatus: CultureDetailResponse.PublishStatus = CultureDetailResponse.PublishStatus.NOT_RELEASE,
        var verifyStatus: WriteOff = WriteOff.UN_VERIFY,

        /**
         * 是否可以取消本次活动 true 可以取消， false 不可取消
         */
        val enableCancelApply: Boolean = false
    )
}

/**
 * 座位类型
 */
enum class SeatType {

    /**
     * 无座
     */
    NORMAL,

    /**
     * 有座
     */
    SEAT,
}

/**
 * 核销状态
 */
enum class WriteOff {
    /**
     * 未核销
     */
    UN_VERIFY,

    /**
     * 取消报名
     */
    CANCELED,

    /**
     * 已核销
     */
    OVER,

}