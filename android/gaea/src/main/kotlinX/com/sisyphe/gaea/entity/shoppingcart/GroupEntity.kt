package com.sisyphe.gaea.entity.shoppingcart

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 购物车，商品列表
 * 上级实体：ShoppingCartEntity
 */
@Serializable
@Parcelize
data class GroupEntity(

    /**
     * 活动类型（COUPON：券活动；CONDITION：条件活动）
     */
    var activityType: String? = null,
    /**
     * 条件活动类型（可用值：REACH_MINUS_REACH_DISCOUNT，EACH_REACH，COMBO_SHARE，DRAW_LINE_PRICE，EXCHANGE_PURCHASE，REACH_GIFT，EACH_REACH_GIFT）
     */
    var conditionActivityType: String? = null,
    /**
     * 活动编码
     */
    var activityCode: String = "",
    /**
     * 活动规则编码
     */
    var activityRuleCode: String = "",
    /**
     * 活动状态（可用值：SELECTED，USABLE，SELECTABLE）
     */
    var activityStatus: String = "",
    /**
     * 加入购物车时间
     */
    var cartTime: String = "",
    /**
     * sku种类数量最大限制，默认为null，不限制
     */
    var categoryAmountMaxLimit: String = "",
    /**
     * sku种类数量最小限制，默认为null，不限制
     */
    var categoryAmountMinLimit: String = "",
    /**
     * 是否有活动
     */
    var isActivity: Boolean = false,
    /**
     * 单个sku下数量最大限制，默认为null，不限制
     */
    var singleCategoryAmountMaxLimit: String = "",
    /**
     * 单个sku下数量最小限制，默认为null，不限制
     */
    var singleCategoryAmountMinLimit: String = "",
    /**
     * 有效起始时间
     */
    var startDate: String = "",
    /**
     * 有效结束时间
     */
    var endDate: String? = null,
    /**
     * 可见的活动名称
     */
    var visibleName: String = "",
    /**
     * 商品列表
     */
    var cartSkuDTOS: ArrayList<ProductBean> = arrayListOf(),
    /**
     * 赠品列表
     */
    var giftGoods: ArrayList<ProductBean> = arrayListOf(),
    /**
     * 赠品状态 0领取赠品 1更换赠品
     */
    var giftStatus: Int? = 0,
    /**
     * 换购商品信息
     */
    var redeemCartSkuDTOS: ArrayList<ProductBean> = arrayListOf(),

    ) : Parcelable {
    val activityCategoryName: String?
        get() {
            return if (activityType == "CONDITION") {
                when (conditionActivityType) {
                    "REACH_MINUS_REACH_DISCOUNT" -> "满减满折"
                    "EACH_REACH" -> "每满"
                    "COMBO_SHARE" -> "套餐共享类"
                    "DRAW_LIST_PRICE" -> "划线价"
                    "EXCHANGE_PURCHASE" -> "换购"
                    "REACH_GIFT" -> "赠"
                    "EACH_REACH_GIFT" -> "赠"
                    else -> null
                }
            } else {
                "优惠券"
            }
        }
}