package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

/**
 * 榜单详情头部基础信息
 */
@kotlinx.serialization.Serializable
data class ThemeBrandDetailBaseInfoResponse(var data: CategoryBrandBaseInfoResponse = CategoryBrandBaseInfoResponse()) : SuperResponse() {

    @kotlinx.serialization.Serializable
    data class CategoryBrandBaseInfoResponse(
        var description: String = "",
        var name: String = "",
        var top: Int = 0,
    )
}