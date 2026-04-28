package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ArticleCollectionListRequest(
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
    /**
     * 类型(1:图书 2:咖啡 3:文创)
     */
    var goodsContentType: String? = null,
    /**
     * 是否过滤不可用的书单 1过滤 null 不过滤（个人中心需过滤不可用书单，个人收藏等需展示不可用书单）
     */
    var disabledFilter: String? = null,
)