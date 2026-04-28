package com.sisyphe.gaea.pojo.response

import kotlinx.serialization.Serializable

@Serializable
data class JumpClipboardEntity(
    var type: String = "",
    /** 副标题 */
    var data: DataEntity? = null
)

@Serializable
data class DataEntity(
    var linkType: String = "",
    var skipValue: String = "",
)


