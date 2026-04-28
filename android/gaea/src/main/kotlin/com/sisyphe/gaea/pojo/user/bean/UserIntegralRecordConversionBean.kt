package com.sisyphe.gaea.pojo.user.bean

import kotlinx.serialization.Serializable

/**
 * 积分兑换记录实体
 */
@Serializable
data class UserIntegralRecordConversionBean(
    var current: Int? = 0,
    var pages: Int? = 0,
    var records: MutableList<UserIntegralOrderBean>? = mutableListOf()
)

/**
 * 积分兑换记录订单实体
 */
@Serializable
data class UserIntegralOrderBean(
    /**
     * 消耗积分数量
     */
    var consumeIntegralAmount: Double? = 0.0,

    var payRemainingTime: Long = 0L,

    var tradeAmount: Double? = 0.0,
    /**
     * 创建时间
     */
    var createTime: String? = "",
    /**
     * 积分兑换渠道,可用值:APP,RETAIL_COFFEE,RETAIL_BOOK,RETAIL_MOBILE,PSBM
     */
    var orderChannel: String? = "",
    /**
     * 订单编号
     */
    var orderCode: String? = "",
    /**
     * 站点编号
     */
    var stationCode: String? = "",
    /**
     * 站点名称
     */
    var stationName: String? = "",
    /**
     * 套餐信息
     */
    var userIntegralOrderComboInfoList: MutableList<UserIntegralOrderComboInfoBean>? = mutableListOf(),
    /**
     * 积分订单明细
     */
    var userIntegralOrderDetailDTOList: MutableList<UserIntegralOrderDetailBean>? = mutableListOf(),
    /******************************************************1.7.4新增（实物商品）*******************************************************/
    /**
     * 是否为券商品 true：是卷商品 false：不是卷商品
     */
    var isCouponProduct: Boolean = true,
    /**
     * 是单品还是套餐 true:单品 false：套餐
     */
    var isSingleCombo: Boolean = true,
    /**
     *订单状态,可用值:WAIT_PAY,WAIT_DELIVER,PART_OF_DELIVER,WAIT_RECEIVING,TRADE_SUCCEED,TRADE_CANCELED,REFUNDING,GIFT_CARD_REFUNDING
     */
    var orderStatus: String? = "",
    /**
     * 商品头图
     */
    var imgUrl: String? = "",

    /**
     * 商品头图数组
     */
    var skuImgUrlList: ArrayList<String?> = arrayListOf(),

    /**
     *商品数量
     */
    var skuCount: Int = 0


)

/**
 * 积分兑换记录订单明细实体
 */
@Serializable
data class UserIntegralOrderDetailBean(
    /**
     * 数量
     */
    var amount: Int? = 0,
    /**
     * app前端展示名称
     */
    var appShowName: String? = "",
    /**
     * 券码
     */
    var couponCode: String? = "",
    /**
     * 执行时间
     */
    var exeTime: String? = "",
    /**
     * 订单id
     */
    var orderId: String? = "",
    /**
     * sku编号
     */
    var skuCode: String? = "",
    /**
     * sku图片url
     */
    var skuImageUrl: String? = "",
    /**
     * 商品类型 SKU, PRODUCT_COMBINATION,可用值:SKU,PRODUCT_COMBINATION
     */
    var productType: String? = "",
    /**
     * 积分兑换规则ID
     */
    var ruleId: String? = "",
)

/**
 * 套餐信息
 */
@Serializable
data class UserIntegralOrderComboInfoBean(
    /**
     * 购买数量
     */
    var amount: Int? = 0,
    /**
     * 套餐编码
     */
    var comboCode: String? = "",
    /**
     * 套餐名称
     */
    var comboName: String? = "",
    /**
     * 套餐定价
     */
    var comboOriginalPrice: Double? = 0.0,
    /**
     * 套餐售价
     */
    var comboPrice: Double? = 0.0,
    /**
     * 商品图片
     */
    var goodsImage: String? = "",
    /**
     * 套餐ID
     */
    var id: String? = "",
    /**
     * 商品类型 SKU, PRODUCT_COMBINATION,可用值:SKU,PRODUCT_COMBINATION
     */
    var productType: String? = "",
    /**
     * 积分兑换规则ID
     */
    var ruleId: String? = "",
    /**
     * 套餐详情
     */
    var userIntegralOrderDetailDTOList: MutableList<UserIntegralOrderDetailBean>? = mutableListOf()
)





