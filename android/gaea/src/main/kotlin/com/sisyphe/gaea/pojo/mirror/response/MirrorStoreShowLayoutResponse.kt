package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.StoreShowLayoutEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class MirrorStoreShowLayoutResponse(var `data`: StoreShowLayoutEntity = StoreShowLayoutEntity()) : SuperResponse()