package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.GoodsEntity

/**
 * 榜单首页-热门关注榜列表
 */
@kotlinx.serialization.Serializable
data class BrandHomeGoodsUnPagerListResponse(val data: List<GoodsEntity> = arrayListOf()) : SuperResponse() {

    @kotlinx.serialization.Serializable
    data class BrandCommonEntity(
        val goodsBeans: ArrayList<GoodsEntity> = arrayListOf(),
        val categoryName: String = "",
        val categoryCode: String = "",
        /**
         * 是否跳转文创榜
         */
        val isBr: Boolean = false
    )
}
