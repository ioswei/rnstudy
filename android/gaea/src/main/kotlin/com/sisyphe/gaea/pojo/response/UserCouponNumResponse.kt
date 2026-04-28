package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 用户中心优惠券数量
 */
@Serializable
data class UserCouponNumResponse(var data: DataBean?) : SuperResponse() {
    /**
     * unusedDiscountedPrice (integer, optional): 未使用优惠券张数 ,
     * usedDiscountedPrice (integer, optional): 已使用优惠券张数 ,
     * expiredSpecialPrice (integer, optional): 已过期优惠券张数
     */
    @Serializable
    data class DataBean(var unusedDiscountedPrice: Int? = 0, var usedDiscountedPrice: Int? = 0, var expiredSpecialPrice: Int? = 0)
}
