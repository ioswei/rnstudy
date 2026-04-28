package com.sisyphe.gaea.pojo.request

import java.io.Serializable

/**
 * 消息通知-评论
 */
@kotlinx.serialization.Serializable
data class MessageNotifyInCommentRequest(
    var pageNum: Int = 0,
    var pageSize: Int = 0,
) : Serializable