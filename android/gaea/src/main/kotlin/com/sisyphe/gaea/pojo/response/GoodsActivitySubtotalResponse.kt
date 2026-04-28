package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 商品活动-价格统计
 */
@Serializable
data class GoodsActivitySubtotalResponse(var data: Data? = null) : SuperResponse() {

    @Serializable
    data class Data(
        /**
         * 活动参加状态,可用值:SELECTED,USABLE（已享）,SELECTABLE（未享）
         */
        var activityJoinStatus: String? = "0",
        /**
         * 当前活动组下购物车选中数量
         */
        var currentActivityGroupGoodsChoseAmount: String? = "0",
        /**
         * 优惠后金额
         */
        var afterDiscountPrice: String? = "0",
        /**
         * 已优惠金额
         */
        var discountPrice: String? = "0",
        /**
         * 享受优惠还差的数量
         */
        var insufficientAmount: String? = "0",
        /**
         * 享受优惠还差的品种数
         */
        var insufficientCategory: String? = "0",
        /**
         * 享受优惠还差的金额
         */
        var insufficientPrice: String? = "0",

        /**
         * 赠品状态 0领取赠品 1更换赠品
         */
        var giftStatus: Int? = 0,

        /**
         * 不足类型 1差钱 2差件数 3差种类
         */
        var deficiencyType: Int? = 0,

        /**
         * 已领多少件
         */
        var discountAmount: String? = "0",
    )

}