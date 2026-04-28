package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundTagIsSelectResponse(var data: Boolean) : SuperResponse()