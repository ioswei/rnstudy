package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class FamilyCardRedPointCommitRequest(
    /**
     * 用户飘红类型 1 亲情卡 2 待领取 3 我的卡包亲情卡新功能飘红
     */
    var type: Int = 0,
)