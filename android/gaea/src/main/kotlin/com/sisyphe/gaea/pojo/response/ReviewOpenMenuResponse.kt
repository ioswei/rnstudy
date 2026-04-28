package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class ReviewOpenMenuResponse(var data: DataBean? = null) : SuperResponse() {
    @Serializable
    @Parcelize
    data class DataBean(
        var books: Boolean = true,
        var cultural: Boolean = true,
        var review: Boolean = true,
    ) : Parcelable
}