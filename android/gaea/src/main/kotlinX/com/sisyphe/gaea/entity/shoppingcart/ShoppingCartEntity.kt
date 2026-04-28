package com.sisyphe.gaea.entity.shoppingcart

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 购物车
 */
@Serializable
@Parcelize
data class ShoppingCartEntity(
    /**
     * 计价结果
     */
    val cartCalculatorDTO: CalculatorBean? = null,
    /**
     * 正常商品列表
     */
    val skuCodeActivityGroupMobileDTOList: ArrayList<GroupEntity> = arrayListOf(),
    /**
     * 下架区商品列表
     */
    val invalidGoodsList: List<ProductBean> = arrayListOf(),
    /**
     * 售罄区商品列表
     */
    val soldOutGoodsList: List<ProductBean> = arrayListOf(),
    /**
     * 锚点
     */
    val id: String? = null,
    /**
     * 运费相关底栏通知文案
     */
    val freightTips: String = "",
    /**
     * 购物车数量
     */
    val productAmount: Int = 0,

    ) : Parcelable {

    @Serializable
    @Parcelize
    data class OptimalEntity(
        /**
         * 是否有更优解
         */
        val hasBastActivity: Boolean = false,
        /**
         * 更优解 商品与活动对应 , 可能为null
         */
        val bastInfo: MutableList<SkuActivityEntity> = mutableListOf(),
        /**
         * 最优解活动折扣 , 可能为null
         */
        val baseConditionDiscount: String = "0",
        /**
         * 最优券
         */
        val bastCouponCodes: MutableList<String> = mutableListOf(),
        /**
         * 最优券状态 1-已领取 2-未领取/部分未领取 3-无最优
         */
        val couponHadGet: String = "3",
    ) : Parcelable

    @Serializable
    @Parcelize
    data class SkuActivityEntity(
        /**
         * skuCode
         */
        val sku: String? = null,
        /**
         * 活动Code
         */
        val activityCode: String? = null,
    ) : Parcelable

}