package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 售后订单商品信息
 */
@Serializable
@Parcelize
data class OrderProductEntity(
    /**
     *app展示商品名字
     */
    var appShowName: String = "",
    /**
     * sku编码
     */
    var skuCode: String = "",
    /**
     * spu编码
     */
    var spuCode: String = "",

    /**
     * 是否只送不卖 0否 1是
     */
    var unSale: Int? = 0,
    /**
     * sku名
     */
    var skuName: String = "",
    /**
     *sku类型 1图书 3文创
     */
    var skuType: Int = 0,
    /**
     * sku图片url
     */
    var skuImageUrl: String = "",
    /**
     * 订单明细id
     */
    var id: String = "",
    /**
     * 行号集合
     */
    var mergedIds: ArrayList<String> = arrayListOf(),
    /**
     * 订单id
     */
    var orderId: String = "",
    /**
     *数量
     */
    var amount: Int = 0,
    /**
     *发货数量
     */
    var deliverAmount: Int = 0,
    /**
     *待发货数量(动态计算)
     */
    var dynamicUnDeliverAmount: Int = 0,
    /**
     *待发货数量
     */
    var unDeliverAmount: Int = 0,
    /**
     *发货状态
     * 1=已发货 满足条件（ 发货数量>0）
     * 2=未发货 满足条件（ 发货数量=0 并且 售后状态=无售后）
     * 3=取消中 满足条件（ 发货数量=0 并且 售后状态=售后中）
     * 4=取消成功 满足条件 （发货数量=0 并且 售后状态=售后成功->已退款）
     */
    var deliveryStatus: Int = 0,
    /**
     * 有效售后数量(已经申请了的)
     */
    var afterSaleAmount: Int = 0,
    /**
     * 可以售后的数量 （数量-有效售后数量）
     */
    var availableAfterSaleAmount: Int = 0,
    /**
     * 已发货-可售后的数量
     */
    var deliverAvailableAfterSaleAmount: Int = 0,
    /**
     * 未发货-可售后的数量
     */
    var notDeliverAvailableAfterSaleAmount: Int = 0,
    /**
     * 作者信息
     */
    var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),
    /**
     * 出版社
     */
    var publisher: String = "",
    /**
     * sku关键属性
     */
    var skuAttribute: String = "",
    /**
     * 售价
     */
    var price: Double = 0.0,
    /**
     * 原价
     */
    var originalPrice: String = "0.00",

    /**
     * 折后金额
     */
    var tradeAmount: String = "0.00",
    /**
     * 业务明细id 订单明细id或者售后单明细id
     */
    var businessDetailId: String = "",
    /**
     * 商品sku活动类型
     * 正常商品 NORMAL_GOODS、
     * 换购商品 REDEMPTION_GOODS、
     * 满赠商品 GIFT_GOODS、
     * 激励商品 EXCITATION_GIFT,
     * 可用值:NORMAL_GOODS,REDEMPTION_GOODS,GIFT_GOODS,EXCITATION_GIFT
     */
    var skuActivityType: String = "",

    /**
     * 是否预售 1=是 0=否
     */
    var isPresell: Int = 0,

    /**
     * 售后状态 0无售后 1售后中 2售后成功（已退款）
     */
    var afterState: Int = -1,

    /**
     * 售后订单号
     */
    var afterSaleOrderCode: String = "",

    /**
     * 正常商品：0，赠品：1
     */
    var gifts: Int = 0,
    /**
     * 本次回退数量
     */
    var currentReturnAmount: Int = 0,
    /**
     * 正常赠品 REAL_GIFT,激励-发券 COUPON,激励-赠品 GIVE_AWAY,激励-资格码 QUALIFICATION_CODE
     */
    var giftTypeEnum: String = "REAL_GIFT",
    /**
     * 套餐名称
     */
    var comboName: String? = "",
    /**
     * 预售活动id
     */
    var preSalesActivityId: String = "",
    /**
     * 预计发货时间
     */
    var estimatedDeliveryTime: String? = "",
    /**
     * 预计发货时间描述
     */
    var estimatedDeliveryTimeDesc: String? = null,
    /*************************************************以下为非服务器字段**********************************************/
    /**
     * 活动ID
     */
    var activityId: String = "",
    /**
     * 是否正常商品还是活动
     */
    var isNormal: Boolean = true,
    /**
     * 是否选中
     */
    var isChecked: Boolean = false,
    /**
     * 提交的售后数量
     */
    var quantity: Int = 1,
    /**
     * 是否为新的换购商品
     */
    var replaceGood: Boolean = false,
    /**
     *  是否不可搜索 0:正常 1:不可搜索
     */
    var openSearch: Int? = null,
    /**
     * 消耗积分
     */
    val consumeIntegralAmount: Double = 0.0,

    ) : Parcelable, Cloneable