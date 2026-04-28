package com.sisyphe.gaea.pojo.order.response

import com.sisyphe.gaea.entity.OrderProductEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ApplyAfterSaleReversedCalculateProductResponse(var `data`: Data?) : SuperResponse() {

    @Serializable
    data class Data(
        /**
         * 赠品信息
         */
        var detailList: MutableList<DataDTO> = mutableListOf(),
        /**
         * 预计退款金额
         */
        var predictRefundAmount: String = "",
        /**
         * 编辑申请退款金额开关. true：可编辑，false：不可编辑
         */
        var editApplyRefundAmountSwitch: Boolean = false,
    )

    @Serializable
    data class DataDTO(
        /**
         * 本次回退数量
         */
        var currentReturnAmount: Int = 0,
        /**
         * 商品明细id（赠品有此id，激励无此id）
         */
        var orderDetailId: String = "",
        /**
         * 商品数量
         */
        var productTotalAmount: Int = 0,
        /**
         * 商品类型 GIVE_AWAY=赠品、COUPON=发券、EACH_REACH_GIFT=每满赠商品、REACH_GIFT=满赠商品
         */
        var productType: String = "",
        /**
         * 可售后数量
         */
        var returnableAmount: Int = 0,
        /**
         * 商品明细
         */
        var orderDetailV2DTO: OrderProductEntity = OrderProductEntity()
    )
}