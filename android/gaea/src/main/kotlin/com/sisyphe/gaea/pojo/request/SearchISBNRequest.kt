package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class SearchISBNRequest(
    /**
     * isbn
     */
    var isbn: String? = null,
    /**
     * 1-相机 2-手动录入
     */
    var scanType: Int? = null,

    var stationCode: String? = null,
)