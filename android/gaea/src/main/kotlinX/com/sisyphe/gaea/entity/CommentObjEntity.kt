package com.sisyphe.gaea.entity

import android.os.Parcelable
import com.sisyphe.gaea.entity.read.ArticleShowImgInfo
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 评论主体信息
 */
@Serializable
@Parcelize
data class CommentObjEntity(
    /**
     * 阅历日期
     */
    var calendarDate: Long? = 0,
    /**
     * 封面图（书单使用）
     */
    var articleShowImgDTO: ArticleShowImgInfo? = null,
    /**
     * 主体ID
     */
    var refId: String = "",
    /**
     * 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情7视频卡片8书评书摘15重磅
     */
    var refType: Int? = null,
    /**
     * 分享地址
     */
    var shareUrl: String? = "",
    /**
     * 重磅封面圖
     */
    var resourceUrl: String? = "",
    /**
     * 标题
     */
    var title: String? = "",
    /**
     * 商品图片
     */
    var goodsImg: String? = "",
    /**
     * 商品类型 1图书 3文创
     */
    var spuType: Int = 0,
    /**
     * 如果类型为书评书摘，则取当前字段
     */
    var review: BookExtractCommentEntity? = null,
    /**
     * 评论数
     */
    @Transient
    var commentNum: Int = 0,
    /**
     * 关联类型
     */
    @Transient
    var tag: String? = null,

    /**
     * 表示当前 书评书摘是否可以显示
     */
    var show: Boolean = true,

    /**
     *表示当前书评书摘不能显示的原因
     */
    var errorMessage: String = ""
) : Parcelable