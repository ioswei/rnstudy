package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class BookListThumbsResponseX(var data: ThumbsBean? = null) : SuperResponse() {

    @Serializable
    data class ThumbsBean(
        var isThumbs: Boolean = false,
        var count: Int = 0,
    )
}