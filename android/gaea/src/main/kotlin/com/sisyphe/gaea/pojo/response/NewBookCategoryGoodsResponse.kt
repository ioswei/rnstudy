package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * 新品分类商品
 */
@Serializable
data class NewBookCategoryGoodsResponse(var data: PageEntity<GoodsEntity> = PageEntity()) : SuperResponse()