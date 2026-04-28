package com.sisyphe.gaea.pojo.request.article

import kotlinx.serialization.Serializable

/**
 * 文章分类获取
 * @param channelId  文章发布渠道，1聚焦首页、2商品详情、3搜索、4列表页
 */
@Serializable
data class ArticleCategoryRequest(
    var channelId: Int = 4,
)