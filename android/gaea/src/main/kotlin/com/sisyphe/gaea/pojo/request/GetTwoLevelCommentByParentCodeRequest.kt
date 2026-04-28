package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 查询一级评论下的(二级评论)
 */
@Serializable
data class GetTwoLevelCommentByParentCodeRequest(
    /**
     * 是否包含 true=包含、false=不包含
     */
    var contains: Boolean = false,

    /**
     * 方向 取值（上=UP、下=DOWN）
     */
    var direction: String = "DOWN",

    /**
     * 评论Code（通过code作为起点开始，根据方向取值）
     */
    var commentCode: String? = null,

    /**
     * 主键ids
     */
    var ids: MutableList<String>? = null,

    /**
     * 评论Code （必须是一级评论code）
     */
    var parentCommentCode: String? = null,

    /**
     * 排序 true=倒序、false=正序（都是按照创建时间）
     */
    var sort: Boolean? = true,

    /**
     * 排序 true=正序、false=倒序（都是按照创建时间）
     */
    var stepLength: Int? = 10,
)