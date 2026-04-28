package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 * 加入购物袋
 */
@Serializable
data class FindIntegralProductPageRequest(var pageNum: Int, var pageSize: Int)