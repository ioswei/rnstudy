package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 获取数量
 */
@Serializable
data class GetNumberResponseX(
    var data: Int,
    @Transient
    var tag: String = ""
) : SuperResponse()