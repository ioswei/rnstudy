package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 商品详情-保障文案
 */
@Serializable
data class ProductDetailGuaranteeDescResponse(var data: MutableList<Data>? = null) : SuperResponse() {

    @Serializable
    data class Data(
        /**
         * 文案内容
         */
        var content: String = "",
        /**
         * 文案对应商品SPU
         */
        var spuCode: String = "0",
        /**
         * 是否支持
         */
        var support:Boolean = false,
        /**
         * 文案标题
         */
        var title: String = "",
    )

}