package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class RefundReasonListResponseX(var data: MutableList<DataBean>? = null) : SuperResponse() {

    @Serializable
    @Parcelize
    data class DataBean(
        var id: String? = null,
        var content: String? = null,
        var type: String? = null,
        var sort: String? = null,
        /**
         * 1可编辑 0不可编辑
         */
        var editStatus: String? = null,
        var isSelect: Boolean = false
    ) : Parcelable
}