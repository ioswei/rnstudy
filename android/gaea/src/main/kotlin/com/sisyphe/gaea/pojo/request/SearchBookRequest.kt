package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class SearchBookRequest(
    var keywords: String? = null,
    var pageNum: Int = 1,
    var pageSize: Int = 10,

    /**
     * 商品类型 1图书 3文创",
     */
    var spuType: Int? = null,

    /**
     * 站点编码
     */
    var stationCode: String? = null,
    var orderField: ArrayList<String> = arrayListOf(),
    var orderDirection: String? = null,
    /**
     * 是否上传搜索记录
     */
    var isUploadSearch: Boolean = false,
    /**
     * 1-APP,2-少儿馆,3-门店找书,可用值:1,2,3
     */
    var searchPageDetailChannel: Int = 3,
)