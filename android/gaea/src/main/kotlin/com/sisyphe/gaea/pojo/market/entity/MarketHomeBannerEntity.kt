package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商城首页Banner焦点图实体
 */
@Serializable
@Parcelize
data class MarketHomeBannerEntity(
    /**
     * 背景颜色图片
     */
    val colorImg: String = "#00000000",
    /**
     * 兼容焦点图
     */
    val compatibleFocusImg: String = "",
    /**
     * 焦点图
     */
    val focusImg: String = "",
    /**
     *焦点图Id
     */
    var id: String = "",
    /**
     *跳转枚举（新,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_ACTIVITY_LIST_PAGE,APP_NEW_USER_ZONE
     */
    val linkType: String = "",
    /**
     * 跳转页面名称
     */
    val skipName: String = "",
    /**
     * 跳转类型:
     * 1应用内商品详情
     * 2应用内书单详情
     * 3应用内商品组
     * 4应用内分类
     * 5外部链接
     * 6角落好书
     * 7精品畅销
     * 8主题标签页
     * 9作者页
     * 10通用营销工具
     */
    val skipType: Int = 0,
    /**
     * 跳转值:
     * skip_type=5时,为url，其他为id
     */
    val skipValue: String = "",
    /**
     *跳转子类型（如类型1 是文创，还是商品）
     */
    var subSkipType: String = "",
    /**
     *跳转值子参数 如主题标签页的分类编码
     */
    var subSkipValue: String = "",
    /**
     * 副标题
     */
    val subtitle: String = "",
    /**
     * 标题
     */
    val title: String = "",
    /**
     * 顶部文字图标样式：0黑色，1白色
     */
    val topWordIconStyle: Int = 0,
    /**
     * 类型:
     * 0展台式
     * 1通屏式
     */
    val type: Int = -1,
) : Parcelable
