package com.sisyphe.order.activity.shopping.bean

import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.order.activity.shopping.communal.bean.GroupItemBean
import kotlinx.serialization.Transient

class GroupGoodsEntity : GroupItemBean() {
    /**
     * 活动类型 COUPON： 券活动，CONDITION：条件活动,可用值:COUPON,CONDITION
     */
    var activityType: String? = null

    /**
     * 条件活动类型,可用值:REACH_MINUS_REACH_DISCOUNT,EACH_REACH,COMBO_SHARE,DRAW_LINE_PRICE,EXCHANGE_PURCHASE,REACH_GIFT,EACH_REACH_GIFT
     *
     * N_YUAN_N_PIECE N元N件
     */
    var conditionActivityType: String? = null

    /**
     * 活动内容
     */
    var appShowName: String = ""

    /**
     * 活动编码
     */
    var activityCode: String = ""

    /**
     * 活动规则编码
     */
    var activityRuleCode: String = ""

    /**
     *sku种类数量最大限制，默认为null，不限制
     */
    var categoryAmountMaxLimit: String = ""

    /**
     *sku种类数量最小限制，默认为null，不限制
     */
    var categoryAmountMinLimit: String = ""

    /**
     *sku种类数量最大限制，默认为null，不限制
     */
    var singleCategoryAmountMaxLimit: String = ""

    /**
     * 单个sku下数量最小限制，默认为null，不限制
     */
    var singleCategoryAmountMinLimit: String = ""

    /**
     * 活动状态:USABLE,SELECTABLE
     */
    var activityStatus: String = ""

    /**
     * 有效起始时间
     */
    var startDate: String = ""

    /**
     * 有效结束时间
     */
    var endDate: String? = null

    /**
     * 可见的活动名称
     */
    var visibleName: String = ""

    /**
     * 是否存在活动
     */
    var isAction: Boolean = false

    /**
     * 是否存在满赠商品
     */
    var isGift: Boolean = false

    /**
     * 是否存在换购商品
     */
    var isRedeem: Boolean = false

    /**
     * 是否失效商品
     */
    var isInvalid: Boolean = false

    /**
     * 失效商品数量
     */
    var invalidCount: Int = 0

    /**
     * 赠品状态 0领取赠品 1更换赠品
     */
    var giftStatus: Int? = 0

    val activityCategoryName: String?
        get() {
            return GoodsActivityEntity(
                activityType = activityType,
                conditionActivityType = conditionActivityType
            ).activityCategoryName
        }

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
}