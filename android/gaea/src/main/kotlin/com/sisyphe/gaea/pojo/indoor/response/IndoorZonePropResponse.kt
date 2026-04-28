package com.sisyphe.gaea.pojo.indoor.response

import com.sisyphe.gaea.entity.IndoorEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class IndoorZonePropResponse(var data: ArrayList<IndoorEntity> = arrayListOf()) : SuperResponse()