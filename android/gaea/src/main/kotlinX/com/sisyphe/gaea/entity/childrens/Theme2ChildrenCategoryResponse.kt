package com.sisyphe.gaea.entity.childrens

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 少儿馆-分类-少儿主题（一级分类）
 */
@Serializable
data class Theme2ChildrenCategoryResponse(var data: MutableList<ThemeCategory2ChildrenCategoryEntity> = mutableListOf()) : SuperResponse()