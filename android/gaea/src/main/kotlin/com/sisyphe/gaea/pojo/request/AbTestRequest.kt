package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
class AbTestRequest (var functionTypeEnums: MutableList<String>? = mutableListOf())