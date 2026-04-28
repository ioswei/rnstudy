package com.sisyphe.gaea.pojo.user.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


/**
 * 查询转赠记录数据实体
 */
@Serializable
data class GiftRecordResponse(
    var data: PageEntity<GiftRecord> = PageEntity()
) : SuperResponse()

@Serializable
@Parcelize
data class GiftRecord(

    /**
     * 取消发起赠送时间
     */
    var cancelSendTime: String = "",

    /**
     * 创建时间
     */
    var createTime: String = "",

    /**
     * 赠送记录ID
     */
    var donateId: String = "",

    /**
     * 赠送状态 DONATE_RECEIVE(1, "待领取"),\n DONATE_SUCCESS(2, "已赠送"),\n DONATE_CANCEL(3, "已取消"),\n EXPIRED(4, "已过期");,可用值:DONATE_RECEIVE,DONATE_SUCCESS,DONATE_CANCEL,EXPIRED
     */
    var donateStatus: String = "",

    /**
     * 失效时间
     */
    var expireTime: String = "",

    /**
     * 	领取时间
     */
    var receiveTime: String = "",

    /**
     * 受赠送用户id
     */
    var receiveUserId: String = "",

    /**
     * 受赠送用户昵称
     */
    var receiveUserName: String = "",

    /**
     * 受赠送用户手机
     */
    var receiveUserPhone: String = "",

    /**
     * 发起赠送时间
     */
    var sendTime: String = "",

    /**
     * 赠送用户id
     */
    var sendUserId: String = "",

    /**
     * 赠送用户昵称
     */
    var sendUserName: String = "",

    /**
     * 赠送用户手机
     */
    var sendUserPhone: String = "",

    /**
     * 会员优惠券信息(列表数据，展示用不到，不做解析)
     */
    var memberCouponInfoDTO: GiftRecordCoupon? = null,

    /**
     * 分享链接
     */
    var shareLink:String = "",

) : Parcelable

/**
 * 会员优惠券信息(数据不做全部解析)
 */
@Serializable
@Parcelize
data class GiftRecordCoupon(

    /**
     * 券名称
     */
    var visibleName: String = "",
) : Parcelable