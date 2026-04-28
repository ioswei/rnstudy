package com.sisyphe.gaea.entity.childrens

import kotlinx.serialization.Serializable

/**
 * 少儿馆-分类-少儿主题标签子标签
 */
@Serializable
data class ThemeSubTag2ChildrenCategoryEntity(
    /**
     *标签code
     */
    var tagCode: String,
    /**
     *	标签名
     */
    var tagName: String,

    /******************************以下非接口返回****************************/
    /**
     * 处理按钮选中状态
     */
    var isSelect: Boolean = false,
)
