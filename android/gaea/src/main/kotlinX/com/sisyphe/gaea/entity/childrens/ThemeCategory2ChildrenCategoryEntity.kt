package com.sisyphe.gaea.entity.childrens

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 少儿馆-分类实体
 */
@Serializable
data class ThemeCategory2ChildrenCategoryEntity(
    /**
     * 分类code
     */
    var categoryCode: String = "",
    /**
     * 分类名
     */
    var categoryName: String = "",
    /**
     *少儿主题标签子标签组（该标签列表只存在于少儿主题标签查询接口：/child/category/list-child-topic-tag）
     */
    var tags: MutableList<ThemeSubTag2ChildrenCategoryEntity> = mutableListOf(),

    /**
     * 处理按钮选中状态
     */
    @Transient
    var isSelect: Boolean = false,
    /**
     * 最后一条为虚拟数据，用于处理最后一条实际数据的圆角问题
     */
    @Transient
    var isVirtually: Boolean = false,
)