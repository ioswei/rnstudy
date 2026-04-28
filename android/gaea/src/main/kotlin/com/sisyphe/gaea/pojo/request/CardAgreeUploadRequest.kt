package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable


/**
 * 储值卡协议同意上报
 */
@Serializable
data class CardAgreeUploadRequest(
    val certificateCode: String = "",
    val pageNum: Int = 0,
    val pageSize: Int = 0,
)