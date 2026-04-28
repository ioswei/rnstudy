package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class HeavyProductListResponse(val data: List<HeavyProductListEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    data class HeavyProductListEntity(
        /**
         * 发售日期（用于请求数据）
         */
        var releaseDate: String = "",
        /**
         * 发售标签
         */
        var releaseTag: String = "",

        /**
         * 展示日期
         */
        var showDate: String = "",

        /**
         * 当前日期是否高亮
         */
        var highlight: Boolean = false,

        /**
         * 发售商品列表
         */
        var goods: List<HeavyProductEntity> = arrayListOf(),

        ) {

        @Serializable
        data class SellingPoint(
            var saleTag: String = "",
            var saleTagContent: String = "",
        )

        @Serializable
        data class HeavyProductEntity(
            /**
             * 背景颜色
             */
            var homeBackgroundColor: String = "#FFFFFF",
            /**
             * 日期标签
             */
            var homeDateTag: String = "",
            /**
             * 封面图
             */
            var homeImageUrl: String = "",
            /**
             * 副标题
             */
            var homeSubTitle: String = "",
            /**
             * 标题
             */
            var homeTitle: String = "",
            /**
             * 封面视频
             */
            var homeVideoUrl: String = "",
            /**
             * 是否开售
             */
            var openSale: Boolean = false,
            /**
             * 发售日历 id
             */
            var releaseCalendarId: Int = 0,
            /**
             * 发售日期
             */
            var releaseDate: String = "",
            /**
             * 发售时间
             */
            var releaseTime: String = "",
            /**
             * 开售按钮文案
             */
            var saleButtonShow: String = "",
            /**
             * 开售时间戳
             */
            var saleTimeStamp: Long = 0L,
            /**
             * 是否今日开售
             */
            var todaySale: Boolean = false,
            /**
             * 是否想要
             */
            var wanted: Boolean = false,
            /**
             * 想要人数头像
             */
            var wantedAvatarUrl: List<WantedAvatarEntity> = arrayListOf(),
            /**
             * 想要人数
             */
            var wantedNum: Int = 0,

            /**
             *跳转结束时间
             */
            var cardLinkEndTimeStamp: Long = 0L,
            /**
             *跳转开始时间
             */
            var cardLinkStartTimeStamp: Long = 0L,
            /**
             *卡片跳转类型(1-重磅详情页,2-其它页面)
             */
            var cardLinkType: Int = 0,
            /**
             *跳转类型,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_ACTIVITY_LIST_PAGE,APP_NEW_USER_ZONE,CHILD_RANK,CHILD_TOPIC_CATEGORY_PAGE,APP_MAIN_CARD_DETAILS,APP_FAMILY_CARD_INVITATION_RECORD,APP_FAMILY_CARD_DETAILS
             */
            var linkType: String = "",
            /**
             *跳转名称
             */
            var skipName: String = "",
            /**
             *跳转值
             */
            var skipValue: String = "",
            /**
             *二级跳转类型
             */
            var subSkipType: String = "",
            /**
             *二级跳转值
             */
            var subSkipValue: String = "",

            /**
             * 卖点标签
             */
            var sellingPoint: List<SellingPoint> = arrayListOf(),

            /**
             * 1 白色； 2 黑色
             */
            var homeTextColor: Int = 1,

            /**
             * 时间轴展示用发售时间
             */
            val showDateTime: String = "",

            /**
             * 是否展示倒计时
             */
            val enableCountdown: Boolean = false,
        ) {

            /**
             * 想要头像对象
             */
            @Serializable
            data class WantedAvatarEntity(var userCode: String = "", var url: String = "")

        }
    }
}