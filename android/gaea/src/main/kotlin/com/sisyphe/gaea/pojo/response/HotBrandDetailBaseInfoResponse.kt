package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

/**
 * 热门关注榜单详情头部基础信息
 */
@kotlinx.serialization.Serializable
data class HotBrandDetailBaseInfoResponse(var data: HotBrandBaseInfoResponse = HotBrandBaseInfoResponse()) : SuperResponse() {

    @kotlinx.serialization.Serializable
    data class HotBrandBaseInfoResponse(
        var description: String = "",
        var name: String = "",
        var top: Int = 0,
        var rankTypes: ArrayList<RankTypes> = arrayListOf()
    ) {

        @kotlinx.serialization.Serializable
        data class RankTypes(var label: String = "", var value: BookDetailBrandResponse.BookDetailBrandEntity.RankType = BookDetailBrandResponse.BookDetailBrandEntity.RankType.REAL)
    }
}