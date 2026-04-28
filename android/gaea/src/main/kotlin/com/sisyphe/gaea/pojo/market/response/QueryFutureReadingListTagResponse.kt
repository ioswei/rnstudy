package com.sisyphe.gaea.pojo.market.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class QueryFutureReadingListTagResponse(var data: MutableList<TagEntity> = mutableListOf()) : SuperResponse() {


    @Serializable
    @Parcelize
    data class TagEntity(
        /**
         * 用于搜索
         */
        var tagCode: String = "",
        /**
         * 显示名称
         */
        var tagName: String = "",

        @Transient
        var isSelect: Boolean = false,
    ) : Parcelable
}