package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
@Parcelize
data class SkuEntity(
    /**
     * sku编码
     */
    var skuCode: String = "",

    /**
     * spu编码
     */
    var spuCode: String = "",

    /**
     * 商品类型 1 图书； 3 文创
     */
    var spuType: Int = 0,

    /**
     * 商品聚合名称/购物车规格选择名称
     */
    var aggregateName: String = "",

    /**
     * 上架状态： 0 下架； 1 上架中； 2 已上架
     */
    var publishStatus: Int = 0,

    /**
     * 是否售罄 0 未售罄； 1 已售罄
     */
    var soldOut: Int = 0,

    /**
     * 库存量
     */
    var stockAmount: Int = 0,

    /**
     * 0 不可用，1可用
     */
    var centerControlAvailable:Int = 0,

    /**
     * 用户可购买数量
     */
    @Transient
    var stockAmountWithUser: Int = 0,

    /**
     * 是否删除
     */
    var isDeleted: Int = 0,

    /**
     * 限购数量： 0 不限购；>0 限购数量
     */
    var quantityLimit: Int = 0,

    /**
     * 商品开售状态： 0 未开售； 1 已开售（默认）； 2 已停售
     */
    var onSale: Int = 1,

    /**
     * 开售时间
     */
    var onSaleTime: String = "",

    /**
     * sku名
     */
    var skuName: String = "",

    /**
     * 划线价
     */
    var standardPrice: Double = 0.0,
    /**
     * 销售价格
     */
    var salePrice: Double = 0.0,

    /**
     * 是否预售： 0 否； 1 是
     */
    var advanceSale: Int = 0,

    /**
     * 预售状态 0 未开始； 1 预售中
     */
    var advanceStatus: Int = 0,
    /**
     * 预售时间
     */
    var advanceSaleTime: String = "",

    /**
     * 主属性拼接
     */
    var primaryProperty: String = "",

    /**
     * sku 主图
     */
    var imgUrl: String = "",

    /**
     * 前段展示名
     */
    var skuFrontDisplayName: String = "",

    /**
     * sku状态： 0 正常； 1 停用 2 未发布； 3 待审核； 4 审核不通过
     */
    var skuStatus: Int = 0,

    /**
     * 商品详情 H5 地址
     */
    var detailUrl: String = "",

    /**
     * 出版信息 H5
     */
    var pressInfoUrl: String = "",

    /**
     * 售后数量
     */
    var afterSaleAmount: Int = 0,

    /**
     * APP售卖渠道 0-未开启 1-开启
     */
    var appChannelOpen: Int? = 1,

    /**
     * 小程序售卖渠道 0-未开启 1-开启
     */
    var miniChannelOpen: Int? = 0,

    /**
     * 停售文案
     */
    var onSaleCopyrighting: String? = null,

    /**
     * 作者信息
     */
    @Transient
    var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),

    /**
     * 出版社信息
     */
    var pressInfo: PressEntity = PressEntity(),

    /**
     * 用户选择的数量（购物车、文章详情一键购买）
     */
    @Transient
    var count: UInt = 0u,

    /**
     * 预售id
     */
    @Transient
    var presaleId: String = "",

    /**
     *  是否不可搜索 0:正常 1:不可搜索
     */
    var openSearch: Int? = null,

    /**
     * 是否是组合商品
     */
    @Transient
    var isCombo: Boolean = false,

    ) : Parcelable