package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章重磅信息
 */
@Serializable
@Parcelize
data class ArticleHeavyInfo(
    /**
     *标题
     */
    var title: String? = "",
    /**
     * 文章简介
     */
    var description: String? = "",
    /**
     *展示图片
     */
    var showImgDTO: ArticleShowImgInfo? = null,
    /**
     *文章类型 book书单 column专栏 blockbuster重磅 rank榜单 topic话题 activity活动
     */
    var style: String? = "",
    /**
     *点赞数
     */
    var thumbsUpNum: Int = 0,
    /**
     *评论数
     */
    var commentNum: Int = 0,
    /**
     *浏览数
     */
    var viewNum: Int = 0,
    /**
     *收藏数-仅重磅返回
     */
    var collectionNum: Int = 0,
    /**
     *文章ID
     */
    var articleId: String = "",
    /**
     *状态 0创作中,1待审核,2审核未通过,3待发布,4已发布,5已删除
     */
    var status: Int? = 0

) : Parcelable
