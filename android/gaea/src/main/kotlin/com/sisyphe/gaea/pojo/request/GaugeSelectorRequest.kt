package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 规格选择器数据请求
 */
@Serializable
open class GaugeSelectorRequest(
    /**
     * 用户渠道，	使用场景,可用值:BUY_NOW,CART,PRODUCT_DETAIL
     * 购物车切换规格CART_CHANGE_SPEC,  商品兑换EXCHANGE
     */
    var usageChannel: String? = null,
    /**
     *商品skuCode
     */
    var skuCode: String? = null,
    /**
     *商品spuCode
     */
    var spuCode: String? = null,

    )