package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 亲情卡-限额
 */
@Serializable
data class FamilyCardLimitRequest(

    /**
     * 亲情卡凭证编码
     */
    var certificateCode: String = "",
    /**
     *是否清空限额 true:清空. false:不清空. 为false时subAccountLimit必填
     */
    var cleanLimit: String = "",
    /**
     *上限金额
     */
    var subAccountLimit: Double = 0.00,
)