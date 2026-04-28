package com.sisyphe.gaea.pojo.request

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class IntegralAfterSaleRequest(
    val sourceOrderCode: String,
    var pageNum: Int = 1,
    val pageSize: Int = 10,
)

@Serializable
enum class OrderStatus(val status: Int) {
    UNKNOWN(0),
    PENDING_REFUND_REVIEW(1),
    PENDING_RETURN_REVIEW(2),
    PENDING_RETURN_SHIPMENT(3),
    PENDING_RETURN_CONFIRMATION(4),
    REFUND_IN_PROGRESS(5),
    AFTER_SALE_SUCCESS(6),
    AFTER_SALE_FAILURE(7),
    AFTER_SALE_CANCELLED(8),
    ORDER_CANCELLATION_IN_PROGRESS(9),
    AFTER_SALE_CANCELLATION_IN_PROGRESS(10),
    AFTER_SALE_WITHDRAWN(11),
    PENDING_WAREHOUSE_RECEIPT(12),
    PENDING_EXCHANGE_REVIEW(15),
    PENDING_EXCHANGE_SHIPMENT(16),
    PENDING_WAREHOUSE_SHIPMENT(17),
    PARTIALLY_SHIPPED(18),
    PENDING_USER_RECEIPT(19);

    companion object {
        private val map = entries.associateBy(OrderStatus::status)

        fun fromInt(status: Int): OrderStatus {
            return map[status] ?: UNKNOWN
        }
    }
}

@Serializable
data class IntegralAfterSaleResponse(
    val data: PageEntity<IntegralAfterSaleEntity> = PageEntity()
) : SuperResponse() {

    @Serializable
    data class IntegralAfterSaleEntity(

        /// 售后订单状态 1:待退款审核;2:待退货审核;3:待退货寄回;4:待退货确认;5:退款中;6:售后成功;7:售后失败;8:售后取消;9:撤单处理中;10:售后取消中;11:售后撤回;12:待仓库收货;15:待换货审核; 16:待换货寄回; 17:待仓库发货;18:已部分发货;19:待用户收货 integer
        val orderStatus: Int = 0,
        /**
         * 售后单状态
         */
        val orderStatusMark: String = "",
        /**
         * 售后单商品列表
         */
        val detailList: List<IntegralAfterSaleEntity> = arrayListOf(),

        /**
         * 申请运费退款金额
         */
        val applyFreightRefundAmount: Double = 0.0,

        /**
         * 售后单号
         */
        val afterSaleOrderCode: String = "",

        /**
         * 售后单创建时间
         */
        val createTime: String = "",

        /**
         * 预计退回积分
         */
        val actualRefundIntegralAmount: Double = 0.0,

        /**
         * 预计退回积分（积分售后列表）
         */
        val applyRefundIntegralAmount: Double = 0.0,

        /**
         * 预计退回运费
         */
        val actualFreightRefundAmount: Double = 0.0,

        /**
         * 积分到期时间
         */
        val expireTime: String = "",
    ) {

        @Serializable
        data class IntegralAfterSaleEntity(
            /**
             * 商品封面
             */
            val skuImageUrl: String = "",
            /**
             * 商品名称
             */
            val skuName: String = "",
            /**
             * 商品类型 1 图书； 3 文创
             */
            val skuType: Int = 1,
            /**
             * 数量
             */
            val amount: Int = 0,
            /**
             * 售后数量
             */
            val afterSaleAmount: Int = 0,
            /**
             * 实际商品退款金额
             */
            val actualRefundAmount: Double = 0.0,

            /**
             * 申请退回积分
             */
            val applyRefundIntegralAmount: Double = 0.0,
        )
    }
}