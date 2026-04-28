package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class SearchPressProductRequest(
    /**
     * 出版社名称
     */
    var pressName: String? = null,
    /**
     * 升序降序,可用值:ASC,DESC
     */
    var orderDirection: String? = null,
    /**
     * 排序字段
     */
    var orderField: MutableList<String>? = null,
    var pageSize: Int = 10,
    var pageNum: Int? = null,
    /**
     * 搜索类型[出版社,出版品牌],不填/填错默认搜索出版社名称,
     */
    var type: String? = null,
)