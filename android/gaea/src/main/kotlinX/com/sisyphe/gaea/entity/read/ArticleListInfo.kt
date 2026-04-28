package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章列表信息
 */
@Serializable
@Parcelize
data class ArticleListInfo(
    /**
     *文章ID
     */
    var articleId: String = "",
    /**
     *收藏数-仅重磅返回
     */
    var collectionNum: Int = 0,
    /**
     * 文章简介
     */
    var description: String? = "",
    /**
     *状态 0创作中,1待审核,2审核未通过,3待发布,4已发布,5已删除
     */
    var status: Int? = 0,
    /**
     *文章类型 book书单 column专栏 blockbuster重磅 rank榜单 topic话题 activity活动
     */
    var style: String? = "",
    /**
     *点赞数
     */
    var thumbsUpNum: Int = 0,
    /**
     *浏览数
     */
    var viewNum: Int = 0,
    /**
     *标题
     */
    var title: String? = "",
    /**
     * 商品数量
     */
    var goodsCount: Int? = 0,
    /**
     * 商品数量（作者详情使用）
     */
    var goodsTotal: Int? = 0,
    /**
     * 展示图片
     */
    var showImgDTO: ArticleShowImgInfo? = null,
    /**
     * 展示图片（作者详情使用）
     */
    var articleShowImgDTOS: MutableList<ArticleShowImgInfo>? = null,

    /**
     * 收藏时间
     */
    var collectionTime: String? = "",

    /**
     * 点赞时间
     */
    var thumbUpTime: String? = "",

    /**
     *文章商品信息
     */
    var goodsDTOS: MutableList<ArticleProductInfo>? = null,

    /**
     *展示标签,分类之间,分隔
     */
    var showCategoryId: String? = "",

    /**
     *展示标签,分类之间,分隔
     */
    var showCategoryName: String? = "",

    /**
     *评论数
     */
    var commentNum: Int = 0,

    /**
     * 用户触发长按删除标记位
     */
    var userDelete: Boolean = false,

    ) : Parcelable {
    /**
     * 是否收藏(用于我的收藏界面-做判断)
     */
    var isFavorites: Boolean = true
}
