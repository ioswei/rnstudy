package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


@Serializable
@Parcelize
data class GetOperationPositionResponse(var data: DataBean? = null) : SuperResponse(), Parcelable {

    @Serializable
    @Parcelize
    data class DataBean(
        /**
         * 样式配置
         */
        val styleConfigs: MutableList<StyleConfigsBean> = mutableListOf()
    ): Parcelable

    @Serializable
    @Parcelize
    data class StyleConfigsBean(
        /**
         * 图片链接
         */
        val imageUrl: String = "",
        /**
         * 跳转枚举字符,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES,APP_YEAR_PRODUCT_COLLECTION,APP_CALENDAR,APP_CHILD,APP_CULTURAL_CREATIVITY,APP_GENERAL_PAVILION,APP_BOOK_DASH,APP_SUBJECT_SEARCH,APP_CUSTOMIZED,APP_STORE_SEARCH_BOOK,IMPORTANT,RANK,CATEGORY,ACTIVITY_LINK,READING_REVIEW_RESOURCES,APP_CULTURAL_CLASSIFY,APP_SHOP_HOMEPAGE,APP_MIRROR_STORE,APP_ANNIVERSARY_GROWTH,APP_PRESS,APP_OFFLINE_ORDER,APP_CONTENT_TOPIC,APP_HEAVYWEIGHT_RELEASE,APP_LIST,APP_NEW_BOOK,APP_THEME_BOOK_SELECTION,APP_DAILY_RECOMMENDATION,APP_CLASSIFICATION,APP_BOOK_LIST,APP_DIGEST_BOOK_REVIEW,APP_MY_CARD_BAG,APP_MY_POINTS,APP_HEAVYWEIGHT_RELEASE_DETAIL,APP_ACTIVITY_LIST_PAGE,APP_NEW_USER_ZONE,CHILD_RANK,CHILD_TOPIC_CATEGORY_PAGE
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
         * 跳转子类型
         */
        val subSkipType: String = "",
        /**
         * 跳转值子参数 如主题标签页的分类编码
         */
        val subSkipValue: String = "",
    ): Parcelable

}



