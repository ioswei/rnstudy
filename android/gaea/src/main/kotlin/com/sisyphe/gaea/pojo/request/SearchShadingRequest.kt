package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * @param searchShadingChannel 搜索渠道（1-商城,2-首页,3-少儿馆,4-门店找书,6-动漫馆）
 */
@Serializable
data class SearchShadingRequest(val searchShadingChannel: String)