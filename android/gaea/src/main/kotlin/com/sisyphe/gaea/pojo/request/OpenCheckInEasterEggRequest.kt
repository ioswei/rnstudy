package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class OpenCheckInEasterEggRequest(val id: Int, val ruleId: Int)