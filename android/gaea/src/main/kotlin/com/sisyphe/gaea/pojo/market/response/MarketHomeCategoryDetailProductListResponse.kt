package com.sisyphe.gaea.pojo.market.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页-分类详情-分类请求响应
 */
@Serializable
data class MarketHomeCategoryDetailProductListResponse(
    var data: PageEntity<GoodsEntity> = PageEntity()
) : SuperResponse()

