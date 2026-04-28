package com.sisyphe.share.bean

import android.graphics.Bitmap
import android.os.Parcelable
import android.text.SpannedString
import com.sisyphe.framework.MedalTypeEnum
import com.sisyphe.framework.StoreTypeEnum
import com.sisyphe.gaea.entity.CommentObjEntity
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.entity.UserIdentityInfoEntity
import com.sisyphe.gaea.pojo.response.BookDetailBrandResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 分享内容对象
 * @param stype:分享来源类型
 * @param dtype:分享目的地类型
 * @param qrUrl:qr链接
 * @param linkUrl:分享链接
 */
data class ShareObject(
    val stype: ShareEnum.SourceType? = null,
    val qrUrl: String? = null,
    val linkUrl: String? = null,
    val normalObject: NormalObject? = null,
    val calendarObject: CalendarObject? = null,
    val marketingObject: MarketingObject? = null,
    val commentObject: CommentObject? = null,
    val userObject: UserObject? = null,
    val linkObject: LinkObject? = null,
    val personalLetterObject: PersonalLetterObject? = null,
    val cultureDetailObject: CultureDetailObject? = null,
    val bookDigestObject: BookDigestObject? = null,
    val singleCommentObject: SingleCommentObject? = null,
    val goodsInfoSize: Int = 0,
    val noBottom: Boolean = false
) {
    /**
     * 默认分享数据
     * @param title:分享标题
     * @param desc:分享描述
     * @param bitmaps:分享图片（常规直接分享的图片数据，比如阅历）
     * @param imageUrls:书封图片（用于多图片处理，比如书单多商品）
     * @param coverUrl:封面
     * @param authorPress:作者出版社
     * @param posterType: 海报类型
     * @param mirrorType 店铺类型
     */
    data class NormalObject(
        val title: String? = null,
        val desc: String? = null,
        val coverUrl: String? = null,
        val bitmaps: MutableList<Bitmap>? = null,
        val imageUrls: MutableList<String?>? = null,
        val authorPress: String? = null,
        val posterType: ShareEnum.PosterType? = null,
        var mirrorType: StoreTypeEnum.SourceType = StoreTypeEnum.SourceType.Green,
        val authorSpan: SpannedString? = null,
        val shareText: String = "",
        /**
         * 主图
         */
        val majorImageUrl: String = "",

        /**
         * 实物勋章列表
         */
        val materialMedalList: List<MedalEntity> = arrayListOf(),

        /**
         * 当前实物勋章
         */
        val currentMedalEntity: MedalEntity? = null,

        /**
         * 勋章类型
         */
        val medalType: MedalTypeEnum.SourceType = MedalTypeEnum.SourceType.OTHER,

        ) {

        @Serializable
        data class MedalEntity(
            /**
             * 徽章名称
             */
            var medalName: String = "",
            /**
             * 徽章图片地址
             */
            var medalUrl: String = "",
        )
    }

    /**
     * 2022版阅历分享(方便测试已做2021的兼容)
     * @param
     * festival: 普通节日
     * holidayName: 节日名称
     * year 年
     * month 月份
     * week 星期
     * lunar 农历
     * historyToday 历史上的今天
     * day 具体日期
     * problemToday 每日一问
     * productCoverUrl 书封
     * productName 书名
     * productDesc 描述
     * productPublish 出版社
     * productAuthorName 作者
     * qrUrl 二维码地址
     */
    data class CalendarObject(
        val festival: String? = null,
        val holidayName: String? = null,
        val year: String? = null,
        val month: String? = null,
        val week: String? = null,
        val lunar: String? = null,
        val historyToday: String? = null,
        val day: String? = null,
        val problemToday: String? = null,
        val productCoverUrl: String? = null,
        val productName: String? = null,
        val productDesc: String? = null,
        val productPublish: String? = null,
        val productAuthorName: String? = null,
        val posterType: ShareEnum.PosterType? = null,
        val shareUrl: String? = null,
        val url: String? = null
    )

    /**
     * 营销活动分享数据
     * @param title:分享标题
     * @param subTitle:副标题
     * @param coverUrl:封面
     * @param time:活动时间
     * @param address: 活动地址
     * @param posterType: 海报类型
     * @param shareUrl: 分享链接
     */
    data class MarketingObject(
        val title: String? = null,
        val subTitle: String? = null,
        val coverUrl: String? = null,
        val time: String? = null,
        val address: String? = null,
        val posterType: ShareEnum.PosterType? = null,
        val shareUrl: String? = null
    )

    /**
     * 分享链接数据
     * @param wechatTitle:分享好友标题
     * @param momentsTitle:分享朋友圈标题
     * @param weiboTitle:分享微博标题
     * @param desc:分享描述
     * @param linkUrl:分享链接
     * @param coverUrl:封面Url
     * @param coverBt:封面
     * @param chatCoverUrl:聊天界面封面Url
     * @param chatCoverBt:聊天界面封面
     */
    data class LinkObject(
        val wechatTitle: String? = null,
        val momentsTitle: String? = null,
        val weiboTitle: String? = null,
        val desc: String? = null,
        val linkUrl: String? = null,
        val coverUrl: String? = null,
        val coverBt: Bitmap? = null,
        val chatCoverUrl: String? = null,
        val chatCoverBt: Bitmap? = null,
    )

    /**
     * 评论分享数据
     * @param commentedObject 被评论者数据
     * @param commentorObject 评论者数据
     */
    data class CommentObject(
        val commentedObject: CommentedObject? = null,
        val commentorObject: CommentorObject? = null
    ) {
        /**
         * 被评论(评论主题)
         * @param id ID
         * @param type 类型
         * @param content 内容
         * @param coverUrl 封面
         * @param time 时间（日历）
         * @param totalCount 评论总条数
         */
        data class CommentedObject(
            val time: Long? = 0,
            val type: Int? = 0,
            val content: String? = null,
            val coverUrl: String? = null,
            val id: String? = null,
            val totalCount: Int? = 0,
            val tag: String? = null,
        )

        /**
         * 评论者
         * @param id 评论Id
         * @param avatarUrl 评论人头像
         * @param userName 评论人姓名
         * @param gender 评论人性别
         * @param content 评论内容
         * @param status 评论人状态
         * @param isAttestation 是否是认证账号
         */
        data class CommentorObject(
            val id: String? = null,
            val avatarUrl: String? = null,
            val gender: String? = null,
            val userName: String? = null,
            val content: String? = null,
            val userCode: String? = null,
            val status: String? = "NORMAL",
            val isAttestation: Boolean? = false,
            val ipAddress: String? = null,
            var userIdentityInfoResponses: MutableList<UserIdentityInfoEntity>? = null,
        )
    }


    /**
     * 个人信息
     * @param avatarUrl 头像
     * @param userName 姓名
     * @param gender 性别
     * @param desc 个人简介
     * @param status 状态
     */
    data class UserObject(
        val userName: String? = null,
        val avatarUrl: String? = null,
        val gender: String? = null,
        val desc: String? = null,
        val status: String? = null,
        val userIdentityInfoResponses: MutableList<UserIdentityInfoEntity>? = null
    )

    /**
     * 商品信息
     * @param spuCode  商品编码
     * @param spuType 商品类型
     * @param coverImageUrl 封面图片
     * @param title 商品名称
     * @param desc 商品描述描述
     * @param price 价格
     */
    @Serializable
    @Parcelize
    data class GoodObject(
        val spuCode: String? = null,
        val spuType: Int = 1,
        val coverImageUrl: String? = null,
        val title: String = "",
        val desc: String = "",
        val price: String = "",
        val author: String = "",
        val publish: String = "",
    ) : Parcelable

    /**
     * 个人信息
     * @param articleId 文章id
     * @param coverImageUrl 封面图片
     * @param title 标题
     * @param desc 描述
     */
    @Serializable
    @Parcelize
    class ArticleObject(
        val articleId: String? = null,
        val coverImageUrl: String? = null,
        val title: String? = null,
        val desc: String? = null
    ) : Parcelable

    /**
     * 私信分享 视频
     * @param videoId 视频id
     * @param coverImageUrl 封面图片
     * @param title 标题
     * @param desc 描述
     */
    @Serializable
    @Parcelize
    class VideoObject(
        val videoId: String? = null,
        val coverImageUrl: String? = null,
        val title: String? = null,
        val desc: String? = null,
        val duration: String? = null
    ) : Parcelable

    /**
     * 私信分享 营销工具
     * @param coverImageUrl 封面图片
     * @param title 标题
     * @param desc 描述
     */
    @Serializable
    @Parcelize
    class MarketingToolObject(
        val coverImageUrl: String? = null,
        val coverSquareImageUrl: String? = null,
        val title: String? = null,
        val desc: String? = null,
        val shareUrl: String? = null,
        val h5Type: Int = 1,
    ) : Parcelable

    /**
     * 分享私信到某用户的用户数据
     */
    @Serializable
    @Parcelize
    class ToUserObject(
        val name: String? = null,
        val avatarUrl: String? = null,
        val userCode: String? = null,
        val brief: String? = null,
        val gender: String? = null
    ) : Parcelable

    /**
     * 分享私信 店铺信息
     */
    @Serializable
    @Parcelize
    class MirrorObject(
        var stationType: StoreInfoEntity.StationType = StoreInfoEntity.StationType.GREEN,
        var stationCode: String = "",
        var questionCode: String = "",
        var showName: String = "",
        var mirrorType: String = MirrorType.NormalMirror.type,
    ) : Parcelable

    open class MirrorType(val type: String) {
        object NormalMirror : MirrorType("DEFAULT")
        object SuperMirror : MirrorType("WINWILL")
        object TravelMirror : MirrorType("TRAVEL")
    }

    /**
     * 分享海报
     */
    @Serializable
    @Parcelize
    class BillObject(var posterUrl: String? = null, var width: Double = 0.0, var height: Double = 0.0) : Parcelable

    /**
     * 广场分享对象（榜单、话题）
     * @param type 1 榜单列表（废弃）； 2 话题列表（废弃）； 3 月度榜单
     */
    @Serializable
    @Parcelize
    data class SpecialObject(
        var title: String = "",
        var description: String = "",
        var type: Int = SpecialType.Default.type,
        var activityId: String = "",
        var coverImageUrl: String? = "",
        var chatCoverImageUrl: String? = "",
    ) : Parcelable

    /**
     * 榜单详情
     */
    @Serializable
    @Parcelize
    data class BrandDetailObject(
        var title: String = "",
        var description: String = "",
        var code: String = "",
        var childCode: String = "",
        var rankType: BookDetailBrandResponse.BookDetailBrandEntity.RankType = BookDetailBrandResponse.BookDetailBrandEntity.RankType.YEAR,
    ) : Parcelable

    @Serializable
    @Parcelize
    class ChildrenReadingPlanDetailObject(
        var title: String = "",
        var description: String = "",
        val coverImageUrl: String = "",
        val readingPlanCode: String = "",
        val babyCode: String = ""
    ) : Parcelable

    /**
     * 分享私信 作者信息
     */
    @Serializable
    @Parcelize
    data class AuthorObject(
        val authorCode: String = "",
        val authorName: String = "",
        val authorBrief: String = "",
        val avatarUrl: String? = ""
    ) : Parcelable

    @Serializable
    @Parcelize
    data class CultureDetailObject(
        /**
         * 0 文化活动详情； 1 文化活动场次
         */
        val type: Int = 0,
        val activityId: String? = "",
        val title: String? = "",
        val description: String? = "",
        val avatarUrl: String? = "",
    ) : Parcelable

    /**
     * 城市文化活动列表
     */
    @Serializable
    @Parcelize
    data class CityCultureListObject(
        val cityName: String? = "",
        val title: String = "",
        val description: String = "",
    ) : Parcelable

    /**
     * 新品（书）速递
     */
    @Serializable
    @Parcelize
    data class NewBookObject(
        val title: String = "",
        val desc: String = "",
    ) : Parcelable

    /**
     * 书摘合集、书摘、书评(用途：私信分享、海报分享)
     * @param title 标题（书摘标题），为你推荐《书名》的书摘
     * @param desc 描述（书摘副标题），点击查看全部书摘
     * @param coverImageUrl 书籍封面图
     */
    @Serializable
    @Parcelize
    class BookDigestObject(
        /************************************************公共部分*************************************************/

        val isShowBook: Boolean? = null,
        /**
         * 标题（书摘标题），为你推荐《书名》的书摘
         */
        val title: String? = null,
        /**
         * 描述（书摘副标题），点击查看全部书摘
         */
        val desc: String? = null,
        /**
         * 书籍封面图
         */
        val coverImageUrl: String? = null,
        /**
         * 用户头像
         */
        val avatarUrl: String? = null,
        /**
         * 用户名
         */
        val userName: String? = null,
        /**
         * 分享时间
         */
        val shareTime: String? = null,
        /**
         * 商品名称
         */
        val spuName: String? = null,
        /**
         * 作者名称
         */
        val authorName: String? = null,
        /**
         * 出版社名称
         */
        val pressName: String? = null,
        /**
         * spuCode、书摘ID、书评ID
         */
        val codeId: String? = null,
        /**
         * 二维码链接
         */
        val qrUrl: String? = null,
        /************************************************书摘*************************************************/
        /**
         * 书摘内容
         */
        var digestContent: String? = null,
        /**
         * 书摘来源
         */
        var digestSource: String? = null,
        /**
         * 书摘随记
         */
        var digestNote: String? = null,
        /************************************************书摘合集*************************************************/
        /**
         * 书摘合集
         */
        val digestList: MutableList<String>? = null,
        /**
         * 用户id
         */
        val userCode: String? = null,
        /************************************************书评*************************************************/
        /**
         * 书评标题
         */
        var commentTitle: String? = null,
        /**
         * 书评内容
         */
        var commentContent: String? = null
    ) : Parcelable

    /**
     * 书评和书摘单条评论(只分享海报，无私信分享)
     */
    @Serializable
    @Parcelize
    class SingleCommentObject(
        /**
         * 用户头像
         */
        val avatarUrl: String? = null,
        /**
         * 用户名
         */
        val userName: String? = null,
        // 书摘、书评单条评论分享数据
        /**
         * 书评内容
         */
        var commentContent: String? = null,
        /**
         * 二维码链接
         */
        val qrUrl: String? = null,
        /**
         * 评论主体信息
         */
        var commentObj: CommentObjEntity? = null
    ) : Parcelable


    @Serializable
    enum class SpecialType(val type: Int) {
        Default(0),

        /**
         * 商城榜单
         */
        MarketBrandList(3),

        /**
         * 文化活动榜单
         */
        CityCultureList(4),

        /**
         * 积分抽奖
         */
        IntegralLuckyDraw(5),

        /**
         * 少儿馆榜单
         */
        ChildrenHallBrandList(7),

        /**
         * 独家定制
         */
        ExclusiveCustomization(8),

        /**
         * 少儿馆阅读计划
         */
        ChildrenReadingPlan(9)
    }

    /**
     * 私信分享
     * @param artwork 海报
     * @param toUserObject 分享到某用户的用户数据
     * @param toUserObject 个人主页用户（被分享用户）数据
     * @param specialObject 广场分享（榜单、话题）
     * @param authorObject 分享私信 作者信息
     * @param cultureDetailObject 分享私信 文化活动
     * @param cityCultureListObject 城市文化活动列表
     * @param videoObject 视频详情分享
     * @param marketingToolObject 营销工具分享
     * @param bookDigestObject 书摘合集/书摘/书评分享
     */
    @Parcelize
    class PersonalLetterObject(
        val type: MessageType = MessageType.Default,
        val toUserObject: ToUserObject = ToUserObject(),
        val goodObject: GoodObject = GoodObject(),
        val articleObject: ArticleObject = ArticleObject(),
        val mirrorObject: MirrorObject = MirrorObject(),
        val billObject: BillObject = BillObject(),
        val artwork: String? = null,
        val width: Double = 0.0,
        val height: Double = 0.0,
        val specialObject: SpecialObject = SpecialObject(),
        val authorObject: AuthorObject = AuthorObject(),
        val cultureDetailObject: CultureDetailObject = CultureDetailObject(),
        val cityCultureListObject: CityCultureListObject = CityCultureListObject(),
        val videoObject: VideoObject = VideoObject(),
        val marketingToolObject: MarketingToolObject = MarketingToolObject(),
        //1.9.0需求
        val bookDigestObject: BookDigestObject = BookDigestObject(),
        //1.10.0需求
        val newBookObject: NewBookObject = NewBookObject(),
        val childrenReadingPlanDetailObject: ChildrenReadingPlanDetailObject = ChildrenReadingPlanDetailObject(),
        val brandDetailObject: BrandDetailObject = BrandDetailObject()
    ) : Parcelable

    enum class MessageType(val type: Int) {
        Default(0),
        Follow(1),
        Article(2),
        Product(3),
        PersonalInfo(4),
        NormalMirror(5),
        Post(6),
        SpecialGuard(7),
        Author(8),
        Culture(9),
        CityCultureList(10),
        Video(11),
        MarketingTool(12),

        //1.9.0需求
        BookDigestList(13),
        BookDigest(14),
        BookComment(15),

        //1.10.0需求
        NewBook(16),

        /**
         * 阅读计划详情
         */
        ChildrenReadingPlanDetail(17),
        BrandDetail(18),

        /**
         * 文创榜单
         */
        BrandCultural(19),

    }

}