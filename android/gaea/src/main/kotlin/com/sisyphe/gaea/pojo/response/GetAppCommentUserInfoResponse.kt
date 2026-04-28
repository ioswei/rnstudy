package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class GetAppCommentUserInfoResponse(var data: PageEntity<DataDTO>? = null) : SuperResponse() {

    @Serializable
    @Parcelize
    data class DataDTO(
        /**
         * 头像
         */
        var avatarUrl: String = "",
        /**
         * 昵称
         */
        var name: String = "",
    ) : Parcelable
}