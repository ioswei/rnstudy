package com.sisyphe.gaea.pojo.read.request

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 查询推荐书单页-分类热门数据|查询推荐书单页-分类二级数据
 */
@Serializable
@Parcelize
data class HotByCategoryRequest(
    /**
     * 分类ID,分类链路没有时传
     */
    var categoryId: Int? = 0,
    /**
     * 分类链路，-分隔，优先传
     */
    var categoryPath: String? = "",
    /**
     * 是否查询已发布
     */
    var onlyRelease: Boolean? = true,
    /**
     * 文章发布渠道 1聚焦首页 2商品详情页 3搜索 4列表页
     */
    var releaseChannel: Int? = 1,
    /**
     * 文章类型 book书单 column专栏
     */
    var style: String? = "",
) : Parcelable
