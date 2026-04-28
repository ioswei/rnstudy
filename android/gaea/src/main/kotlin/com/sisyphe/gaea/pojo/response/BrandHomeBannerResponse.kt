package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse

@kotlinx.serialization.Serializable
data class BrandHomeBannerResponse(var data: BrandHomeBannerEntity) : SuperResponse() {

    @kotlinx.serialization.Serializable
    data class BrandHomeBannerEntity(
        /**
         * 图片地址
         */
        var imgUrl: String = "",
        /**
         * 跳转类型,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY
         */
        var linkType: String = "",
        /**
         * banner名称
         */
        var name: String = "",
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
         *  二级跳转值
         */
        var subSkipValue: String = ""
    )
}