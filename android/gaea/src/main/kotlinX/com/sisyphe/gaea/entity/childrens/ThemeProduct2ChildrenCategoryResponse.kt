package com.sisyphe.gaea.entity.childrens

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * 少儿馆分类-商品
 */
@Serializable
data class ThemeProduct2ChildrenCategoryResponse(var data: PageEntity<GoodsEntity> = PageEntity()) : SuperResponse()