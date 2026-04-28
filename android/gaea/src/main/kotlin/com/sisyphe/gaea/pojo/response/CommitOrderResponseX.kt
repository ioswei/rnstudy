package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 提交订单
 */
@Serializable
data class CommitOrderResponseX(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        var orderResult: OrderResultBean? = null,
        var quantityOutOfLimitList: MutableList<ProductBean>? = null,
    )

    @Serializable
    data class OrderResultBean(
        var orderBaseDTO: OrderBean? = null,
        var freightAmount: String? = null,
        var freightDiscountAmount: String? = null,
        var orderCode: String? = null,
        var orderStatus: Int? = null,
        var productDiscountAmount: String? = null,
        var totalAmount: String? = null,
        var tradeAmount: String? = null,
        /**
         * 待付款倒计时
         */
        var payRemainingTime: Long? = null,
    )

    @Serializable
    data class OrderBean(
        var freightAmount: String? = null,
        var freightDiscountAmount: String? = null,
        var orderCode: String? = null,
        var orderStatus: Int? = null,
        var productDiscountAmount: String? = null,
        var totalAmount: String? = null,
        var tradeAmount: String? = null,
        /**
         * 待付款倒计时
         */
        var payRemainingTime: Long? = null,
    )
}