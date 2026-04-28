package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 * 积分兑换记录
 */
@Serializable
data class UserIntegralRecordConversionRequest(var pageNum: Int, var pageSize: Int, var orderCode: String? = null)