package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 预先检查运费是否上浮
 */
@Serializable
data class PreCheckUpdateOrderAddressResponse(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 上浮金额
         */
        var shippingFeeChangeAmount: Double? = 0.0,
        /**
         * 运费是否上浮
         */
        var shippingFeeChanged: Boolean? = false,
    )
}