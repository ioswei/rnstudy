package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class ExclusiveGoodsResponse(var data: PageEntity<ExclusiveGoodsEntity> = PageEntity()) :
    SuperResponse()


@Serializable
@Parcelize
data class ExclusiveGoodsEntity(
    /**
     * 卡片图片url
     */
    var cardImageUrl: String = "",
    /**
     * 卡片类型（LARGE_CARDS：大卡片 SMALL_CARDS：小卡片）,可用值:LARGE_CARDS,SMALL_CARDS
     */
    var cardType: String = "",
    /**
     * 自定义标签
     */
    var goodsLabelInfos: ArrayList<GoodsLabelInfo> = arrayListOf(),
    /**
     * 商品类型（SISYOHUS_PRODUCT：西西弗出品 EXCLUSIVE_CULTURAL_CREATIVITY：
     * 独家文创 EXCLUSIVE_CHANNEL：独家渠道）,
     * 可用值:SISYOHUS_PRODUCT,EXCLUSIVE_CULTURAL_CREATIVITY,EXCLUSIVE_CHANNEL
     */
    var goodsType: String = "",
    /**
     * 	内容形式,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,
     * 	APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,
     * 	THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,
     * 	APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,
     * 	DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,
     * 	INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG,REVIEW_RESOURCES
     */
    var linkType: String = "",
    /**
     * 商品名称/自定义名称
     */
    var showCopy: String = "",
    /**
     * 跳转页面名称
     */
    var skipName: String = "",
    /**
     * 跳转页面值（跳转值）
     */
    var skipValue: String = "",
    /**
     * 跳转子类型（1：文创，3：商品）
     */
    var subSkipType: String = "",
    /**
     * 跳转值子参数 如主题标签页的分类编码
     */
    var subSkipValue: String = ""
) : Parcelable

@Serializable
@Parcelize
data class GoodsLabelInfo(
    /**
     * 标签名称
     */
    var labelName: String = ""
) : Parcelable


