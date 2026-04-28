package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class GuessWhatRequest(var pageNum: Int = 1, var pageSize: Int = 3, var spuCode: String)