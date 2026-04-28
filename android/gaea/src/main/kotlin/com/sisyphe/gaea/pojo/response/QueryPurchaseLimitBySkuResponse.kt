package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 查询商品sku限购信息
 */
@Serializable
data class QueryPurchaseLimitBySkuResponse(var data: DataBean = DataBean()) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 限购数量
         */
        var limit: Int = 0,
        /**
         * 已购数量
         */
        var purchased: Int = 0,
        /**
         * 库存数量
         */
        var stock: Int = 0,
    )
}