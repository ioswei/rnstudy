package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章-展示图片
 */
@Serializable
@Parcelize
data class ArticleShowImgInfo(
    /**
     *文章详情顶部背景图
     */
    var detailImg: String = "",
    /**
     * 卡片封面图
     */
    var homeImg: String = "",
    /**
     *列表展示封面图
     */
    var listImg: String = "",
    /**
     *海报分享图
     */
    var shareImg: String = "",

    /**
     * 显示渠道 首页HOME 列表LIST 详情顶部DETAIL 海报分享SHARE
     */
    var showChannel: String = "",
    /**
     * 图片,多图之间,分隔
     */
    var image: String = "",
    /**
     * 是否上传有封面图
     */
    var isCardImage: Boolean = true,
) : Parcelable
