package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity

/**
 * 文创馆-（榜单、重点推荐页）商品列表（分页）
 */
@kotlinx.serialization.Serializable
data class CulturalMuseumProductListResponse(var data: PageEntity<GoodsEntity> = PageEntity()) : SuperResponse()
