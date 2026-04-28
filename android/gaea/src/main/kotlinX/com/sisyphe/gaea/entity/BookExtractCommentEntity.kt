package com.sisyphe.gaea.entity

import android.os.Parcelable
import com.sisyphe.gaea.pojo.read.entity.VideoBaseBean
import com.sisyphe.gaea.pojo.request.BookCommentAndBookExtractRelatedResponse
import com.sisyphe.gaea.pojo.user.response.UserMedalResponse.UserMedalBean.UserMedalEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 书摘（评）实体
 */
@Serializable
@Parcelize
data class BookExtractCommentEntity(

    /**
     * 0-待审核,1-审核通过,2-审核未通过,3-屏蔽,可用值:0,1,2,3
     */
    var examineState: Int = 0,
    /**
     * 书摘信息，资源为书摘时有值
     */
    var reviewAbstract: ExtractCommentEntity? = null,
    /**
     * 书单
     */
    var readBookInfo: DynamicBookListEntity? = null,
    /**
     * 阅读动态
     */
    var readTrendsInfo: DynamicReadEntity? = null,
    /**
     * 书评信息，资源为书评时有值
     */
    var reviewComment: ExtractCommentEntity? = null,
    /**
     * 视频信息，资源为视频时有值
     */
    var reviewVideo: VideoBaseBean? = null,
    /**
     * 书评书摘扩展信息
     */
    var reviewToolDTO: ToolInfoEntity? = null,
    /**
     * 0-全部,1-书评,2-书摘,3-视频,4-书单,5-阅读动态,可用值:1,2,3,4,5
     */
    var reviewType: Int = 0,
    /**
     * 用户信息
     */
    var reviewUser: UserEntity? = null,
    /**
     * 需要展示的勋章信息，如果为null ，则不需要展示
     */
    var userBadge: UserMedalEntity? = null,

    /**
     * 用户触发长按删除标记位
     */
    var userDelete: Boolean = false,

    /**
     * 相关推荐
     */
    var bookCommentAndBookExtractRelatedResponse: BookCommentAndBookExtractRelatedResponse.DataEntity? = null,

    /**
     * 是否置顶（1：置顶 不传或者0为不置顶）
     */
    var top: Int = 0,

    /**
     * 是否加精（1：加精 不传或者0为不加精）
     */
    var adds: Int = 0,

) : Parcelable {

    /**
     * 书评、书摘信息
     */
    @Serializable
    @Parcelize
    data class ExtractCommentEntity(
        /**
         * 分享地址
         */
        var codePath: String = "",
        /**
         * 发布时间
         */
        var createTime: Long = 0,
        /**
         * ip地址
         */
        var ipAddress: String = "",
        /**
         * ip对应城市
         */
        var ipRegion: String = "",
        /**
         * 页码
         */
        var pageNum: String = "",
        /**
         * 随记/内容
         */
        var reviewContext: String = "",
        /**
         * 书摘id/书评id
         */
        var reviewId: String = "",
        /**
         * 书摘
         */
        var reviewTitle: String = "",
        /**
         * 书封颜色 可用值:red,blue,yellow,purple,green,default
         */
        var picColour: String = "",
        /**
         * 关联书籍信息
         */
        var reviewGoodsInfo: GoodsEntity? = null,
    ) : Parcelable

    /**
     * 书评书摘扩展信息
     */
    @Serializable
    @Parcelize
    data class ToolInfoEntity(

        /**
         * 收藏数量
         */
        var collectCount: Int = 0,
        /**
         * 当前用户是否收藏
         */
        var collectSelf: Boolean = false,
        /**
         * 评论总数
         */
        var commentCount: Int = 0,
        /**
         * 点赞数量
         */
        var thumbsCount: Int = 0,
        /**
         * 当前用户是否点赞
         */
        var thumbsSelf: Boolean = false,
        /**
         * 收藏时间
         */
        var collectTime: String = "",
        /**
         * 点赞时间
         */
        var thumbsTime: String = "",
    ) : Parcelable

    /**
     * 阅读瞬间信息
     */
    @Serializable
    @Parcelize
    data class DynamicReadEntity(

        /**
         * id
         */
        var reviewId: String = "",

        /**
         * 活动标题
         */
        var activityTitle: String = "",
        /**
         * 书籍信息
         */
        var goodsInfo: GoodsEntity? = null,
        /**
         * ip城市
         */
        var ipRegion: String = "",
        /**
         * 发布时间
         */
        var createTime: Long = 0,
        /**
         * 照片
         */
        var trendsImage: String = "",
        /**
         * 阅读瞬间
         */
        var remarks: String = "",
        /**
         * 位置
         */
        var seat: String = "",

        /**
         * 分享地址
         */
        var shareUrl: String = "",
    ) : Parcelable

    /**
     * 动态书单信息
     */
    @Serializable
    @Parcelize
    data class DynamicBookListEntity(

        /**
         * id
         */
        var reviewId: String = "",

        /**
         * 活动标题
         */
        var activityTitle: String = "",
        /**
         * 书单封面
         */
        var bookListImage: String = "",
        /**
         * 书籍信息
         */
        var goodsInfos: MutableList<GoodsEntity>? = null,
        /**
         * ip城市
         */
        var ipRegion: String = "",
        /**
         * 发布时间
         */
        var createTime: Long = 0,
        /**
         * 推荐语
         */
        var remarks: String = "",

        /**
         * 分享地址
         */
        var shareUrl: String = "",
    ) : Parcelable

    fun getId(): String? {
        return when (reviewType) {
            1 -> {
                reviewComment?.reviewId
            }

            2 -> {
                reviewAbstract?.reviewId
            }

            3 -> {
                reviewVideo?.videoId
            }

            4 -> {
                readBookInfo?.reviewId
            }

            5 -> {
                readTrendsInfo?.reviewId
            }

            else -> {
                reviewAbstract?.reviewId ?: reviewComment?.reviewId ?: reviewVideo?.videoId ?: readBookInfo?.reviewId ?: readTrendsInfo?.reviewId
            }
        }
    }

    /**
     * 获取分类汉字
     */
    fun getReviewTypeStr(): String {
        return when (reviewType) {
            1 -> "书评"
            2 -> "书摘"
            3 -> "视频"
            4 -> "阅读动态"
            5 -> "阅读瞬间"
            else -> "动态"
        }
    }

    /**
     * 获取评论主题的分类reftype
     */
    fun getCommentObjectRefType(): Int? {
        return when (reviewType) {
            1 -> 8
            2 -> 9
            3 -> 7
            4 -> 10
            5 -> 11
            else -> null
        }
    }

}