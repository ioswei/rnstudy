package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
class SquarePublishDraftEntity(
    /**
     * 标题/书摘
     */
    var reviewTitle: String = "",
    /**
     * 书评内容/书摘随记
     */
    var reviewContext: String = "",
    /**
     * 页码
     */
    var pageNum: Int? = null,
    /**
     * 关联书籍
     */
    var bookEntity: GoodsEntity? = null,
    /**
     * 关联书籍颜色
     */
    var picColour: String = "",
) : Parcelable