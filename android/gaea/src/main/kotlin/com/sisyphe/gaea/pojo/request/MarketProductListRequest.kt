package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
class MarketProductListRequest(

    var pageNum: Int = 1,
    var pageSize: Int = 9,
    var frontCategoryCode: List<String>? = null,

    /**
     * (boolean, optional): 通过价格排序
     */
    var orderByPrice: Boolean? = null,
    /**
     * (boolean, optional): 通过销量排序
     */
    var orderBySoldVolume: Boolean? = null,

    /**
     * (boolean, optional): 排序true倒序,false升序，默认升序
     */
    var orderDesc: Boolean = false,

    /**
     * (boolean, optional): 选中分类code
     */
    var type: Int = 1,
)