package com.sisyphe.gaea.pojo.order.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Transient

@kotlinx.serialization.Serializable
@Parcelize
data class OfflineOrderDetailResponse(var data: OfflineOrderDetailEntity = OfflineOrderDetailEntity()) : SuperResponse(), Parcelable {

    @kotlinx.serialization.Serializable
    @Parcelize
    data class OfflineOrderDetailEntity(

        var appInvoiceStatus: InvoiceEntity.InvoiceStatus = InvoiceEntity.InvoiceStatus.NOT_INVOICE,

        /**
         * 订单内商品列表
         */
        var goodsList: ArrayList<OfflineOrderProductEntity> = arrayListOf(),

        /**
         * 储值卡列表
         */
        var askCardList: ArrayList<AskCardEntity> = arrayListOf(),

        /**
         * 订单内附加商品信息列表
         */
        var additionalList: ArrayList<OfflineOrderProductEntity> = arrayListOf(),

        /**
         * 订单内赠品信息列表
         */
        var giftList: ArrayList<OfflineOrderProductEntity> = arrayListOf(),

        /**
         * 取餐码（仅咖啡订单-待制作状态下展示）
         */
        var coffeeFetchNumber: String = "",

        /**
         * 下单时间
         */
        var createTime: String = "",

        /**
         * 支付时间
         */
        var payTime: String = "",

        var firstCategoryList: ArrayList<OrderProductType> = arrayListOf(),

        /**
         * 是否已经售后
         */
        var hasAfterOrder: Boolean = false,

        /**
         * 积分展示文案
         */
        var integralShowMark: String = "",

        /**
         * 订单编码
         */
        var orderCode: String = "",

        /**
         * 订单编码弹窗文案
         */
        var orderCodeShowMark: String = "",

        /**
         * 订单状态
         */
        var orderStatus: OrderStatus = OrderStatus.WAIT_PAY,

        /**
         * 订单状态已完成时展示文案
         */
        var orderStatusFinishedShowMark: String = "",

        /**
         * 订单状态标识
         */
        var orderStatusMark: String = "",

        /**
         * 订单支付信息
         */
        var payInfoList: ArrayList<PayInfoEntity> = arrayListOf(),

        /**
         * 预计获得积分
         */
        var predictIntegral: Double = 0.0,

        /**
         * 订单优惠金额
         */
        var preferentialAmount: Double = 0.0,

        /**
         * 订单优惠券优惠总金额
         */
        var preferentialCouponAmount: Double = 0.0,

        /**
         * 订单优惠明细
         */
        var preferentialDetailList: ArrayList<PreferentialDetailEntity> = arrayListOf(),

        /**
         * 站点编码
         */
        var stationCode: String = "",

        /**
         * 站点信息
         */
        @Transient
        var storeInfoEntity: StoreInfoEntity? = null,

        /**
         * 订单抹零金额
         */
        var smallChangeAmount: Double = 0.0,

        /**
         * 订单找零金额
         */
        var changeAmount: Double = 0.0,

        /**
         * 订单订金金额
         */
        var depositAmount: Double = 0.0,

        /**
         * 订金实付金额
         */
        var depositRealAmount: Double = 0.0,

        /**
         * 尾款应付金额
         */
        var tailAmount: Double = 0.0,

        /**
         * 尾款实付金额
         */
        var tailRealAmount: Double = 0.0,

        /**
         * 订单原价金额
         */
        var originalAmount: Double = 0.0,

        /**
         * 订单应付金额
         */
        @SerialName("tradeAmount")
        var totalAmount: Double = 0.0,

        /**
         * 订单实付金额
         */
        @SerialName("realAmount")
        var tradeAmount: Double = 0.0,

        /**
         * 订单商品合计金额
         */
        var tradeAmountSum: Double = 0.0,

        /**
         * 商品原价
         */
        var originalPriceTotal: Double = 0.0,

        /**
         * 订单类型
         */
        var orderType: String = OrderType.STORE_REAL_TIME_TRADING.toString(),

        /**
         * 提货码
         */
        var selfPickupFetchNumber: String = "",

        /**
         * 提货开始时间
         */
        var pickupStartTime: String = "",

        /**
         * 提货结束时间
         */
        var pickupEndTime: String = "",

        /**
         * 订单完成时间
         */
        var finishTime: String = "",

        /**
         * 尾款支付提示文案
         */
        var tailPaymentPayShowMark: String = "",

        /**
         * 提货码弹窗展示文案
         */
        var selfPickupFetchNumberShowMark: String = "",

        /**
         * 订单取消原因
         */
        var orderCancelReason: String = "",

        /**
         * 待付款倒计时
         */
        var payRemainingTime: String = "0",

    ) : Parcelable {

        @kotlinx.serialization.Serializable
        @Parcelize
        data class PreferentialDetailEntity(
            /**
             * 优惠金额
             */
            var amount: Double = 0.0,
            /**
             * 优惠类型
             */
            var discountType: DiscountType = DiscountType.MARKETING_ACTIVITY,

            /**
             * 优惠名
             */
            var name: String = "",
        ) : Parcelable {

            enum class DiscountType {
                MARKETING_ACTIVITY,
                DISCOUNT_COUPON,
                PRODUCT_PECULIAR_DISCOUNT,
                FREIGHT_PECULIAR_DISCOUNT,
                COMBO_DISCOUNT,
                FREIGHT_FREE,
                INTEGRAL_ACTIVITY,
                REACH_MINUS,
                EACH_REACH,
                COMBO_SHARE,
                DRAW_LINE_PRICE,
                EXCHANGE_PURCHASE,
                REACH_GIFT,
                COUPON_COMBO,
                EACH_REACH_GIFT,
                NORMAL_DISCOUNT_COUPON,
                FULL_PRICE_MINUS_CASH_COUPON,
                FULL_QUANTITY_DISCOUNT_COUPON,
                CASH_VOUCHER_COUPON,
                CONVERSION_COUPON,
                FIXED_QUANTITY_DISCOUNT,
                FULL_QUANTITY_FREE
            }
        }

        /**
         * 获取订单类型
         */
        fun getOrderType(): OrderType {
            return when(orderType) {
                OrderType.ONLINE_RETAIL.toString() -> OrderType.ONLINE_RETAIL
                OrderType.STORE_LIGHT_FOOD.toString() -> OrderType.STORE_LIGHT_FOOD
                OrderType.STORE_REAL_TIME_TRADING.toString() -> OrderType.STORE_REAL_TIME_TRADING
                OrderType.VIRTUAL_GOODS_TRADING.toString() -> OrderType.VIRTUAL_GOODS_TRADING
                OrderType.ONLINE_PRE_SALES.toString() -> OrderType.ONLINE_PRE_SALES
                OrderType.PAY_DIFFERENCE.toString() -> OrderType.PAY_DIFFERENCE
                OrderType.PRE_SALE_SELF_PICKUP.toString() -> OrderType.PRE_SALE_SELF_PICKUP
                OrderType.FLASH_KILLING.toString() -> OrderType.FLASH_KILLING
                else -> OrderType.STORE_REAL_TIME_TRADING
            }
        }

    }

    /**
     * 线下单支付/退款方式
     */
    @kotlinx.serialization.Serializable
    @Parcelize
    data class PayInfoEntity(
        var amount: Double = 0.0,
        var cardCode: String = "",
        var name: String = ""
    ) : Parcelable
}