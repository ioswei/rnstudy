package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ArticleFabulousListRequest(
    var userCode: String? = null,
    var pageNum: String? = null,
    var pageSize: String? = null,
    /**
     * 是否只查询已发布
     */
    var onlyRelease: Boolean? = false,
    /**
     * 文章发布渠道 0其他 1聚焦首页 2商品详情页 3搜索 4频道页
     */
    var releaseChannel: String? = "0",
)