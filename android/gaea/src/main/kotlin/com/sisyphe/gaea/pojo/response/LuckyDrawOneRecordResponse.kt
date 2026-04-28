package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 积分抽奖记录
 */
@Serializable
data class LuckyDrawOneRecordResponse(var data: LuckyDrawRecordResponse.DataBean? = null) : SuperResponse()