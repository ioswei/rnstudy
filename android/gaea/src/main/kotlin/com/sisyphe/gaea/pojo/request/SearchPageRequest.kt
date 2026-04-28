package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * @searchPageDetailChannel 渠道,可用值:1-APP,2-少儿馆,3-门店找书,4-UGC
 */
@Serializable
data class SearchPageRequest(var searchPageDetailChannel: String)