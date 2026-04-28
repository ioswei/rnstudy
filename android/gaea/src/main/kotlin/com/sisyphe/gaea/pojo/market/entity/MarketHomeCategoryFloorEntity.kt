package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * 商城首页金刚区实体
 */
@Serializable
@Parcelize
data class MarketHomeCategoryFloorEntity(
    /**
     * 楼层广告-只有样式才有
     */
    var categoryFloorAdvertList: MutableList<FloorAdvert> = mutableListOf(),
    /**
     * 楼层样式配置
     */
    var categoryFloorStyleConfig: FloorStyle? = null,
    /**
     * id
     */
    val id: String = "",
    /**
     * 楼层类型：STYLE_ONE,样式一;STYLE_TWO,样式二;STYLE_THREE,样式三;STYLE_FOUR,样式四;ADVERT,楼层广告,可用值:STYLE_ONE,ADVERT,STYLE_TWO,STYLE_THREE,STYLE_FOUR
     */
    val type: String = "",
    /*******************************************非服务器字段：isSelect*******************************************/
    /**
     * 是否选中，非服务器字段
     */
    var isSelect: Boolean = false,
    /**
     * 是否本地覆盖
     */
    @Transient
    var isLocalCover: Boolean = false,
    /**
     * 是否显示畅销
     */
    @Transient
    var isShowSelling: Boolean = false,
    /**
     * 是否显示新书
     */
    @Transient
    var isShowNewBook: Boolean = false,
    /**
     * 是否显示优惠
     */
    @Transient
    var isShowPreferential: Boolean = false,
    /**
     * 选中的筛选条件
     */
    @Transient
    var selectFilter: FilterType = FilterType.ALL,
    /**
     * 页码
     */
    @Transient
    var pageIndex: Int = 1,
    /**
     * 页码
     */
    @Transient
    var pageSize: Int = 10,
    /**
     * 是否还有下一页
     */
    @Transient
    var hasNextPage: Boolean = true,
) : Parcelable


/**
 * 广告
 */
@Serializable
@Parcelize
data class FloorAdvert(
    /**
     *内容广告图
     */
    var contentAdvertImg: String = "",
    /**
     * 跳转枚举字符（对应少儿馆业务：内容形式）,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_ACTIVITY_LIST_PAGE,APP_NEW_USER_ZONE
     */
    val linkType: String = "",
    /**
     *跳转页面名称
     */
    val skipName: String = "",
    /**
     * 跳转页面值（跳转值）
     */
    val skipValue: String = "",
    /**
     * 跳转子类型（1：文创，3：商品）
     */
    val subSkipType: Int = 0,
    /**
     * 跳转值子参数 如主题标签页的分类编码
     */
    val subSkipValue: String = "",
) : Parcelable


/**
 * 广告
 */
@Serializable
@Parcelize
data class FloorBanner(
    /**
     * 跳转枚举字符（对应少儿馆业务：内容形式）,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_ACTIVITY_LIST_PAGE,APP_NEW_USER_ZONE
     */
    val linkType: String = "",
    /**
     *跳转页面名称
     */
    val skipName: String = "",
    /**
     * 跳转页面值（跳转值）
     */
    val skipValue: String = "",
    /**
     * 跳转子类型（1：文创，3：商品）
     */
    val subSkipType: Int = 0,
    /**
     * 跳转值子参数 如主题标签页的分类编码
     */
    val subSkipValue: String = "",
    /**
     * Banner图
     */
    val bannerImg: String = "",
) : Parcelable


/**
 * 楼层样式配置
 */
@Serializable
@Parcelize
data class FloorStyle(
    /**
     *楼层背景样式,可用值:BG_IMG,CUSTOM_COLOR
     */
    var bgStyle: String = "",
    /**
     *楼层背景样式色值
     */
    val bgStyleColor: String = "#00FFFFFF",
    /**
     * 	楼层背景图
     */
    val bgStyleImg: String = "",
    /**
     * 	楼层标题
     */
    val name: String = "",
    /**
     * 	楼层副标题
     */
    val subName: String = "",
    /**
     * 楼层边距 0 无边距 1 上边距 2 下边距 3 上+下边距,可用值:NO_PADDING,PADDING_TOP,PADDING_BOTTOM,PADDING_TOP_BOTTOM
     */
    val padding: String = "",
    /**
     * 价格字体颜色
     */
    val priceColor: String = "",
    /**
     * 分类描述字体颜色
     */
    val categoryDescColor: String = "#046626",
    /**
     * 标题字体颜色
     */
    val titleColor: String = "",
    /**
     * 楼层内容-只有样式时才有
     */
    val categoryFloorContentList: MutableList<FloorStyleContent> = mutableListOf(),
    /**
     * banner1
     */
    val banner1: FloorBanner? = null,
    /**
     * banner2
     */
    val banner2: FloorBanner? = null,
) : Parcelable


/**
 * 楼层内容
 */
@Serializable
@Parcelize
data class FloorStyleContent(
    /**
     *内容广告
     */
    var contentAdvert: FloorStyleContentAdvert? = null,
    /**
     *内容分类
     */
    var contentCategory: FloorStyleContentCategory? = null,
    /**
     *内容类型：CATEGORY_TYPE，分类；ADVERT_TYPE，广告,可用值:CATEGORY_TYPE,ADVERT_TYPE
     */
    var type: String = "",
) : Parcelable

/**
 * 内容广告
 */
@Serializable
@Parcelize
data class FloorStyleContentAdvert(
    /**
     * 广告图标题
     */
    val title: String = "",
    /**
     *广告图标题颜色
     */
    var color: String = "",
    /**
     *跳转枚举字符,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_ACTIVITY_LIST_PAGE,APP_NEW_USER_ZONE
     */
    val linkType: String = "",
    /**
     * 跳转页面名称
     */
    val skipName: String = "",
    /**
     * 跳转页面值（跳转值）
     */
    val skipValue: String = "",
    /**
     * 跳转子类型（1：文创，3：商品）
     */
    val subSkipType: Int = 0,
    /**
     * 跳转值子参数 如主题标签页的分类编码
     */
    val subSkipValue: String = "",
    /**
     * 广告图片
     */
    val advertImg: String = "",
) : Parcelable


/**
 * 内容分类
 */
@Serializable
@Parcelize
data class FloorStyleContentCategory(
    /**
     * 分类标题
     */
    val title: String = "",
    /**
     *分类标题颜色
     */
    var color: String = "#046626",
    /**
     * 分类描述
     */
    val description: String = "",
    /**
     *内容分类Id
     */
    val contentCategoryId: String = "",
    /**
     * 商品信息
     */
    val productInfoList: MutableList<FloorProductInfo> = mutableListOf(),
    /**
     * 分类描述字体颜色
     */
    @Transient
    var categoryDescColor: String = "#046626",
    /**
     * 广告信息
     */
    @Transient
    var floorStyleContentAdvert: FloorStyleContentAdvert? = null,
    /**
     * 标签
     */
    @Transient
    var tag: String? = null,
    /**
     * 是否是样式二的筛选分类
     */
    @Transient
    var isFilter: Boolean = false,
) : Parcelable


@Serializable
@Parcelize
data class FloorProductInfo(
    /**
     *标题
     */
    var title: String = "",
    /**
     *封面图
     */
    var appImgUrl: String = "",
    /**
     *营销标签
     */
    var marketingTag: String = "",
    /**
     *商品定价
     */
    var price: Double = 0.00,
    /**
     *spu编码
     */
    var spuCode: String = "",
    /**
     *商品名称
     */
    var spuName: String = "",
    /**
     *商品主题标签
     */
    var spuSubjectTag: FloorProductTag? = null,
    /**
     * 价格字体颜色
     */
    @Transient
    var priceColor: String = "",
) : Parcelable

@Serializable
@Parcelize
data class FloorProductTag(
    /**
     *是否有独家渠道标签
     */
    var hasExclusiveChannel: Boolean = false,
    /**
     *是否有独家文创标签
     */
    var hasExclusiveCultural: Boolean = false,
    /**
     *是否有新品标签
     */
    var hasNew: Boolean = false,
    /**
     *是否有人气标签
     */
    var hasPopularity: Boolean = false,
    /**
     *是否有西西弗出品标签
     */
    var hasSisypheMade: Boolean = false,
) : Parcelable

/**
 * 筛选
 */
enum class FilterType {
    /**
     * 全部
     */
    ALL,

    /**
     * 畅销
     */
    SELLING,

    /**
     * 新书
     */
    NEW_BOOK,

    /**
     *
     */
    PREFERENTIAL,
}