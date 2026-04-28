package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 活动赠送、换购商品实体
 */
@Serializable
@Parcelize
class ActivityGiftGoodsEntity(

    /**
     * SPU前端展示名
     */
    var appShowName: String = "",

    /**
     * SPU作者列表
     */
    var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),
    /**
     * SKU图片url
     */
    var imgUrl: String? = "",

    /**
     * SPU出版信息
     */
    var pressName: String? = "",

    /**
     * sku上架时间
     */
    var publishTime: String? = "",

    /**
     * 推荐数量
     */
    var recommendAmount: Int = 0,

    /**
     * 数量
     */
    var quantity: Int = 0,

    /**
     * 活动编码
     */
    var activityInfoCode: String = "",

    /**
     * 优惠券活动编码
     */
    var couponActivityInfoCode: String? = "",

    /**
     * 是否选中
     */
    var selected: Boolean = false,

    /**
     * 是否预售 0否 1是
     */
    var skuAdvanceSale: Int? = 0,

    /**
     * SKU编码
     */
    var skuCode: String = "",

    /**
     * 	SKU名称
     */
    var skuName: String = "",

    /**
     * 已选中SKU属性
     */
    var skuProperty: String? = "",

    /**
     * SPU编码
     */
    var spuCode: String = "",

    /**
     * SPU名称
     */
    var spuName: String = "",

    /**
     * 商品类型 1书3非书（非精选）
     */
    var spuType: Int = 1,

    /**
     * SKU库存
     */
    var stockAmount: Int = 0,

    /**
     * 本地操作-数量
     */
    var currentNumberLocal: Int = 1,

    /**
     * 是否只送不卖 0否 1是
     */
    var unSale: Int = 0,

    /**
     * 置灰(是否不可选)
     */
    var disable: Boolean? = false,

    var other: String? = null,

    var comboName: String = "",

    /**
     * 赠品类型,可用值:REAL_GIFT,COUPON,GIVE_AWAY,QUALIFICATION_CODE
     */
    var giftTypeEnum: String = "",

    /**
     * 非接口字段（标记是否显示分组标题）
     */
    var isShowGroupTitle: Boolean = false,

    /**
     * sku优惠后的价格
     */
    val discount: Double = 0.0,

    /**
     * sku价格
     */
    val price: Double = 0.0,

    var giftType: GiftType = GiftType.ACTIVITY
) : Parcelable

enum class GiftType {
    GIFT_SINGLE_SKU,
    ACTIVITY,
}