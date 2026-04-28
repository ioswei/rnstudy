package com.sisyphe.gaea.pojo.request

import android.os.Parcelable
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.UserEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize

@kotlinx.serialization.Serializable
data class BookCommentAndBookExtractRelatedRequest(val reviewId: String)


@kotlinx.serialization.Serializable
data class BookCommentAndBookExtractRelatedResponse(val data: DataEntity = DataEntity()) : SuperResponse() {

    @kotlinx.serialization.Serializable
    @Parcelize
    data class DataEntity(
        val title: String = "",
        val show: Boolean = false,
        val recommendResponse: ArrayList<BookCommentAndBookExtractRelatedEntity> = arrayListOf(),
    ) : Parcelable

    @kotlinx.serialization.Serializable
    @Parcelize
    data class BookCommentAndBookExtractRelatedEntity(
        /**
         * 书摘信息，资源为书摘时有值
         */
        val reviewAbstract: BookExtractCommentEntity.ExtractCommentEntity = BookExtractCommentEntity.ExtractCommentEntity(),

        /**
         * 书评信息，资源为书评时有值
         */
        val reviewComment: BookExtractCommentEntity.ExtractCommentEntity = BookExtractCommentEntity.ExtractCommentEntity(),

        /**
         * 书评书摘扩展信息
         */
        val reviewToolDTO: BookExtractCommentEntity.ToolInfoEntity = BookExtractCommentEntity.ToolInfoEntity(),

        /**
         * 用户信息
         */
        val reviewUser: UserEntity = UserEntity(),

        /**
         * 1-书评,2-书摘,3-视频,4-书单,5-阅读动态,可用值:1,2,3,4,5
         */
        val reviewType: Int = 0,

        /**
         * 副标题
         */
        var subTitle: String = "",
    ) : Parcelable
}