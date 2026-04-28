package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class MarketConfigCategoryResponseX(var `data`: MutableList<MutableList<ConfigCategoryEntity>>?) : SuperResponse() {

    @Serializable
    data class ConfigCategoryEntity(
        var categoryCode: String? = null,
        val imgUrl: String? = null,
        val name: String? = null,
        val categoryName: String? = null,
        val categoryLevel: Int? = null,
        /**
         * 类型：1 重磅， 2 全部， 3 普通
         */
        val type: Int? = 3
    )
}
