package com.sisyphe.gaea.pojo.request

/**
 * 文创馆-重点推荐商品列表页
 */
@kotlinx.serialization.Serializable
class CulturalMuseumImportantProdcutListRequest(
    /**
     * [分页]当前页码 ,示例值(1)
     */
    var pageNum: Int = 1,
    /**
     * [分页]每页记录数 ,示例值(10)
     */
    var pageSize: Int = 10,
)