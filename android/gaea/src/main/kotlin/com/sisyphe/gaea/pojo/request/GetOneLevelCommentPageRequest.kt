package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 分页查询全部评论页列表(一级评论)
 */
@Serializable
data class GetOneLevelCommentPageRequest(
    /**
     * 页码
     */
    var pageNum: Int = 0,

    /**
     * 分页大小
     */
    var pageSize: Int = 0,

    /**
     * 关联ID
     */
    var refId: String? = null,

    /**
     * 关联类型 1文章、2阅历、3商品、4天地千问、5文化活动、6作家详情
     */
    var refType: Int = 1,

    /**
     * 类型 1默认 2最新
     */
    var type: String? = null,

    /**
     * 精选是否置顶（1：置顶 不传或者0为不置顶）
     */
    var top: Int = 0,
)