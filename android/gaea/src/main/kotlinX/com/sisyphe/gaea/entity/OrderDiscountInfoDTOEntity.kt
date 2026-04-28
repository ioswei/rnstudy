package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 订单活动优惠信息
 */
@Serializable
@Parcelize
class OrderDiscountInfoDTOEntity(
    /**
     * 优惠后订单金额
     */
    var afterDiscountOrderAmount: Double = 0.00,
    /**
     * 优惠金额
     */
    var discountAmount: Double = 0.00,
    /**
     * 优惠描述
     */
    var discountDesc: String = "",
    /**
     * 优惠明细
     */
    var discountDetails: MutableList<DiscountDetailEntity>? = null,
    /**
     * 活动code
     */
    var discountId: String?,
    /**
     * 优惠实例id（比如电子优惠券的券码）
     */
    var discountInstanceId: String?,
    /**
     * 优惠类型 1= 营销活动、2= 优惠券、3= 商品特殊优惠、4= 运费特殊金额、5=套餐、6=免邮、21=满减满折、22=每满 、
     * 23=套餐共享类、24=划线价、25=换购、26=满赠、27=券包、28=每满赠、51=折扣券、52=满减券、53=满折券、54=代金券、55=兑换券
     */
    var discountType: Int = 0,
    /**
     * 订单优惠信息id
     */
    var id: String?,
    /**
     * 优惠顺序编码
     */
    var indexNum: Int = 0,
    /**
     * 优惠参加次数
     */
    var joinTimes: Int = 0,
    /**
     * 备注
     */
    var memo: String?,
) : Parcelable