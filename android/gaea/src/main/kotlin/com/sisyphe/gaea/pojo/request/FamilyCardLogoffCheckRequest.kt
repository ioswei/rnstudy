package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 亲情卡-注销亲情卡前置检查
 */
@Serializable
data class FamilyCardLogoffCheckRequest(

    /**
     * 亲情卡凭证编码
     */
    var certificateCode: String = "",
)