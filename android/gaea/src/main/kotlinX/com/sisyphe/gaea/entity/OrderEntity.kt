package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 订单实体
 */
@Serializable
@Parcelize
class OrderEntity(
    /**
     * 是否展示退款退积分信息
     */
    var showRefundInfo: Boolean = false,
    /**
     * 订单主要信息V2
     */
    var orderMainInfoDTO: OrderEntity? = null,
    /**
     * 创建时间
     */
    var createTime: String? = null,
    /**
     * 支付时间
     */
    var payTime: String? = null,
    /**
     * 备注
     */
    var memo: String? = null,
    /**
     * 商品列表
     */
    var detailList: ArrayList<GoodsSkuEntity> = arrayListOf(),
    /**
     * 换货售后
     */
    var detailsDTOList: MutableList<AppOrderDeliveryDetailsEntity> = mutableListOf(),
    /**
     * 完结时间
     */
    var finishTime: String? = null,
    /**
     * 客户端逻辑删除标识0:未删除;1:已删除
     */
    var isDeletedClient: Int? = 0,
    /**
     * 是否拆了单0:未拆单;1:已拆单
     */
    var isSplit: Int = 0,
    /**
     * 会员code
     */
    var memberCode: String? = null,
    /**
     * 订单编号
     */
    var orderCode: String = "",
    /**
     * 订单状态1:待付款;2:待发货;3:已部分发货;4:待收货;5:交易成功;6:交易取消;7:退款中
     * 售后订单状态 1 待退款审核， 2 待退货审核， 3 待退货寄回， 4 待退货确认， 5 退款中， 6 售后成功， 7 售后失败， 8 售后取消, 12 待仓库收货(处理成待退货确认),15:待换货审核; 16:待换货寄回; 17:待仓库发货;18:已部分发货;19:待用户收货
     */
    var orderStatus: Int = 0,
    /**
     * 订单类型,可用值:ONLINE_RETAIL,STORE_LIGHT_FOOD,STORE_REAL_TIME_TRADING,VIRTUAL_GOODS_TRADING,ONLINE_PRE_SALES,PAY_DIFFERENCE(补差价订单),PRE_SALE_SELF_PICKUP(预售自提)
     */
    var orderType: String? = null,
    /**
     * 订单状态文案
     */
    var orderStatusMark: String? = null,
    /**
     * 订单状态描述
     */
    var orderStatusShowMark: String? = null,
    /**
     * 预售标识 1无预售商品 2存在部分预售商品 3全部是预售商品
     */
    var presellFlag: Int = 0,
    /**
     * 预售订单预计发货时间
     */
    var estimatedDeliveryTime: String? = null,
    /**
     * 预计发货时间描述
     */
    var estimatedDeliveryTimeDesc: String? = null,
    /**
     * 系统自动取消间隔时间（单位：毫秒）
     */
    var systemCancelDuration: String? = null,

    /**
     * 订单金额
     */
    var totalAmount: String? = null,
    /**
     * 应收金额
     */
    var tradeAmount: String? = null,
    /**
     * 发票信息
     */
    var invoiceDTO: InvoiceEntity? = null,
    /**
     * 用户能否延长收货时间 0不能 1能
     */
    var userCanExtendReceiptTime: Int = 0,

    /**
     * 实际运费退款金额
     */
    var afterSaleRefundAmount: Double = 0.0,
    /**
     * 是否隐藏申请售后
     */
    var hideAfterSale: Int? = -1,
    /**
     * 实际获得积分
     */
    var actualIntegral: String? = null,
    /**
     * 预计获得积分
     */
    var predictIntegral: String? = null,
    /**
     * 取消原因
     */
    var cancelReason: String? = "",
    /**
     * 运费
     */
    var freightAmount: Double = 0.0,
    /**
     * 积分到期时间
     */
    var expireTime: String = "",
    /**
     * 满减后运费=运费-运费优惠金额）
     */
    var freightAfterFullReduction: Double = 0.0,
    /**
     * 实际支付运费=运费-(运费特殊优惠金额+运费优惠金额)
     */
    var actualPayFreight: String? = null,
    /**
     * 发票状态1:未申请;2:待开票;3:已开票;4:有红冲;5:已取消
     */
    var invoiceStatus: Int? = 0,
    /**
     * 是否存在售后标识 0:否 1:是
     */
    var isAfterSales: Int? = 0,
    /**
     * 支付方式编码 支付宝：C030；微信：C031
     */
    var payMethodCode: String? = null,
    /**
     * 支付方式名称
     */
    var payMethodName: String? = null,
    /**
     * 用户手机号
     */
    var phone: String? = null,
    /**
     * 优惠金额
     */
    var discountAmount: Double? = 0.0,
    /**
     * 运费优惠金额
     */
    var freightDiscountAmount: Double? = 0.0,
    /**
     * 运费特殊优惠金额
     */
    var freightPeculiarDiscount: Double? = 0.0,
    /**
     * 商品特殊优惠金额
     */
    var productPeculiarDiscount: Double = 0.0,
    /**
     * 自动收货倒计时
     */
    var receiptRemainingTime: String? = null,
    /**
     * 物流信息
     */
    var logisticsList: MutableList<LogisticsEntity>? = null,
    /**
     * 收获地址信息
     */
    var orderConsigneeInfo: AddressEntity? = null,
    /**
     * 订单商品明细（未发货）
     */
    var unDeliverOrderDetail: ArrayList<SkuEntity> = arrayListOf(),
    /**
     * 订单商品明细（未发货已取消）
     */
    var unDeliverCancelOrderDetail: ArrayList<SkuEntity> = arrayListOf(),
    /**
     * 订单详细记录
     */
    var orderInfo: OrderEntity? = null,
    /**
     * 售后单编号
     */
    var afterSaleOrderCode: String? = null,
    /**
     * 售后类型 1 退款， 2 退货
     */
    var afterSaleType: Int = 0,
    /**
     * 申请运费退款金额
     */
    var applyFreightRefundAmount: Double = 0.0,
    /**
     * 申请的商品退款金额
     */
    var applyProductRefundAmount: Double = 0.0,
    /**
     * 实际商品退款金额
     */
    var actualProductRefundAmount: Double = 0.0,
    /**
     * 实际运费退款金额
     */
    var actualFreightRefundAmount: Double = 0.0,
    /**
     * 实际退回积分
     */
    var consumeIntegralAmount: Double = 0.0,
    /**
     * 实际总退款金额（含运费）
     */
    var actualTotalRefundAmount: Double = 0.0,

    var orderNodes: MutableList<OrderStateEntity?>? = null,
    /**
     * 售后描述
     */
    var description: String? = null,
    /**
     * 售后失败原因
     */
    var failReason: String? = null,
    var isAuditAfterFailure: Boolean = false,
    /**
     * 是否超过售后期限
     */
    var isAfterSaleTimeLimit: Boolean = false,
    var evidenceImageUrls: MutableList<String>? = mutableListOf(),
    /**
     * 售后原因
     */
    var reason: String? = null,
    /**
     * 售后原因编码
     */
    var reasonCode: String? = null,
    /**
     * 原订单编号
     */
    var sourceOrderCode: String = "",
    /**
     * 下单时间
     */
    var orderCreateTime: String? = null,
    /**
     * 省/市/区地址
     */
    var shortAddress: String? = null,
    /**
     * 地址
     */
    var address: String? = null,
    /**
     * 收件人
     */
    var consignee: String? = null,
    /**
     * 电话
     */
    var consigneePhone: String? = null,
    /**
     * 是否能在线开票
     */
    var invoiceOnline: Boolean? = true,
    /**
     * 交易模式
     * 可用值:RETAIL,INTEGRAL_EXCHANGE,TAK_OUT,WHOLESALE,WHOLE_SELL,SECKILL,ECP,EEP
     */
    var tradeModel: String? = TradeModel.RETAIL.name,

    /**
     * 预售类型
     * FULL_PAYMENT(1, "全款"),
     * DEPOSIT(2, "订金加尾款");
     */
    var preSaleType: String = "",
    /**
     *订金应付
     */
    var depositTotalAmount: Double = 0.0,
    /**
     * 尾款应付
     */
    var balanceTotalAmount: Double = 0.0,
    /**
     * 支付状态 0=待支付、1=成功、2=失败、3=已取消
     */
    var payStatus: Int = 0,

    ) : Parcelable {

    /**
     * 待付款倒计时
     */
    var payRemainingTime: String = "0"
        get() {
            return if (field.isNullOrEmpty()) "0" else field
        }

    /**
     * 交易模式
     */
    enum class TradeModel(val describe: String) {
        RETAIL(""),
        INTEGRAL_EXCHANGE(""),
        TAK_OUT(""),
        WHOLESALE(""),
        WHOLE_SELL(""),
        SECKILL("秒杀"),
        ECP(""),
        EEP(""),
    }
}