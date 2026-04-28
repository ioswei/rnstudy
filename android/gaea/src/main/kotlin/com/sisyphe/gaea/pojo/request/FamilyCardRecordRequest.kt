package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 亲情卡-取消/删除赠送
 */
@Serializable
data class FamilyCardRecordRequest(

    /**
     * 邀请记录id
     */
    var inviteId: String? = null,
)