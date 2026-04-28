package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class SearchFilterResponse(
    /**
     * true 未触发敏感词， false 触发敏感词
     */
    var data: Boolean = true
) : SuperResponse()