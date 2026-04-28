package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.read.entity.VideoBaseBean

@kotlinx.serialization.Serializable
data class BookDetailVideoResponse(var data: VideoBaseBean? = null) : SuperResponse()