package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 活动详情-搜索商品
 */
@Serializable
data class MarketActivityGiftRequest(
    /**
     * 活动code
     */
    var activityCode: String,
    /**
     * 用户是否放弃赠品（1：放弃）
     */
    var cancelAll: Int = 0,

    /**
     * 用户已选赠品
     */
    var gifts: List<GiftEntity> = arrayListOf(),

    /**
     * 商品详情列表
     */
    var productInfoList: List<ProductEntity> = arrayListOf(),
) {
    @Serializable
    data class GiftEntity(
        /**
         * 商品编码
         */
        var skuCode: String? = null
    )

    @Serializable
    data class ProductEntity(
        /**
         * 数量
         */
        var amount: Int = 0,
        /**
         * 商品编码
         */
        var productCode: String,
        /**
         * 商品类型
         */
        var productType: ProductType
    )

    enum class ProductType {
        /**
         * 单商品
         */
        SKU,

        /**
         * 组合商品
         */
        MEAL_PACKAGE,
    }
}