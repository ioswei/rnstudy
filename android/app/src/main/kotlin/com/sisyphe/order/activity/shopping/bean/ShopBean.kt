package com.sisyphe.order.activity.shopping.bean

import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.order.activity.shopping.communal.bean.ChildItemBean

class ShopBean : ChildItemBean() {
    /**
     * 商品信息
     */
    var product: ProductBean? = null

    /**
     * 父级组合商品信息
     */
    var combinationProduct: ProductBean? = null

    /**
     * 推荐商品
     */
    var goodsEntity: GoodsEntity? = null

    /**
     * 活动类型 COUPON： 券活动，CONDITION：条件活动,可用值:COUPON,CONDITION
     */
    var activityType: String? = null

    /**
     * 条件活动类型,可用值:REACH_MINUS_REACH_DISCOUNT,EACH_REACH,COMBO_SHARE,DRAW_LINE_PRICE,EXCHANGE_PURCHASE,REACH_GIFT,EACH_REACH_GIFT
     */
    var conditionActivityType: String? = null

    /**
     * 是否正常商品（true:正常，false：活动）
     */
    var isNormal: Boolean = true

    /**
     * 金额
     */
    var price: Double = 0.00

    /**
     * 活动状态:USABLE,SELECTABLE
     */
    var activityStatus: String = ""

    /**
     * 数量
     */
    var amount: Int = 0

    /**
     * 组合底部展示样式
     */
    var combinationFootStyle: CombinationFootStyle = CombinationFootStyle.ROUNDED_CORNERS

    /**
     * 组合顶部展示样式
     */
    var combinationHeadStyle: CombinationHeadStyle = CombinationHeadStyle.HAS_NOT_ACTIVITY

    /**
     * 普通商品展示样式
     */
    var normalGoodsStyle: NormalGoodsStyle = NormalGoodsStyle.HAS_NOT_ACTIVITY

    /**
     * 赠品展示样式
     */
    var giftGoodsStyle: GiftGoodsStyle = GiftGoodsStyle.GIFT

}

enum class CombinationFootStyle {
    /**圆角*/
    ROUNDED_CORNERS,

    /**长线*/
    LONG_LINE,

    /**短线*/
    SHORT_LINE,
}

enum class CombinationHeadStyle {
    /**没有活动样式*/
    HAS_NOT_ACTIVITY,

    /**有活动在第一个位置*/
    HAS_ACTIVITY_FIRST,

    /**有活动在其它位置*/
    HAS_ACTIVITY_OTHER,

    /**失效区*/
    FAILURE_ZONE,

}

enum class NormalGoodsStyle {
    /**没有活动样式*/
    HAS_NOT_ACTIVITY,

    /**有活动在第一个位置*/
    HAS_ACTIVITY_FIRST,

    /**在组合后面*/
    BEHIND_COMBINATION,

    /**有活动在其它位置*/
    HAS_ACTIVITY_OTHER,

    /**失效区*/
    FAILURE_ZONE,

}

enum class GiftGoodsStyle {

    /**赠品样式*/
    GIFT,

}