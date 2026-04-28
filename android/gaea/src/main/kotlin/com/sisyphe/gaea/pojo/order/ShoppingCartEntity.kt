package com.sisyphe.gaea.pojo.order

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.shoppingcart.CalculatorBean
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest.BuggyExecuteCommand
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShoppingCartEntityRequest(
    /**
     * 购物车执行命令
     */
    val buggyExecuteCommandEnum: BuggyExecuteCommand = BuggyExecuteCommand.ADD_GOODS_COMMAND,
    /**
     * 是否返回购物车列表、true=需要、false=不需要
     */
    val responseResult: Boolean = false,
    /**
     * 收货地址id
     */
    val addressId: String
)

@Serializable
data class ShoppingCartEntityResponse(val data: ShoppingCartListEntity = ShoppingCartListEntity()) : SuperResponse() {

    @Serializable
    data class ShoppingCartListEntity(
        /**
         * 计价结果
         */
        val cartCalculatorDTO: CalculatorBean? = null,
        /**
         * 正常商品列表
         */
        @SerialName("skuCodeActivityGroupMobileDTOList")
        val shoppingCartList: List<ShoppingCartGroupEntity> = arrayListOf(),
        /**
         * 下架区商品列表
         */
        @SerialName("invalidGoodsList")
        val invalidShoppingCartList: List<ProductBean> = arrayListOf(),
        /**
         * 售罄区商品列表
         */
        @SerialName("soldOutGoodsList")
        val soldOutShoppingCartList: List<ProductBean> = arrayListOf(),
        /**
         * 运费相关底栏通知文案
         */
        val freightTips: String = "",
        /**
         * 购物车数量
         */
        val productAmount: Int = 0,
    )
}

@Serializable
data class ShoppingCartGroupEntity(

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
     * 赠品列表
     */
    var redeemCartSkuDTOS: ArrayList<ProductBean> = arrayListOf(),

    ) {
//    val activityCategoryName: String?
//        get() {
//            return if (activityType == "CONDITION") {
//                when (conditionActivityType) {
//                    "REACH_MINUS_REACH_DISCOUNT" -> "满减满折"
//                    "EACH_REACH" -> "每满"
//                    "COMBO_SHARE" -> "套餐共享类"
//                    "DRAW_LIST_PRICE" -> "划线价"
//                    "EXCHANGE_PURCHASE" -> "换购"
//                    "REACH_GIFT" -> "赠"
//                    "EACH_REACH_GIFT" -> "赠"
//                    else -> null
//                }
//            } else {
//                "优惠券"
//            }
//        }
}