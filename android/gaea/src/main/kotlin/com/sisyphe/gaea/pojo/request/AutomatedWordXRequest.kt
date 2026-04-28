package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 获取联想词
 * @searchKey:搜索关键字
 * @searchType:搜索内容,可用值:1-综合,2-商品,3-文章,4-用户,5-文创
 */
@Serializable
data class AutomatedWordXRequest(
    var searchKey: String,
    var searchType: String,
    /**
     * 1-APP,2-少儿馆,4-门店找书,可用值:1,2,4
     */
    var searchPageDetailChannel: String
)