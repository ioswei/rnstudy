package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 亲情卡,赠送卡记录列表
 */
@Serializable
@Parcelize
data class QueryFamilyCardRecordListResponse(var data: MutableList<RecordBean> = mutableListOf()) : SuperResponse(), Parcelable {

    @Serializable
    @Parcelize
    data class RecordBean(
        /**
         * 亲情卡（主卡）卡号
         */
        var mainCertificateCode: String = "",
        /**
         * 亲情卡（副卡）卡号
         */
        var certificateCode: String = "",
        /**
         * 每日消费限额
         */
        var dailyLimitAmount: Double = 0.00,
        /**
         * 失效时间戳
         */
        var expirationTimeStamp: Long = 0L,
        /**
         * 过期时间
         */
        var expireDateTime: String = "",
        /**
         * id
         */
        var inviteId: String = "",
        /**
         * 被赠送人手机号
         */
        var phone: String = "",
        /**
         *脱敏后的手机号
         */
        var encryptPhone: String = "",
        /**
         *被赠送人手机区号
         */
        var phoneAreaCode: String = "",

        /**
         * 领取时间
         */
        var pickUpDateTime: String = "",
        /**
         * 领取状态 1 已领取 2 待领取 3 过期未领取
         */
        var status: Int = 0,
        /**
         * 分享链接
         */
        var url: String = "",
        /**
         * 是否已注销,只会在已领取状态下才可能会为True
         */
        var isWriteOff:Boolean = false,
        /**
         *用户昵称
         */
        var nickName:String="",
        /**
         *用户脱敏实名
         */
        var name:String="",
    ) : Parcelable

}