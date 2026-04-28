package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 电子卡列表
 */
@Serializable
@Parcelize
data class ECardListEntity(
    /**
     * 凭证编码
     */
    var certificateCode: String? = "",
    /**
     * 电子卡详情
     */
    var certificateDetailResVo: StoredValueCardEntity? = null,
    /**
     * 凭证类型:ENTITY_CARD-实体卡,ELECTRONIC_CARD-电子卡,可用值:ENTITY_CARD,ELECTRONIC_CARD
     */
    var certificateType: String? = "",
    /**
     * 订单编码
     */
    var orderCode: String? = "",
    /**
     * 履约时间
     */
    var promiseTime: String? = "",
    /**
     * 是否删除
     */
    var signDelete: String? = "",
    /**
     * 充值金额
     */
    var topUpAmount: String? = "",
    /**
     * 用户编码
     */
    var userCode: String? = "",

    ) : Parcelable