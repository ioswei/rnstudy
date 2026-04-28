package com.sisyphe.gaea.pojo.valuecard.response

import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 查询用户储值卡列表
 */
@Serializable
data class MoneyCardListResponse(var data: StoredValueCardEntity? = null) : SuperResponse()
