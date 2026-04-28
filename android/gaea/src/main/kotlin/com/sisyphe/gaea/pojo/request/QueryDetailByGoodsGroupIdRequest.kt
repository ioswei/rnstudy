package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class QueryDetailByGoodsGroupIdRequest(
    /**
     * 阅读计划内容唯一编码
     */
    var frontCategoryCode: MutableList<String>? = null,
    /**
     * 商品过滤标记
     */
    var goodsFilterTypeEnums: MutableList<String>? = null,
    /**
     * 商品组ID
     */
    var goodsGroupId: String? = null,
    /**
     * 最高价
     */
    var maxPrice: String? = null,
    /**
     * 最低价
     */
    var minPrice: String? = null,
    /**
     * 升序降序,可用值:ASC,DESC
     */
    var orderDirection: String? = null,
    /**
     * 排序字段
     */
    var orderField: MutableList<String> = mutableListOf(),
    /**
     * [分页]当前页码 ,示例值(1)
     */
    var pageNum: Int = 1,
    /**
     * [分页]每页记录数 ,示例值(10)
     */
    var pageSize: Int = 10
)
