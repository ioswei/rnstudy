package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.entity.CommentEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.toolkit.PaletteEnum
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
@Parcelize
data class CalenderConfigResponseX(var `data`: Data = Data()) : SuperResponse(), Parcelable {

    @Serializable
    @Parcelize
    data class Data(
        var calendarDate: Long = System.currentTimeMillis(),
        var specialDay: String = "",
        var ask: String = "",
        var id: String = "",
        var commentCount: Int = 0,
        var appImgUrl: String = "",
        var bookName: String = "",
        var excerpt: String = "",
        var author: String = "",
        var press: String = "",
        @Transient
        var paletteEnum: PaletteEnum = PaletteEnum.DEFAULT,
        /**
         * 作者名称
         */
        var authorAdapter: ArrayList<AuthorBean> = arrayListOf(),
        /**
         * 精选推荐评论列表
         */
        var recommendComments: ArrayList<CommentEntity> = arrayListOf(),
        var lunarCalendar: String = "",
        /**
         * 阅历缩略图地址
         */
        var thumbnailUrl: String = "",
        @Transient
        var commentsUserList: MutableList<GetAppCommentUserInfoResponse.DataDTO> = mutableListOf(),
    ) : Parcelable
}