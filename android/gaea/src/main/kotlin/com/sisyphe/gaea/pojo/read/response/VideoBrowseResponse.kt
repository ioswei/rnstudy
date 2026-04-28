package com.sisyphe.gaea.pojo.read.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.read.entity.VideoBrowseEntity
import kotlinx.serialization.Serializable

@Serializable
data class VideoBrowseResponse(var data: MutableList<VideoBrowseEntity> = mutableListOf()) :
    SuperResponse()