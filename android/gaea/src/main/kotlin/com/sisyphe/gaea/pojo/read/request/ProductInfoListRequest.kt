package com.sisyphe.gaea.pojo.read.request

import kotlinx.serialization.Serializable

@Serializable
data class ProductInfoListRequest(var spuList: ArrayList<String>)