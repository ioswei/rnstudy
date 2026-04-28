package com.sisyphe.gaea.entity

import kotlinx.serialization.Serializable

@Serializable
data class ProductGroupRequest(val skuCode: String? = null, val spuCode: String)