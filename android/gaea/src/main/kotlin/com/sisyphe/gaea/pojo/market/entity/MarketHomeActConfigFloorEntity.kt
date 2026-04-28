package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商城首页-营销活动实体
 */
@Serializable
@Parcelize
data class MarketHomeActConfigFloorEntity(
    /**
     * 楼层广告-只有样式才有
     */
    var styleList: MutableList<ActConfigContent> = mutableListOf(),
    /**
     * 模板一样式配置扩展信息
     */
    val templateOneStyleExt: ActConfigExt? = null,
    /**
     * 楼层模板(1,2,3)
     */
    val floorTemplate: Int = 0,
    /**
     * 楼层样式(1,2,3)，可选样式
     */
    var floorStyle: Int = 0,
) : Parcelable


/**
 * 模板一样式配置扩展信息
 */
@Serializable
@Parcelize
data class ActConfigExt(
    /**
     *楼层标题
     */
    var floorTitle: String = "",
    /**
     *楼层标题字体颜色
     */
    val floorTitleFrontColor: String = "",
    /**
     * 楼层背景色值
     */
    val floorBackgroundColor: String = "",
    /**
     * 楼层背景图地址
     */
    val floorBackgroundUrl: String = "",
    /**
     * 楼层背景样式(1-背景图、2-自定义色值)
     */
    val floorBackgroundStyle: Int = 0,
) : Parcelable


/**
 * 样式配置列表
 */
@Serializable
@Parcelize
data class ActConfigContent(
    /**
     * banner类型(1-banner1,2-banner2,依次类推)
     */
    val bannerType: Int = 0,
    /**
     *banner图地址
     */
    var bannerUrl: String = "",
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
    /*********************************************************************** 占位 非接口字段 ********************************************************/
    /**
     * 占位
     */
    var isVisibility: Boolean = true
) : Parcelable
