package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class SearchUploadRequest(var searchHistory: MutableList<DataBean>? = null) {
    @Serializable
    data class DataBean(
        var searchKey: String? = "",
        var searchTime: String? = "",
        /**
         * 1-APP,2-少儿馆,3-门店找书,7-动漫馆 可用值:1,2,3,7
         */
        var searchDiscoveryChannel: String? = ""
    )
}