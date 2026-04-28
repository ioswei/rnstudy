package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class QuestionEntity(
    // 问题代码
    val code: String = "",
    // 问题内容
    val content: String = "",
    // 创建时间
    val createTime: String = "",
    val id: String = "",
    // 图片
    val image: String = "",
    // 分享Url
    val shareUrl: String = "",

    var commentNum: Int = 0,
) : Parcelable