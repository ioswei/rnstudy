package com.sisyphe.gaea.pojo.market.request

import kotlinx.serialization.Serializable

@Serializable
data class MarketProductRequest(
    /**
     * 类型 1推荐好物、2角落好书(过期兼容)、3最新上架、4限时特惠(过期兼容) 、5精品畅销、6角落好书NEW、7独家定制
     */
    var type: Int = 1,
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    /**
     * 定制好书使用
     * 独家定制二级tag 空默认查询全部 5西西弗推石文化定制出品 6独家特供 7独家文创
     */
    var tagList: ArrayList<String>? = null,
    /**
     * 除定制好书使用
     */
    var frontCategoryCode: String? = null,
    /**
     * 排序顺序 [com.sisyphe.gaea.entity.SortDirection]
     */
    var orderDirection: String? = null,
    /**
     * 排序字段 [com.sisyphe.gaea.entity.SortEntity]
     */
    var orderField: ArrayList<String> = arrayListOf(),
)