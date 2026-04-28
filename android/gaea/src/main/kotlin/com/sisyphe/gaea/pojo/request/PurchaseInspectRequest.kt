package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 购物车限购/库存购买检测
 */
@Serializable
open class PurchaseInspectRequest(
    /**
     * 组合商品明细列表
     */
    var comboDetailDTOS: MutableList<ComboBean>? = mutableListOf(),
    /**
     * 商品明细列表（普通商品+换购商品）
     */
    var orderGoodsDetailList: MutableList<Bean>

) {
    @Serializable
    data class Bean(
        /**
         * 购买数量
         */
        var amount: Int = 1,

        /**
         * 商品sku编码
         */
        var skuCode: String,

        /**
         * 预售ID
         */
        var presaleId: String = "",

        /**
         * 是否为主商品 true-主商品，false-赠品
         */
        var baseGoods: Boolean = true,
    )


    @Serializable
    data class ComboBean(
        /**
         * 购买数量
         */
        var amount: Int = 1,

        /**
         * 商品组合编码
         */
        var comboCode: String,
    )
}