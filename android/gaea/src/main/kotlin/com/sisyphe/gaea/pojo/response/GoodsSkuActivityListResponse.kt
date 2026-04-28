package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.GoodsActivityEntity
import kotlinx.serialization.Serializable

/**
 * 商品详情-活动列表
 */
@Serializable
data class GoodsSkuActivityListResponse(var data: DataBean) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 营销活动
         */
        var activityList: ArrayList<GoodsActivityEntity> = arrayListOf(),
        /**
         * 最优解条件活动编码，可能为null
         */
        var baseConditionCode: String = "",
        /**
         * 最优解活动折扣 , 可能为null
         */
        var baseConditionDiscount: String = "",
        /**
         * 最优券活动 , 可能为null
         */
        var baseCouponCodes: MutableList<String> = mutableListOf(),
        /**
         * 1-已领取 2-未领取/部分未领取 3-无最优
         */
        var couponHadGet: String = "",
        /**
         * 营销活动验证,不为空表示有参与次数不足的活动
         */
        var joinActivityInfoCheckList: MutableList<ActivityInfoCheckBean>? = null,

        /**
         * 单品满赠活动列表
         */
        var singleReachGiftActivityList: MutableList<GoodsActivityEntity>? = null
    )

    @Serializable
    data class ActivityInfoCheckBean(
        /**
         * 活动编码
         */
        var activityCode: String = "",
        /**
         * 用户可参加次数
         */
        var userCanJoinAmount: Int = 0,
        /**
         * 可见的活动名称
         */
        var visibleName: String = "",
    )

}