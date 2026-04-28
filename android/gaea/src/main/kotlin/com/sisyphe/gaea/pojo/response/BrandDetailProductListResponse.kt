package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity

/**
 * 榜单详情商品列表
 */
@kotlinx.serialization.Serializable
data class BrandDetailProductListResponse(var data: PageEntity<GoodsEntity> = PageEntity()) : SuperResponse()