package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ThemeSearchBookSubscribe(val tagCode: String?, val categoryCode: String? = null)
