package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryDetailCategoryEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页-分类详情-分类请求响应
 */
@Serializable
data class MarketHomeCategoryDetailCategoryResponse(
    var data: MutableList<MarketHomeCategoryDetailCategoryEntity> = mutableListOf()
) : SuperResponse()

