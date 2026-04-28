package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 查询商品sku限购信息
 */
@Serializable
open class QueryPurchaseLimitBySkuRequest(
    /**
     * skuCode
     */
    var skuCode: String,

    /**
     * 预售ID
     */
    var presaleId: String = "",

    )