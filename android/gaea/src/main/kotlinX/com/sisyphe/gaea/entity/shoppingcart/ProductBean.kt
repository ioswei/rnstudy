package com.sisyphe.gaea.entity.shoppingcart

import android.os.Parcelable
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsAggEntity
import com.sisyphe.gaea.entity.PressEntity
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.toolkit.BigDecimalUtils
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient


/**
 * 购物车，商品信息（包括活动商品）
 * 上级实体：ProductEntity
 */
@Serializable
@Parcelize
data class ProductBean(
    /**
     * 购物车ID（购物车列表返回）
     */
    var id: String = "",
    /**
     * 购物车ID（优惠券列表返回）
     */
    var cartId: String = "",
    /**
     * spu name
     */
    var spuName: String = "",
    /**
     * app展示名称
     */
    var appShowName: String = "",
    /**
     * quantity SKU数量
     */
    var quantity: Int = 0,
    /**
     * 组合商品 SKU数量
     */
    var optionalNum: Int = 0,
    /**
     * 推荐数量
     */
    var recommendAmount: Int = 0,
    /**
     * 活动编码
     */
    var activityCode: String = "",
    /**
     * 图片
     */
    var imgUrl: String? = null,
    /**
     * 是否失效
     */
    var isExpire: Boolean = false,
    /**
     * 是否售罄
     */
    var isSoldOut: Boolean = false,
    /**
     * skuCode
     */
    var skuId: String = "",
    /**
     * sku编码
     */
    var skuCode: String = "",
    /**
     * sku名称
     */
    var skuName: String = "",
    /**
     * SPU编码
     */
    var spuCode: String = "",
    /**
     * 1书3非书
     */
    var spuType: Int? = 1,
    /**
     * 库存数量
     */
    var stockAmount: Int = 0,
    /**
     * 是否预售
     */
    var isAdvanceSale: Boolean = false,
    /**
     * 商品开售状态：0.未开售；1.已开售（默认已开售）；2.已停售
     */
    var onSale: Int = 1,
    /**
     * 是否有可用SKU
     */
    var available: Boolean = false,
    /**
     * 是否有可用组合SKU
     */
    var goodsAggAvailable: Boolean = false,
    /**
     * 商品类型 1正常商品 2换购商品 3满赠商品 4赠品激励 5商品组合
     */
    var goodsType: Int = 0,
    /**
     * 正常赠品 REAL_GIFT,激励-发券 COUPON,激励-赠品 GIVE_AWAY,激励-资格码 QUALIFICATION_CODE
     */
    var giftTypeEnum: String = "REAL_GIFT",
    /**
     *所有活动信息数量
     */
    var goodsActivityCount: Int = 0,
    /**
     * 换购价
     */
    var redeemPrice: String = "0.00",
    /**
     * 作者信息
     */
    var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),
    /**
     * 出版社信息
     */
    var pressInfo: PressEntity? = null,
    /**
     * 当前活动信息
     */
    var currentGoodsActivityDTO: GoodsActivityEntity? = null,
    /**
     * authorStr 作者信息 非接口字段
     */
    var authorStr: String = "",

    /**
     * 非服务器字段，用于处理蒙层问题
     */
    var isMantle: Boolean = false,
    /**
     * 商品sku集合
     */
    var skus: MutableList<SkuEntity>? = mutableListOf(),

    var appImgUrl: String = "",

    /**
     * 活动状态:USABLE,SELECTABLE
     */
    var activityStatus: String = "",

    /**
     * SKU价格
     */
    var price: String? = "0",

    /**
     * standardPrice 定价
     */
    var standardPrice: String? = "0",

    /**
     * skuProperty 已选中SKU属性
     */
    var skuProperty: String? = "",

    /**
     * 是否只送不卖 0否 1是
     */
    var unSale: Int? = 0,

    /**
     * 赠品列表(id,num)
     */
    var giftsSkuCodes: MutableList<String>? = null,

    /**
     * 商品组合明细
     */
    var comboDetail: ArrayList<ProductBean> = arrayListOf(),

    /**
     * 聚合关联商品信息
     */
    var goodsAggList: MutableList<GoodsAggEntity>? = null,

    /**
     * 商品组合名称
     */
    var comboName: String = "",

    /**
     * 商品组合Code
     */
    var comboCode: String = "",

    /**
     * 商品组合Code
     */
    var comboGroupCode: String = "",

    /**
     * 商品组合名称
     */
    var comboGroupName: String = "",

    /**
     * 商品组合价格
     */
    var comboPrice: Double = 0.0,

    var goodsTypeEnum: String = "SKU",

    /**
     * 下单页面预览类型
     * 0:默认单品 1:商品组头部 2:商品组item 3:商品组尾部
     */
    var previewType: Int = 0,

    /**
     * 商品组合是否变更
     */
    var isComboUpdate: Boolean = false,
    /**
     * 是否是赠品
     */
    @Transient
    var isGift: Boolean = false,

    /**
     * 商品数量（购物车-领券弹窗列表中使用）
     */
    var goodsCount: String = "0",

    /**
     * 商品封面图（购物车-领券弹窗列表中使用）
     */
    var goodsImage: String = "",

    /**
     * 商品价格（购物车-领券弹窗列表中使用）
     */
    var goodsPrice: Float = 0.0f,

    /**
     * 限购数量： 0 不限购；>0 限购数量
     */
    var quantityLimit: Int = 0,

    /**
     * 是否是预售（限购提示弹出使用）0-不是，1-是
     */
    var advanceSale: Int = 0,

    /**
     * 规格名称
     */
    var aggregateName: String = "",

    /**
     * 字段表示当前失效预售商品失效原因，当前字段仅在商品为预售商品时有值，非预售商品时为null;
     * 如果商品为组合商品，则cartAdvanceSaleState字段移动到组合商品信息级别，仅有预售商品当前字段有值
     * 0-正常，1-预售未开始，2-预售已结束，3-无库存
     */
    var cartAdvanceSaleState: Int = 0,

    /**
     * 单件包邮. true：是；false：否
     */
    var isSingletonFreeShipping: Boolean = false,

    /**
     * APP售卖渠道 0-未开启 1-开启
     */
    var appChannelOpen: Int? = 1,

    /**
     * 小程序售卖渠道 0-未开启 1-开启
     */
    var miniChannelOpen: Int? = 0,

    /**
     *  是否不可搜索 0:正常 1:不可搜索
     */
    var openSearch: Int? = null,

    /**
     * 组合商品的赠品列表
     */
    val giftInfo: GiftBean? = null,

    /**
     * 赠品信息
     */
    var singleReachGiftProductInfo: SingleSkuGiftEntity? = null,

    /**
     * 适用于条件活动
     */
    var activityInfoCode: String = "",

    /**
     * 优惠券活动编码
     */
    var couponActivityInfoCode: String = "",

    /**
     * 活动类型： COUPON 券活动； CONDITION 条件活动（可用值: COUPON， CONDITION）
     */
    var activityType: String = ""

//    /**
//     * 优惠券实例编码
//     */
//    val couponActivityInstanceCode: String = "",


) : Parcelable {

    @Serializable
    @Parcelize
    data class SingleSkuGiftEntity(
        var activityCode: String = "",
        var giftProductList: List<ActivityGiftGoodsEntity> = arrayListOf(),
    ) : Parcelable

    @Serializable
    @Parcelize
    data class GiftBean(
        val activityCode: String = "",
        val quantity: Int = 0,
        val showText: String = "",
        val needSkuQuantity: Int = 0,
        /**
         * 赠品状态（1 更换赠品； 2 赠品已领完； 3 不满足条件）
         */
        val status: Int = 3,
        /**
         * 活动类型（REACH_GIFT，EACH_REACH_GIFT）
         */
        val conditionActivityType: String = ""
    ) : Parcelable

    /**
     * 勾选状态 0:取消，1:勾选
     */
    var chooseStatus: Int? = 1
        get() {
            return if (field == null) {
                0
            } else {
                field
            }
        }

    /**
     * 显示SKU价格
     */
    var showPrice: String?
        get() {
            return if (price == null || "null" == price) {
                ""
            } else {
                BigDecimalUtils.round(price, 2)
            }
        }
        set(value) {
            price = value
        }


    /**
     * skuProperty 已选中SKU属性
     */
    var skuPropertyLocal: String? = ""
        get() {
            return if (skuProperty == null || "null" == skuProperty) {
                ""
            } else {
                skuProperty
            }
        }

    /**
     * standardPrice 定价
     */
    var showStandardPrice: String?
        get() {
            return if (standardPrice == null || "null" == standardPrice) {
                ""
            } else {
                BigDecimalUtils.round(standardPrice, 2)
            }
        }
        set(value) {
            standardPrice = value
        }

    /**
     * 商品是否属于失效区
     */
    val isInvalid: Boolean
        get() {
            /*
            失效||售馨||未开售||已停售||只送不卖||组合已变更||
            app没有售卖渠道||(预售&&不正常)||
            组合中商品已变更||组合中含失效商品||组合中含缺货商品||组合中含未开售商品||组合中含已停售商品||
            组合中含只送不卖商品||组合中含app没有售卖渠道商品||(组合中包含预售商品&&不正常)
             */
            return isExpire || isSoldOut || onSale == 0 || onSale == 2 || unSale == 1 || isComboUpdate ||
                            0 == appChannelOpen || (isAdvanceSale && cartAdvanceSaleState != 0) ||
                            comboDetail?.any { entity -> entity.isExpire } == true ||
                            comboDetail?.any { entity -> entity.isSoldOut } == true ||
                            comboDetail?.any { entity -> entity.onSale == 0 } == true ||
                            comboDetail?.any { entity -> entity.onSale == 2 } == true ||
                            comboDetail?.any { entity -> entity.unSale == 1 } == true ||
                            comboDetail?.any { entity -> entity.appChannelOpen == 0 } == true ||
                            (comboDetail?.any { entity -> entity.isAdvanceSale && entity.cartAdvanceSaleState != 0 } == true)
        }

    /**
     * 商品是否属于失效区-售罄商品
     */
    val isSoldOutShopBean: Boolean
        get() {
            /*
            售馨||组合中含缺货商品
             */
            return isSoldOut || comboDetail?.any { entity -> entity.isSoldOut } == true
        }

    /**
     * 商品是否属于失效区-失效商品
     */
    val isExpireShopBean: Boolean
        get() {
            /*
            失效||组合已变更||app没有售卖渠道||
            组合中含失效商品
             */
            return isExpire || isComboUpdate || 0 == appChannelOpen ||
                            comboDetail?.any { entity -> entity.isExpire } == true
        }
}