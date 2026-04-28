package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章详情-信息
 */
@Serializable
@Parcelize
data class ArticleDetailInfo(
    /**
     *文章ID
     */
    var articleId: String = "",
    /**
     * 内嵌h5页面地址
     */
    var pageUrl: String = "",
    /**
     * h5分享页面地址
     */
    var shareUrl: String = "",
    /**
     * 文章类型
     */
    var style: ArticleStyle = ArticleStyle.book,
    /**
     * 文章基本信息
     */
    var articleBaseDTO: ArticleInfo? = null,

    ) : Parcelable {

    enum class ArticleStyle(val describe: String) {
        /**
         * 书单
         */
        book("书单"),

        /**
         * 专栏
         */
        column("专栏"),

        /**
         * 重磅
         */
        blockbuster("重磅"),

        /**
         * 榜单
         */
        rank("榜单"),

        /**
         * 话题
         */
        topic("话题"),

        /**
         * 活动
         */
        activity("活动")
    }
}
