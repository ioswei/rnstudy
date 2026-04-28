package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 预售限制信息
 */
@Serializable
data class PresaleQuantityResponse(var data: DataBean = DataBean()) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 已购买数量
         */
        var available: Int = 0,
        /**
         * 限制购买数量
         */
        var limit: Int = 0,
        /**
         * 预售库存
         */
        var stock: Int = 0,
    )

}