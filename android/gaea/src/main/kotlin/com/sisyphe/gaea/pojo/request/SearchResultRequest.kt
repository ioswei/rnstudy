package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 获取搜索结果
 */
@Serializable
data class SearchResultRequest(
    /**
     * 搜索关键字
     */
    var searchKey: String,
    /**
     * 1-APP,2-少儿馆,3-门店找书,4-UGC,可用值:1,2,3,4
     */
    var searchPageDetailChannel: String,
    /**
     * 搜索纠正词
     */
    var correctKey: String? = null,
//    /**
//     * 最佳匹配有作者时填这个,商品authorCode需过滤此值
//     */
//    var neAuthorCode: String? = null,
    /**
     * 搜索类型,可用值:1-综合,2-商品,3-文章,4-用户,5-文创
     */
    var searchType: String,
    var pageNum: Int = 1,
    var pageSize: Int = 10,
    /**
     * 站点编码
     */
    var stationCode: String? = null,
    /**
     * 排序字段,可用:
     * PUBLISH_TIME,SOLD_VOLUME,SALE_AMOUNT_30_D,SOLD_OUT,DISPLAY_VALUE,PRICE,HEAT,LAST_RELEASE_TIME
     */
    var orderField: ArrayList<String>? = arrayListOf(),
    var orderDirection: String? = null,
    var spuCodeNotIn: ArrayList<String>? = arrayListOf(),
    /**
     * 是否仅看有货
     */
    var onlyHasStock: Boolean = false
)