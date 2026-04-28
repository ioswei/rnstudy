package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class RecordFootprintRequest(val spuCode: String? = null)