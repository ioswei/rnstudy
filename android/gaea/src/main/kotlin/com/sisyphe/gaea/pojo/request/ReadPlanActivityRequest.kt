package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ReadPlanActivityRequest(var readingPlanCode: String)