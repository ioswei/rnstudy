package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ReviewInfoRequest(
    /**
     * 是否获取关联数据信息，默认是
     */
    var getBookInfo: Boolean = true,
    /**
     * 是否获取收藏统计信息，默认是
     */
    var getCollectInfo: Boolean = true,
    /**
     * 是否获取评论统计信息，默认是
     */
    var getCommentInfo: Boolean = true,
    /**
     * 是否获取点赞统计信息，默认是
     */
    var getThumbsInfo: Boolean = true,
    /**
     * 是否获取关联用户信息，默认是
     */
    var getUserInfo: Boolean = true,
    /**
     * 资源id
     */
    var reviewId: String,
)