package com.sisyphe.gaea.entity.childrens

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 少儿馆-分类-主题子（二级）分类和主题子分类标签（三级分类）
 */
@Serializable
data class ThemeTag2ChildrenCategoryResponse(var data: MutableList<ThemeCategory2ChildrenCategoryEntity> = mutableListOf()) : SuperResponse()