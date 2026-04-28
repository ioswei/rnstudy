package com.sisyphe.gaea.pojo.read.entity

import android.os.Parcelable
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.UserEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 视频详情实体
 */
@Serializable
@Parcelize
class VideoDetailEntity(
    /**
     * 评论列表
     */
    var appCommentListV2DTOS: MutableList<CommentEntity> = mutableListOf(),
    /**
     * 推荐好物（商品列表）
     */
    var goodsSearchResponseDTO: MutableList<GoodsEntity> = mutableListOf(),
    /**
     * 更多推荐（文章）
     */
    var moreArticleRecommends: MutableList<VideoArticleBean> = mutableListOf(),
    /**
     * 更多推荐（视频）
     */
    var moreVideoBaseFrontDTOS: MutableList<VideoBaseBean> = mutableListOf(),
    /**
     * 基础视频
     */
    var videoBaseFrontDTO: VideoBaseBean? = null,
    /**
     * 人物（作者）
     */
    var videoRelatedPersonFrontDTO: MutableList<VideoPersonBean> = mutableListOf(),
    /**
     * 收藏数
     */
    var collectionNum: Int = 0,
    /**
     * 评论数
     */
    var commentNum: Int = 0,
    /**
     * 是否收藏
     */
    var isCollection: Boolean = false,
    /**
     * 是否点赞
     */
    var isThumbsUp: Boolean = false,
    /**
     * h5分享页面地址
     */
    var shareUrl: String = "",
    /**
     * 点赞数
     */
    var thumbsUpNum: Int = 0,
    /**
     * 浏览数
     */
    var viewNum: Int = 0,
    /**
     * 作者信息
     */
    var pushUser: UserEntity? = null,

    ) : Parcelable

@Parcelize
@Serializable
data class VideoArticleBean(
    /**
     * 文章ID
     */
    var articleId: String = "",

    /**
     * 文章简介
     */
    var description: String = "",

    /**
     * 商品数量
     */
    var goodsCount: Int = 0,

    /**
     * spu封面
     */
    var img: String = "",

    /**
     * 标题
     */
    var title: String = ""
) : Parcelable

@Parcelize
@Serializable
data class VideoBaseBean(
    /**
     * 视频首次发布时间
     */
    var firstReleaseTime: String = "",

    /**
     * 视频播放次数
     */
    var playCount: Int = 0,

    /**
     * 视频简介
     */
    var videoDescribe: String = "",

    /**
     * 视频时长
     */
    var videoDuration: Long = 0,

    /**
     * 视频id
     */
    var videoId: String = "",

    /**
     * 视频图片
     */
    var videoImgUrl: String = "",

    /**
     * 视频标题
     */
    var videoTitle: String = "",

    /**
     * 视频播放地址
     */
    var videoUrl: String = "",
    /**
     *收藏时间
     */
    var operationTime: String = "",
    /**
     * 状态 0创作中,1待审核,2审核未通过,3待发布,4已发布,5已下架 6 已删除
     */
    var status: Int = 0,
    /*****************************************非服务器字段******************************************/
    /**
     * 是否推荐数据
     */
    var isRecommend: Boolean = false,

    /**
     * h5分享页面地址
     */
    var shareUrl: String = "",

    ) : Parcelable {
    /**
     * 是否收藏(用于我的收藏界面-做判断)
     */
    var isFavorites: Boolean = true
}

@Parcelize
@Serializable
data class VideoPersonBean(
    /**
     * 关联任务id
     */
    var personageId: String = "",
    /**
     * 简介
     */
    var describe: String = "",

    /**
     * 图片地址
     */
    var personageImgUrl: String = "",

    /**
     * 人物名称
     */
    var personageName: String = "",

    /**
     * 人物类型：1站内作者2嘉宾
     */
    var personageType: String = ""
) : Parcelable