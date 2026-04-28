package com.sisyphe.gaea.pojo.request

import java.io.Serializable

/**
 * 举报评论
 */
@kotlinx.serialization.Serializable
data class CommentReportRequest(
    var commentCode: String, // 评价ID
    var tipoffCode: String, // 举报原因code
    var tipoffReason: String, // 举报原因
) : Serializable