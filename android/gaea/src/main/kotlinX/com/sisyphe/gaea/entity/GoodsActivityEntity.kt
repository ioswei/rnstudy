package com.sisyphe.gaea.entity

import android.os.Parcelable
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 商品活动实体
 */
@Serializable
@Parcelize
data class GoodsActivityEntity(
    /**
     * 活动编码
     */
    var activityCode: String? = null,
    /**
     * 活动类型： COUPON 券活动； CONDITION 条件活动（可用值: COUPON， CONDITION）
     */
    var activityType: String? = null,
    /**
     * 条件活动类型
     * REACH_MINUS_REACH_DISCOUNT 满减满折类
     * EACH_REACH 每满类
     * COMBO_SHARE 套餐共享类
     * DRAW_LINE_PRICE  一口价
     * EXCHANGE_PURCHASE  换购类
     * REACH_GIFT  满赠类
     * EACH_REACH_GIFT 每满赠类
     *
     * 优惠券类别:
     * NORMAL_DISCOUNT 普通折扣券
     * FULL_PRICE_MINUS_CASH  满金额减现金券
     * FULL_QUANTITY_DISCOUNT  满数量折扣券
     * CASH_VOUCHER  代金券
     * EXCHANGE  兑换券
     * FIXED_QUANTITY_DISCOUNT  固定数量折扣券
     * FULL_QUANTITY_FREE  满免券"
     *
     * N_YUAN_N_PIECE N元N件
     *
     */
    var conditionActivityType: String? = null,
    /**
     * 是否可以参加
     */
    var isCanJoin: Boolean? = null,
    /**
     * 活动状态,可用值:NOT_VALID,VALID,INVALID
     */
    var activityStatus: String? = null,
    /**
     * 有效起始时间
     */
    var startDate: String? = null,
    /**
     * 有效结束时间
     */
    var endDate: String? = null,
    /**
     * 可见的活动名称
     */
    var visibleName: String? = null,
    /**
     * 活动有效期 开始
     */
    var activityBeginTime: String? = null,
    /**
     * 活动有效期 结束
     */
    var activityEndTime: String? = null,
    /**
     * 	活动层级,可用值:STATION_FIRST,STATION_PRODUCT,STATION_OVERALL,PLATFORM_PRODUCT,PLATFORM_OVERALL
     */
    var activityLevel: String? = null,
    /**
     * 创建时间
     */
    var createTime: String? = null,
    /**
     * 活动简要说明/营销标签
     */
    var description: String? = null,
    /**
     * 可见的活动说明
     */
    var visibleDescription: String? = null,
    /**
     *	活动规则编码
     */
    var activityRuleCode: String? = null,
    /**
     *	sku种类数量最大限制，默认为null，不限制
     */
    var categoryAmountMaxLimit: Int = 0,
    /**
     *	sku种类数量最小限制，默认为null，不限制
     */
    var categoryAmountMinLimit: Int = 0,
    /**
     *	单个sku下数量最大限制，默认为null，不限制
     */
    var singleCategoryAmountMaxLimit: Int = 0,
    /**
     *	单个sku下数量最小限制，默认为null，不限制
     */
    var singleCategoryAmountMinLimit: Int? = 0,
    /**
     *	条件活动管控状态，可用值:DISABLED,ENABLED
     */
    var enabledLimit: String? = "",

    /**
     * 本地设置活动状态 0未选中 1选中 2不可用
     */
    var localActivityStatus: Int? = 0,

    /**
     * 活动赠送/换购商品skuId
     */
    var selectedGoodsSkuIdsLocal: MutableList<String>? = null,

    /**
     * 是否没有库存 true：没库存 false：有库存
     */
    var noStock: Boolean? = false,

    /**
     * 活动赠送/换购商品
     */
    var selectedGoods: ArrayList<ActivityGiftGoodsEntity> = arrayListOf(),

    /**
     * 券背景图
     */
    var backgroundImage: String = "",
    /**
     * 面值
     */
    var discount: String = "",
    /**
     * 是否已经领取 1.true 已领取 2.false 未领取
     */
    var receive: Boolean = false,
    /**
     * 	活动可参加状态,可用值:SELECTABLE,SELECTED,USABLE
     */
    var activityJoinStatus: String = "",
    /**
     * 有效期显示内容
     */
    var timeText: String = "",
    /**
     * 是否被选中
     */
    var check: Boolean = false,
    /**
     * 是否可以叠加
     */
    var superposition: Boolean = false,
    /**
     * 优惠券可用商品sku列表
     */
    var sku: MutableList<String> = mutableListOf(),
    /**
     * 不考虑叠加状态下优惠券可用商品sku列表
     */
    var allSku: MutableList<String> = mutableListOf(),
    /**
     * 券码，只有领取了的才有
     */
    var couponInfoCode: String = "",

    /**
     * 是否可用(本地参数)
     */
    var localIsAvailable: Boolean = true,
    /**
     * 优惠值颜色值
     */
    var discountValueColor: String? = "#046626",
    /**
     * 展示名称颜色值
     */
    var displayNameColor: String? = "#046626",
    /**
     * 有效期颜色值
     */
    var receiveDateColor: String? = "#046626",

    /**
     * 适配商品信息
     */
    var goodsAdaptations: MutableList<ProductBean> = mutableListOf(),
    /**
     * 已选适配商品数量
     */
    var checkGoodsAdaptationCount: Int = 0,
    /**
     * 1-缺少金额 2-缺少数量 NULL-不缺
     */
    var activityDiscountType: String = "0",
    /**
     * 适配活动缺少金额
     */
    var checkGoodsAdaptationDiscount: String = "0",

    /**
     * 已选适配商品总金额
     */
    var checkGoodsAdaptationPrice: String = "0",

    /**
     * 券规则的准入条件
     */
    var activityRuleConditionDTO: ActivityRuleConditionEntity? = null,

    /**
     * 券规则的优惠结果
     */
    var activityRuleResultItemDTO: ActivityRuleResultItemEntity? = null,

    /**
     * 优惠券InstanceCode
     */
    var couponActivityInstanceCode: String = "",

    /**
     * 赠品满赠最低数量
     */
    var compareValue: String = "",

    /**
     * 赠品规格
     */
    var ruleConditionText: String = "",

    /**
     * 是否折叠商品列表
     */
    @Transient
    var isFold: Boolean = false,

    @Transient
    var isGetGiftsData: Boolean = false

) : Parcelable {

    val activityCategoryName: String?
        get() {
            return if (activityType == "CONDITION") {
                when (conditionActivityType) {
                    "REACH_MINUS_REACH_DISCOUNT" -> "满减满折"
                    "EACH_REACH" -> "每满"
                    "COMBO_SHARE" -> "套餐共享类"
                    "EXCHANGE_PURCHASE" -> "换购"
                    "REACH_GIFT" -> "满赠"
                    "EACH_REACH_GIFT" -> "每满赠"
                    "N_YUAN_N_PIECE" -> "N元N件"
                    "DRAW_LINE_PRICE" -> "一口价"
                    else -> null
                }
            } else {
                "优惠券"
            }
        }

    /**
     * 券展示分类
     */
    val couponShowType: CouponShowType
        get() {
            return when (conditionActivityType) {
                "NORMAL_DISCOUNT", "FULL_QUANTITY_DISCOUNT", "FIXED_QUANTITY_DISCOUNT" -> CouponShowType.TYPE_DISCOUNT
                "FULL_QUANTITY_FREE" -> CouponShowType.FULL_QUANTITY_FREE
                "EXCHANGE" -> CouponShowType.EXCHANGE
                "FULL_PRICE_MINUS_CASH", "CASH_VOUCHER" -> CouponShowType.TYPE_CASH
                else -> CouponShowType.TYPE_CASH
            }
        }

    /**
     * 券类型枚举
     */
    enum class CouponShowType(value: Int, describe: String) {
        TYPE_DISCOUNT(0, "折扣券"),
        TYPE_CASH(1, "代金券"),
        FULL_QUANTITY_FREE(2, "满免券"),
        EXCHANGE(3, "兑换券"),
    }

    /**
     * 活动是否失效
     * true-失效，false-未失效
     */
    val activityInvalid: Boolean
        get() {
            return (activityStatus ?: "VALID") != "VALID" || (enabledLimit
                ?: "DISABLED") != "DISABLED"
        }

    /**
     * 是否可选中
     */
    @Transient
    val isCanCheck: Boolean
        get() {
            return if (conditionActivityType != "EXCHANGE_PURCHASE" && isCanJoin == true) {
                /* 条件活动&&可参与活动 */
                if (conditionActivityType == "REACH_GIFT" || conditionActivityType == "EACH_REACH_GIFT") {
                    /* 满赠||每满赠 */

                    /* 全部赠品库存不为0 */
                    noStock != true
                } else {
                    true
                }
            } else {
                false
            }
        }

    /**
     * 券规则的准入条件
     */
    @Serializable
    @Parcelize
    data class ActivityRuleConditionEntity(
        /**
         * 优惠条件：总数量
         */
        var compareValue: Double? = 0.0,
    ) : Parcelable

    /**
     * 券规则的优惠结果
     */
    @Serializable
    @Parcelize
    data class ActivityRuleResultItemEntity(
        /**
         * 优惠件数
         */
        var amountLimit: Double? = 0.0,
        /**
         * 券规则的优惠结果对象类型,可用值:
         * REACH_CONDITON_PRODUCT,OVERALL_ORDER,SPECIFY_PRODUCT_CODE,PRODUCT_PRICE_ASC,PRODUCT_PRICE_DESC
         */
        var type: String? = null,

        ) : Parcelable

}