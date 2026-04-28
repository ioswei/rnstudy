package com.sisyphe.gaea.pojo.user.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class QueryRetainResponse(var `data`: DataBean) : SuperResponse() {
    /**
     * 用户优惠券信息
     */
    @Serializable
    data class DataBean(
        var couponsCountDTO: CouponBean? = null,
        var rightsPackages: MutableList<PackageBean> = mutableListOf(),
        var userIntegralAmountStatisticsDTO: IntegralBean? = null,
        var valueCardExists: Boolean? = false
    )

    /**
     * 用户优惠券信息
     */
    @Serializable
    data class CouponBean(
        /**
         * 已过期
         */
        var expiredSpecialPrice: Int? = 0,
        /**
         * 未使用
         */
        var unusedDiscountedPrice: Int? = 0,
        /**
         * 已使用
         */
        var usedDiscountedPrice: Int? = 0
    )

    /**
     * 用户权益包
     */
    @Serializable
    data class PackageBean(
        /**
         * 说明
         */
        var description: String? = null,
        /**
         * 名称
         */
        var name: String? = null,
        /**
         * 权益包编码
         */
        var rightsPackageCode: String? = null,
        /**
         * 状态,可用值:NORMAL,INVALID_REASON_BY_EXPIRED,REPORTED_LOST,STOP_USING,RECOVER
         */
        var status: String? = null,
        /**
         * 显示说明
         */
        var visibleDescription: String? = null
    )

    /**
     * 用户积分信息
     */
    @Serializable
    data class IntegralBean(
        /**
         * 总积分（当前有效积分+待生效积分)
         */
        var totalAmount: String? = null,
        /**
         * 当前有效积分
         */
        var validAmount: String? = null,
        /**
         * 待生效积分
         */
        var waitAmount: String? = null,
        /**
         * 本月到期积分
         */
        var willDueAmount: String? = null,
        /**
         * 本月到期时间
         */
        var willDueDate: String? = null
    )
}