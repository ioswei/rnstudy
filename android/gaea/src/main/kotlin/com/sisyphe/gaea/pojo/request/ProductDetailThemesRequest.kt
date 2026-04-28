package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ProductDetailThemesRequest(
    var spuCode: String?,
    var releaseChannel: Int = 2,
    var onlyRelease: Boolean = true,
    var pageNum: Int = 1,
    var pageSize: Int = 3,
    /**
     * 文章类型 book书单 column专栏 blockbuster重磅 rank榜单 topic话题 activity活动
     */
    var style:String?=null
)