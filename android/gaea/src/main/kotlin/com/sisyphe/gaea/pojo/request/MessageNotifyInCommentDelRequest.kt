package com.sisyphe.gaea.pojo.request

import java.io.Serializable

/**
 * 消息通知-评论
 */
@kotlinx.serialization.Serializable
data class MessageNotifyInCommentDelRequest(
    var commentCode: String = "",
) : Serializable