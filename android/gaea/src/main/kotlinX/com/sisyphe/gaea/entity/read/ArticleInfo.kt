package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章-信息
 */
@Serializable
@Parcelize
data class ArticleInfo(
    /**
     *文章ID
     */
    var articleId: String = "",
    /**
     * 标题
     */
    var title: String = "",
    /**
     * 文章简介
     */
    var description: String = "",
    /**
     * 文章详情
     */
    var content: String = "",
    /**
     * 状态 0创作中,1待审核,2审核未通过,3待发布,4已发布,5已删除
     */
    var status: Int = 0,
    /**
     * 文章类型 book书单 column专栏 blockbuster重磅 rank榜单 topic话题 activity活动
     */
    var style: String = "",
    /**
     *文章商品信息
     */
    var goodsDTOS: MutableList<ArticleProductInfo>? = null,
    /**
     *展示图片
     */
    var showImgDTO: ArticleShowImgInfo? = null,
    /**
     * 活动视频
     */
    var activityVideo: String = "",
    /**
     * 视频封面
     */
    var activityVideoCoverImg: String = "",
    /**
     *
     */
    var bookCategoryDTOS: MutableList<ArticleDetailCategoryInfo>? = mutableListOf(),

    /**
     * 图片展示样式
     */
    var showImgTypeEnum: ShowImgTypeEnum = ShowImgTypeEnum.HOME

) : Parcelable {

    enum class ShowImgTypeEnum {
        /**
         * 主图
         */
        DETAIL,

        /**
         * 多书
         */
        HOME
    }

    @Serializable
    @Parcelize
    data class ArticleDetailCategoryInfo(

        /**
         * 分类
         */
        var bookCategoryPathName: String = "",
        /**
         *分类id
         */
        var bookCategoryId: String = ""

    ) : Parcelable

}
