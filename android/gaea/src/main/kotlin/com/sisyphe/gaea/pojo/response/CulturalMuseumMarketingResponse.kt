package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse

/**
 * 文创馆-营销楼层
 */
@kotlinx.serialization.Serializable
data class CulturalMuseumMarketingResponse(var data: MutableList<MarketingEntity> = mutableListOf()) :
    SuperResponse() {
    @kotlinx.serialization.Serializable
    data class MarketingEntity(
        /**
         * 楼层背景图
         */
        var bgImgUrl: String = "",
        /**
         * 楼层类型,可用值:STANDARD,CUSTOM
         */
        var floorType: String = "",
        /**
         * 文创馆营销楼层配置ID
         */
        var id: Int = 0,
        /**
         * 跳转类型,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY
         */
        var linkType: String = "",
        /**
         * 推荐位数量
         */
        var recommendQuantity: Int = 0,
        /**
         * 跳转名称
         */
        var skipName: String = "",
        /**
         * 跳转值
         */
        var skipValue: String = "",
        /**
         * 二级跳转类型
         */
        var subSkipType: String = "",
        /**
         * 二级跳转值
         */
        var subSkipValue: String = "",
        /**
         * 楼层标题
         */
        var title: String = "",
        /**
         * 推荐位列表
         */
        var recommendList: MutableList<MarketingItemEntity> = mutableListOf(),

        /*****************************************************二次请求商品组列表数据**********************************************************/
        /**
         * 商品列表数据
         */
        var goodsList: MutableList<GoodsEntity> = mutableListOf(),

        )

    @kotlinx.serialization.Serializable
    data class MarketingItemEntity(
        /**
         * 推荐位配图
         */
        var imgUrl: String = "",
        /**
         * 跳转类型,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY
         */
        var linkType: String = "",
        /**
         * 推荐位数量
         */
        var recommendQuantity: Int = 0,
        /**
         * 跳转名称
         */
        var skipName: String = "",
        /**
         * 跳转值
         */
        var skipValue: String = "",
        /**
         * 二级跳转类型
         */
        var subSkipType: String = "",
        /**
         * 二级跳转值
         */
        var subSkipValue: String = "",
    )

}
