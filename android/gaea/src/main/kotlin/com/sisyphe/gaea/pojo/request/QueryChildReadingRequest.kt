package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class QueryChildReadingRequest(
    val age: Int? = null,
    val babyCode: String? = null
)