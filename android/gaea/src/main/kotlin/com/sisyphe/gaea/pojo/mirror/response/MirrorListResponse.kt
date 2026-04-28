package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.StoreInfoEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class MirrorListResponse(var data: ArrayList<StoreInfoEntity> = arrayListOf()) : SuperResponse()