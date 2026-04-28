package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商品Sku（规格）信息
 */
@Deprecated(
    message = "该字段废弃，已经合并",
    replaceWith = ReplaceWith(expression = "SkuEntity", imports = arrayOf("com.sisyphe.gaea.entity")),
    level = DeprecationLevel.WARNING
)
@Serializable
@Parcelize
data class GoodsSkuEntity(
    /**
     * sku编码
     */
    var skuCode: String = "",
    /**
     * sku名
     */
    var skuName: String = "",
    /**
     * sku主图
     */
    var imgUrl: String = "",
    /**
     * 销售价格
     */
    var salePrice: Double = 0.0,
    /**
     * 划线价
     */
    var standardPrice: Double = 0.0,
    /**
     * 主属性拼接(木-红色)
     */
    var primaryProperty: String = "",
    /**
     * 库存量
     */
    var stockAmount: Int = 0,
    /**
     * 上架状态, 2：已上架   1：上架中   0： 下架
     */
    var publishStatus: Int = -1,
    /**
     * 是否售罄   0：未售罄  1：已售罄
     */
    var soldOut: Int = -1,
    /**
     * 是否预售： 0 否； 1 是
     */
    var advanceSale: Int = 0,
    /**
     * 是否只送不卖 0否 1是
     */
    var unSale: Int? = 0,
    /**
     * 预售时间
     */
    var advanceSaleTime: String = "",
    /**
     * 数量
     */
    var amount: Int = -1,
    /**
     * 作者列表
     */
    var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),
    /**
     * 是否预售
     */
    var isPresell: Int = 0,
    /**
     * 售价
     */
    var price: Double = 0.0,
    /**
     * 出版社
     */
    var publisher: String = "",
    /**
     * sku关键属性
     */
    var skuAttribute: String = "",
    /**
     * sku图片url
     */
    var skuImageUrl: String = "",
    /**
     * sku类型 1图书 3文创
     */
    var skuType: Int = -1,

    /**
     * 售后状态 0无售后 1售后中 2已退款
     */
    var afterState: Int = -1,

    var spuCode: String = "",

    var spuName: String = "",
    /**
     * 售后数量
     */
    var afterSaleAmount: Int = 0,
    /**
     * 发货数量
     */
    var deliverAmount: Int = 0,
    /**
     * 订单明细id
     */
    var orderDetailId: String = "",
    /**
     * 原价
     */
    var originalPrice: String = "",
    /**
     * 未发货数量
     */
    var unDeliverAmount: Int = 0,

    var appSkuName: String = "",
    /**
     * 是否是赠品 0 主商品； 1 赠品
     */
    var gifts: Int = 0,
    /**
     * 商品显示名称
     */
    var appShowName: String = "",
    /**
     * 该商品是否为赠送商品： 1 是, 0 否
     */
    var isSupportPresent: Int = 0,
    /**
     * 活动编码
     */
    var activityInfoCode: String = "",
    /**
     * 优惠券活动编码
     */
    var couponActivityInfoCode: String = "",

    /**
     * 是否开售 0 未开售； 1 已开售（默认）
     */
    var onSale: Int = 1,

    /**
     * 开售时间
     */
    var onSaleTime: String = "",

    /**
     *  是否不可搜索 0:正常 1:不可搜索
     */
    var openSearch: Int? = null,
) : Parcelable