package com.sisyphe.gaea.pojo.order.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.AuthorBean
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Transient

@kotlinx.serialization.Serializable
data class OfflineOrderListResponse(var data: PageEntity<OfflineOrderListEntity> = PageEntity()) : SuperResponse() {

    @kotlinx.serialization.Serializable
    data class OfflineOrderListEntity(
        /**
         * 取餐码
         */
        var coffeeFetchNumber: String = "",
        /**
         * 订单类型原始值
         */
        var firstCategoryList: ArrayList<OrderProductType> = arrayListOf(),
        /**
         * 订单商品集合
         */
        var goodsList: ArrayList<OfflineOrderProductEntity> = arrayListOf(),
        /**
         * 订单编码
         */
        var orderCode: String = "",
        /**
         * 订单编码弹窗文案
         */
        var orderCodeShowMark: String = "",
        /**
         * 订单状态原始值
         */
        var orderStatus: OrderStatus = OrderStatus.WAIT_PAY,
        /**
         * 订单状态文案
         */
        var orderStatusMark: String = "",
        /**
         * 订单类型文案
         */
        var orderTypeMark: String = "",
        /**
         * 订单商品数量
         */
        var productTotalNum: Int = 0,
        /**
         * 订单产生站点名称
         */
        var stationName: String = "",
        /**
         * 订单金额
         */
        var tradeAmount: Double = 0.0,
        /**
         * 创建时间
         */
        var createTime: String? = null,

        /**
         * 订单类型
         * 1）线上零售、2）门店轻餐饮、3）门店即时交易、4）虚拟商品交易、5）线上预售、6）补差价订单、7）预售自提
         */
        var orderType: OrderType = OrderType.DEF,

        /**
         * 提货码
         */
        var selfPickupFetchNumber: String = "",

        /**
         * 订金应付金额
         */
        var depositAmount: Double = 0.0,
        /**
         * 订金实付金额
         */
        var depositRealAmount: Double = 0.0,
        /**
         * 提货开始时间
         */
        var pickupStartTime: String = "",
        /**
         * 提货结束时间
         */
        var pickupEndTime: String = "",
        /**
         * 待付款倒计时
         */
        var payRemainingTime: Long = 0,
        /**
         * 尾款支付提示文案
         */
        var tailPaymentPayShowMark: String = "",
        /**
         * 尾款应付金额
         */
        var tailAmount: Double = 0.0,
        /**
         * 尾款实付金额
         */
        var tailRealAmount: Double = 0.0,
        /**
         * 订单完成时间
         */
        var finishTime: String = "",
        /**
         * 提货码弹窗展示文案
         */
        var selfPickupFetchNumberShowMark: String = "",
    )

}

/**
 * 订单类型枚举
 */
enum class OrderType {
    /**
     * 线上零售
     */
    ONLINE_RETAIL,

    /**
     * 门店轻餐饮
     */
    STORE_LIGHT_FOOD,

    /**
     * 门店即时交易
     */
    STORE_REAL_TIME_TRADING,

    /**
     * 虚拟商品交易
     */
    VIRTUAL_GOODS_TRADING,

    /**
     * 线上预售
     */
    ONLINE_PRE_SALES,

    /**
     * 补差价订单
     */
    PAY_DIFFERENCE,

    /**
     * 预售自提
     */
    PRE_SALE_SELF_PICKUP,

    /**
     * 缺省
     */
    DEF
}

/**
 * 订单商品类型枚举
 */
@kotlinx.serialization.Serializable
enum class OrderProductType {

    /**
     * 未定义
     */
    UNDEFINED,

    /**
     * 出版物
     */
    BK,

    /**
     * 轻餐饮
     */
    CF,

    /**
     * 文创
     */
    BA,

    /**
     * 储值卡
     */
    VC,

    /**
     * 券
     */
    CP,

    /**
     * 会员
     */
    MM,

    /**
     * 增值服务
     */
    VS,
}

/**
 * 订单状态枚举
 */
enum class OrderStatus {
    /**
     * 待付款
     */
    WAIT_PAY,

    /**
     * 待发货
     */
    WAIT_DELIVER,

    /**
     * 已部分发货
     */
    PART_OF_DELIVER,

    /**
     * 待收货
     */
    WAIT_RECEIVING,

    /**
     * 交易完成
     */
    TRADE_SUCCEED,

    /**
     * 交易取消
     */
    TRADE_CANCELED,

    /**
     * 支付退款中
     */
    REFUNDING,

    /**
     * 礼品卡退款中
     */
    GIFT_CARD_REFUNDING,

    /**
     * 待付尾款
     */
    WAIT_PAY_BALANCE,
}

@kotlinx.serialization.Serializable
@Parcelize
data class OfflineOrderProductEntity(

    /**
     * 作者列表
     */
    var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),

    var firstCategory: OrderProductType = OrderProductType.UNDEFINED,

    /**
     * 售后状态
     */
    var afterOrderStatus: AfterOrderStatus = AfterOrderStatus.DEFAULT,

    var imgUrl: String = "",

    var name: String = "",
    /**
     * 数量
     */
    var num: Int = 0,
    /**
     * 商品定价
     */
    var originalPrice: Double = 0.0,

    /**
     * 商品优惠金额
     */
    var preferentialAmount: Double = 0.0,

    /**
     * 商品应收金额
     */
    var tradeAmount: Double = 0.0,

    /**
     * 出版社名称
     */
    var publisherName: String = "",

    /**
     * 商品规格（文创）
     */
    var specsName: String = "",

    var spuCode: String = "",

    var skuCode: String = "",

    /**
     * 内容领域编码
     */
    var territoryCode: String = "",

    @Transient
    var type: Type = Type.COVER,

    /**
     *  是否不可搜索 0:正常 1:不可搜索
     */
    var openSearch: Int? = null,

    /**
     * 订单类型
     * 1）线上零售、2）门店轻餐饮、3）门店即时交易、4）虚拟商品交易、5）线上预售、6）补差价订单、7）预售自提
     */
    var orderType: OrderType = OrderType.DEF,

    /**
     * GIFT:1-赠品,EXCHANGE_PURCHASE:2-换购,EXCITATION_COUPON:3-发券激励,EXCITATION_GIFT:4-赠品激励,EXCITATION_USER:5-会员激励
     */
    var discountTag: DiscountTag? = null,
    /**
     * 图书或文创展示样式 1-图书、2-文创
     */
    var showStyleType:Int? = null,

) : Parcelable {

    enum class Type {

        /**
         * 封面
         */
        COVER,

        /**
         * 名称
         */
        TITLE
    }

    enum class AfterOrderStatus {
        WAIT_REFUND_AUDIT,
        WAIT_SALE_RETURN_AUDIT,
        WAIT_SALE_RETURN_SEND_BACK,
        WAIT_SALE_RETURN_CONFIRM,
        REFUNDING,
        AFTER_SALE_SUCCESS,
        AFTER_SALE_FAILED,
        AFTER_SALE_CANCEL,
        WITHDRAW_ING,
        CANCEL_ING,
        AFTER_SALE_WITHDRAW,
        WAIT_WAREHOUSE_RECEIVE_GOODS,
        GIFT_CARD_REFUNDING,
        PART_WAREHOUSE_RECEIVE_GOODS,
        WAIT_SALE_EXCHANGE_AUDIT,
        WAIT_SALE_EXCHANGE_SEND_BACK,
        WAIT_WAREHOUSE_DELIVER_GOODS,
        PART_OF_DELIVER,
        WAIT_RECEIVING,
        DEFAULT
    }

    enum class ButtonType {

        /**
         * 支付
         */
        PAY,

        /**
         * 订单编码
         */
        ORDER_CODE,

        /**
         * 提货码
         */
        DELIVERY_CODE,

        /**
         * 订单详情
         */
        ORDER_DETAIL,
    }

    enum class DiscountTag {
        /**
         * 1-赠品
         */
        GIFT,

        /**
         * 2-换购
         */
        EXCHANGE_PURCHASE,

        /**
         * 3-发券激励
         */
        EXCITATION_COUPON,

        /**
         * 4-赠品激励
         */
        EXCITATION_GIFT,

        /**
         * 5-会员激励
         */
        EXCITATION_USER
    }
}

@kotlinx.serialization.Serializable
@Parcelize
data class AskCardEntity(
    var amount: Double = 0.0,
    var cardCode: String = "",
    var askCardTypeName: String = "",
    var num: Int = 0,
) : Parcelable