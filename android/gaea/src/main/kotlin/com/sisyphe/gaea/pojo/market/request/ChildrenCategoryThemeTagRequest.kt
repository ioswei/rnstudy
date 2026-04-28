package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class ChildrenCategoryThemeTagRequest(
    /**
     * 年龄标签code
     */
    var ageTagCode: String,
    /**
     * 少儿主题一级分类code
     */
    var childTopicCategoryCode: String
)