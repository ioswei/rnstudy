package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ActivityArticlePublisherRequest(
    /**
     * 推荐语
     */
    var remarks: String? = null,
    /**
     * 书单合成图片
     */
    var bookListImage: String = "",
    /**
     * 书单书籍信息集合
     */
    var bookList: MutableList<CommitBookInfo> = mutableListOf()
)

@Serializable
data class CommitBookInfo(
    /**
     *spuCode 仅书籍为存在数据时
     */
    var spuCode: String? = null,
    /**
     *书名 仅为用户录入书籍
     */
    var bookName: String? = null,
    /**
     *图书封面 仅为用户录入书籍
     */
    var bookImages: String? = null
)
