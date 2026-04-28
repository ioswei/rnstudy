package com.sisyphe.gaea.pojo.request

/**
 * 文创榜单-商品列表
 */
@kotlinx.serialization.Serializable
class CulturalMuseumBrandProdcutListRequest(
    /**
     * [分页]当前页码 ,示例值(1)
     */
    var pageNum: Int = 1,
    /**
     * [分页]每页记录数 ,示例值(10)
     */
    var pageSize: Int = 10,
    /**
     * 榜单类型,可用值:BA_TOTAL_RANKING
     */
    var rankType: String = "BA_TOTAL_RANKING",
    /**
     * 时间筛选类型,可用值:DAY,WEEK,MONTH
     */
    var rankTimeType: String = "DAY"
)