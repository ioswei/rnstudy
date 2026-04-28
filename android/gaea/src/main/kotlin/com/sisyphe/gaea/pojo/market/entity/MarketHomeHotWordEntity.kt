package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商城首页大家都在看（搜索热词）实体
 */
@Serializable
@Parcelize
data class MarketHomeHotWordEntity(
    /**
     * 热搜词列表
     */
    var hotSearchWordsList: MutableList<HotWord> = mutableListOf(),
    /**
     * 热词分类名称
     */
    val hotSearchWordsCategoryName: String = "",
) : Parcelable


@Serializable
@Parcelize
data class HotWord(
    /**
     *是否飘红
     */
    var hasRed: Boolean = false,
    /**
     * 热搜词名称
     */
    val hotSearchWordsName: String = "",
    /**
     *跳转类型,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_ACTIVITY_LIST_PAGE,APP_NEW_USER_ZONE
     */
    val linkType: String = "",
    /**
     * 	跳转名称
     */
    val skipName: String = "",
    /**
     * 跳转值
     */
    val skipValue: String = "",
    /**
     * 二级跳转类型
     */
    val subSkipType: String = "",
    /**
     * 二级跳转值
     */
    val subSkipValue: String = "",
) : Parcelable