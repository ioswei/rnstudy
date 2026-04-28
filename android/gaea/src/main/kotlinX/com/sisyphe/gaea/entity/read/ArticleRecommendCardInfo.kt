package com.sisyphe.gaea.entity.read

import android.os.Parcelable
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.read.response.PresaleRecommendResponse
import com.sisyphe.gaea.pojo.response.BannerResponseX
import com.sisyphe.gaea.pojo.response.CalenderConfigResponseX
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 文章-首页卡片
 */
@Serializable
@Parcelize
data class ArticleRecommendCardInfo(
    /**
     *文化活动的视频地址
     */
    var activityVideoUrl: String? = "",
    /**
     *是书单的时候，显示封面展示样式,可用值:DETAIL(大图),HOME(多图)
     */
    var showImgTypeEnumV2: String? = "",
    /**
     *文章ID
     */
    var articleId: String = "",
    /**
     * 商品数量
     */
    var goodsCount: Int? = 0,
    /**
     * 分隔文案 为空则不分隔
     */
    var separateText: String = "",
    /**
     * 展示标签,分类之间,分隔
     */
    var showCategoryId: String? = "",
    /**
     * 展示标签,分类之间,分隔
     */
    var showCategoryPath: String? = "",

    /**
     * 展示标签,分类之间,分隔
     */
    var showCategoryName: String? = "",
    /**
     *推荐显示日期
     */
    var showDate: String? = "",
    /**
     *状态 0创作中,1待审核,2审核未通过,3待发布,4已发布,5已删除
     */
    var status: Int? = 0,
    /**
     * 文章类型 book书单 column专栏 blockbuster重磅 rank榜单 topic话题 activity活动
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
     *收藏数
     */
    var collectionNum: Int = 0,
    /**
     *标题
     */
    var title: String? = "",
    /**
     *描述(视频和活动)
     */
    var phraseTag: String = "",
    /**
     * 文章简介
     */
    var description: String? = "",
    /**
     * 后端返回与前端自赋值类型: 0分割线 1文章 2自定义
     */
    var type: Int = -1,
    /**
     * 文章商品信息
     */
    var goodsDTOS: MutableList<ArticleProductInfo>? = null,
    /**
     *展示图片
     */
    var showImgDTO: ArticleShowImgInfo? = null,

    /**
     * Banner数据
     */
    var bannerData: MutableList<BannerResponseX.DataBean>? = null,

    /**
     * 精选好物
     */
    var goodsData: MutableList<BannerResponseX.DataBean>? = null,

    /**
     * 逛店
     */
    var nearMirrorInfo: StoreInfoEntity? = null,

    /**
     * 每日阅历书摘
     */
    var calendarBooks: CalenderConfigResponseX? = null,

    /**
     * 预售活动列表
     */
    var presaleInfoList: MutableList<PresaleRecommendResponse.DataBean>? = null,

    /**
     * 精选书单列表
     */
    var articleList: MutableList<ArticleRecommendCardInfo>? = null,

    /**
     * 月度榜单
     */
    var monthList: MutableList<ArticleRecommendCardInfo>? = null,

    /**
     * 书单分类
     */
    var articleCategoryInfo: ArticleBooksCategoryInfo? = null,

    /**
     * 书单分类列表
     */
    var articleCategoryInfoList: MutableList<ArticleBooksCategoryInfo>? = null,

    /**
     * 专栏分类列表
     */
    var columnCategoryInfoList: MutableList<ArticleColumnCategoryInfo>? = null,

    /**
     * 榜单、话题顶部描述信息
     */
    var topExplainInfo: MutableMap<String, String>? = null,

    var isHeader: Boolean = false,
    var isThumbsUp: Boolean? = false,

    ) : Parcelable