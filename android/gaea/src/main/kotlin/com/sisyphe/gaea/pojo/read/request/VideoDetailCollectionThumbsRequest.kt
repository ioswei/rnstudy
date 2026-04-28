package com.sisyphe.gaea.pojo.read.request

import kotlinx.serialization.Serializable

/**
 * 收藏/点赞（取消收藏/点赞）
 */
@Serializable
data class VideoDetailCollectionThumbsRequest(
    /**
     * 操作类型 1点赞/收藏 2取消点赞/收藏
     */
    var oprType: Int? = null,
    var videoId: String? = null
)