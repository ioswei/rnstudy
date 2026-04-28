package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class ChildrenCategoryThemeProductRequest(
    /**
     * 年龄标签code.当选择全部时，可不传值
     */
    var ageTagCode: String?,
    /**
     * 少儿主题分类或标签code
     */
    var childTopicTagCode: String,
    /**
     *升序降序,可用值:ASC,DESC
     */
    var orderDirection: String,
    /**
     *排序字段
     */
    var orderField: MutableList<String>,
    /**
     *[分页]当前页码 ,示例值(1)
     */
    var pageNum: Int,
    /**
     *[分页]每页记录数 ,示例值(10)
     */
    var pageSize: Int = 10,
)