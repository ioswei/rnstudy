package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

/**
 * 年度榜单详情头部基础信息
 */
@kotlinx.serialization.Serializable
data class AnnualBrandDetailBaseInfoResponse(var data: AnnualBrandBaseInfoResponse = AnnualBrandBaseInfoResponse()) : SuperResponse() {

    @kotlinx.serialization.Serializable
    data class AnnualBrandBaseInfoResponse(
        var description: String = "",
        var name: String = "",
        var top: Int = 0,
        var yearRank: String = "",
        var yearSubs: ArrayList<CategoryBean> = arrayListOf()
    ) {

        @kotlinx.serialization.Serializable
        data class CategoryBean(var rankYearSubId: Int = 0, var rankYearSubName: String = "")
    }
}