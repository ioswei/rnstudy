package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章-商品信息
 */
@Serializable
@Parcelize
data class ArticleDetailHotInfo(
    /**
     *文章ID
     */
    var articleId: String? = "",
    /**
     * 收藏数
     */
    var collectionNum: Int = 0,
    /**
     *评论数
     */
    var commentNum: Int = 0,
    /**
     *浏览数
     */
    var viewNum: Int = 0,
    /**
     *是否收藏
     */
    var isCollection: Boolean? = false,
    /**
     *是否点赞
     */
    var isThumbsUp: Boolean? = false,
    /**
     *分享次数
     */
    var shareCount: Int? = 0,
    /**
     * 点赞数
     */
    var thumbsUpNum: Int = 0
) : Parcelable
