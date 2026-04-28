package com.sisyphe.gaea.pojo.market.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 商城首页营销（促销）楼层实体
 */
@Serializable
@Parcelize
data class MarketHomeSellEntity(
    /**
     * 活动编码
     */
    val activityCode: String = "",
    /**
     *有效起始时间-有效结束时间-相减时间戳
     */
    val phaseDifferenceTimeStamp: Long = 0L,
    /**
     * 楼层背景样式(BACKGROUND_IMAGE:背景图，CUSTOM_COLOR：自定义色值),可用值:BACKGROUND_IMAGE,CUSTOM_COLOR
     */
    val floorBackgroundStyle: String = "",
    /**
     *楼层背景图url
     */
    val floorBackgroundImage: String = "",
    /**
     * 楼层标题
     */
    val floorTitle: String = "",
    /**
     *楼层背景色值
     */
    val floorColorValue: String = "#FFFFFF",
    /**
     *字体颜色：WHITE：白色，BLACK：黑色，GREEN：绿色,可用值:WHITE,BLACK,GREEN
     */
    val fontColor: String = "",
    /**
     * 跳转枚举字符,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_ACTIVITY_LIST_PAGE,APP_NEW_USER_ZONE
     */
    val linkType: String = "",
    /**
     * 跳转页面名称
     */
    val skipName: String = "",
    /**
     * 跳转值:
     * skip_type=5时,为url，其他为id
     */
    val skipValue: String = "",
    /**
     * 跳转子类型（1：文创，3：商品）
     */
    var subSkipType: String = "",
    /**
     * 跳转值子参数 如主题标签页的分类编码
     */
    var subSkipValue: String = "",
    /**
     * 商品信息
     */
    val goodsInfoList: MutableList<ProductInfo> = mutableListOf(),

    ) : Parcelable

@Serializable
@Parcelize
data class ProductInfo(
    /**
     *商品封面图
     */
    var appImgUrl: String = "",
    /**
     *前端展示名
     */
    var appShowName: String = "",
    /**
     *sku编码
     */
    var skuCode: String = "",
    /**
     *spu编码
     */
    var spuCode: String = "",
    /**
     *1商城-3文创-4少儿图书
     */
    var spuType: Int = 0,

    /**
     *优惠金额
     */
    var discountPrice: Double = 0.00,
    /**
     *最高售价
     */
    var maxSalePrice: Double = 0.00,
    /**
     *最高标准价
     */
    var maxStandardPrice: Double = 0.00,
    /**
     *最低售价
     */
    var minSalePrice: Double = 0.00,
    /**
     *最低标准价
     */
    var minStandardPrice: Double = 0.00,
    /**
     *销售价格,多sku默认取第一个
     */
    var salePrice: Double = 0.00,
    /**
     *标准价格,多sku默认取第一个
     */
    var standardPrice: Double = 0.00,
) : Parcelable