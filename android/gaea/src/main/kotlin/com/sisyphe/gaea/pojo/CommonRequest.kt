package com.sisyphe.gaea.pojo

import kotlinx.serialization.Serializable

@Serializable
data class CommonRequest(var pageNum: Int, var pageSize: Int = 10)