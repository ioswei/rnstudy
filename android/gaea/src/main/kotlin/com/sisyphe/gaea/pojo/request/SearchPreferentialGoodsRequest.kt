package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 活动详情-搜索商品
 */
@Serializable
data class SearchPreferentialGoodsRequest(
    /**
     * 活动code
     */
    var activityCode: String? = null,
    /**
     * 搜索关键词
     */
    var keyWord: String? = null,

    /**
     * 商品类型 1图书 3文创
     */
    var spuType: Int = 0,
    /**
     * 类型 1文章 2商品
     */
    var type: Int = 2,
    /**
     * 分页-当前页码 ,示例值(1)
     */
    var pageNum: Int = 1,
    /**
     * 分页-每页记录数 ,示例值(10)
     */
    var pageSize: Int = 10,

    var orderField: ArrayList<String> = arrayListOf(),

    var orderDirection: String? = null
)