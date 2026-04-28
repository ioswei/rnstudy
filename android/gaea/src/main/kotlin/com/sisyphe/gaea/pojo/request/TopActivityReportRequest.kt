package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable


@Serializable
data class TopActivityReportRequest(
    var channel: Int? = null,
    var orderCode: String? = null,
    var spuCode: String? = null,
    var type: Int,
    var userUuid: String? = null,
)