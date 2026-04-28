package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.entity.UserEntity
import kotlinx.serialization.Serializable

/**
 * 书单书摘合集
 */
@Serializable
data class SingleReviewResponse(var data: SingleReview = SingleReview()) : SuperResponse()

@Serializable
data class SingleReview(
    /**
     * 数据
     */
    var data: PageEntity<SingleReviewEntyty> = PageEntity(),
    /**
     * 关联书籍信息 , 仅在pageNum=1时返回
     */
    var reviewGoodsInfo: ReviewGoodsInfo = ReviewGoodsInfo(),
    /**
     *二维码地址
     */
    var pathCode: String = "",

    /**
     *用户信息
     */
    var reviewUser: UserEntity = UserEntity(),

    /**
     *当前页面是否允许分享 true 允许  false 不允许
     */
    var hasPublicData: Boolean = false
)

@Serializable
data class ReviewGoodsInfo(
    /**
     * 商品封面图
     */
    var appImgUrl: String = "",
    /**
     * 前端展示名
     */
    var appShowName: String = "",
    /**
     * 作者信息
     */
    var authorName: String = "",
    /**
     * 出版信息
     */
    var pressName: String = "",
    /**
     * spu编码
     */
    var spuCode: String = "",
    /**
     * spuType
     */
    var spuType: Int = 0
)

@Serializable
data class SingleReviewEntyty(
    /**
     * 书摘id
     */
    var reviewId: String = "",
    /**
     * 书摘
     */
    var reviewTitle: String = "",

    /**
     * 时间
     */
    var time: String = "",

    /**
     * 1-年,2-月日,0-无,可用值:1,2,0
     */
    var timeType: Int = 1,

    /**
     * 用于表明当前这一条数据是否可以分享
     */
    var shareState: Boolean = true
)

