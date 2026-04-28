package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 积分抽奖详情
 */
@Serializable
data class LuckyDrawDetailResponse(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 广告位列表
         */
        var bannerList: MutableList<AdvBean>? = null,
        /**
         *抽奖活动基本信息
         */
        var base: BaseBean? = null,
        /**
         * 活动奖品列表
         */
        var prizeList: MutableList<PrizeBean>? = null,
    )

    /**
     * 基本信息
     */
    @Serializable
    data class BaseBean(
        /**
         * '活动状态',可用值:NOT_START,PROCESSING,OVER
         */
        var activityStatus: EnumBean? = null,
        /**
         *活动结束时间
         */
        var endTime: String? = null,
        /**
         * 活动id
         */
        var id: String? = null,

        /**
         *图片地址
         */
        var imgUrl: String? = null,
        /**
         * 单次抽奖消耗积分值
         */
        var integralExpendVal: String = "0",
        /**
         *参与次数限制数
         */
        var joinCount: Int = 0,
        /**
         * 参与次数时间段限定方式,可用值:DAY,WEEK,MONTH
         */
        var joinCountTimeLimitWay: EnumBean? = null,
        /**
         *活动名称
         */
        var name: String = "积分抽奖活动",
        /**
         * 参与次数
         */
        var participateCount: Int = 0,
        /**
         *'活动规则文案'
         */
        var ruleContent: String = "",
        /**
         * 活动开始时间
         */
        var startTime: String = "",


        /**
         * 十连抽营销文案
         */
        var tenConsecutiveMarketingCopywriting: String = "",
        /**
         * 十连抽消耗积分值
         */
        var tenIntegralExpendVal: String? = null,
        /**
         * 三连抽消耗积分值
         */
        var threeIntegralExpendVal: String? = null,
        /**
         * 是否显示参与次数
         */
        var isShow: Boolean = false,

        /**
         * 分享标题
         */
        var shareMainTitle: String = "",

        /**
         * 分享副标题
         */
        var shareSubtitles: String = "",

        /**
         * 分享配图
         */
        var sharePicturesUrl: String = "",
    )

    /**
     * 广告位
     */
    @Serializable
    data class AdvBean(
        /**
         * 广告位ID
         */
        var id: String? = null,
        /**
         *图片地址
         */
        var imgUrl: String? = null,
        /**
         * 广告位名称
         */
        var name: String? = null,
        /**
         *新跳转类型,可用值:EXTERNAL_LINK,APP_INNER_GOOD_DETAIL,APP_INNER_BOOKLIST,APP_INNER_GOOD_GROUP,APP_INNER_GOOD_CATEGORY,CORNER_GOOD_BOOK,POPULAR_BOOK,THEME_TAG,AUTHOR,MARKETING_UTIL,SEARCH_RESULT,VIDEO_DETAIL,SINGLE_ACTIVITY,TOUR_ACTIVITY,APP_INNER_GET_COUPON,INTEGRAL_LOTTERY_ACTIVITY,PRODUCT_COLLECTION,ACTIVITY,ORDER,COMMENT,DELIVER_PENDING,DELIVER_ALREADY,COMPLETE,COUPON,AFTER_ORDER,REPLENISH,ACTIVITY_APPLY_SUCCESS,INTEGRAL_MALL,NONE,USER,BOOK_RECOMMEND,CHILD_TOPIC_CATEGORY,CHILD_TOPIC_TAG
         */
        var linkType: String? = null,
        /**
         *跳转名称
         */
        var skipName: String? = null,
        /**
         * target_val跳转值
         */
        var targetVal: String,
        /**
         * 子参数二级跳转值
         */
        var targetSubVal: String? = null
    )

    /**
     * 奖品
     */
    @Serializable
    data class PrizeBean(
        /**
         * 是否有售
         */
        var available: Boolean? = null,
        /**
         *实物奖品商品类型(1图书、3文创)
         */
        var contentType: String? = null,
        /**
         *奖品ID
         */
        var id: String? = null,
        /**
         * 奖品图片地址
         */
        var imgUrl: String? = null,

        /**
         * 奖品名称
         */
        var name: String? = null,
        /**
         * 奖品详细说明
         */
        var prizeDetailDesc: String? = null,
        /**
         * 奖品关联编码(积分事件编码/商品SKU编码/券编码)
         */
        var prizeRelationCode: String? = null,
        /**
         * 奖品关联名称(积分事件名称/商品SKU名称/券名称)
         */
        var prizeRelationName: String? = null,
        /**
         * 奖品个数总限制数
         */
        var prizeTotalLimitAmount: Int? = null,
        /**
         * 奖品类型,可用值:CUSTOM,ELECTRONIC_CARD,INTEGRAL,REAL,COUPON
         */
        var prizeType: EnumBean? = null,
        /**
         *实物奖品spuCode
         */
        var spuCode: String? = null,
        /***********************************非接口数据************************************/
        /**
         * 是否占位
         */
        var isEmpty: Boolean = false,

        /**
         * 奖品等级,可用值:ONE,TWO,THREE
         */
        var prizeGrade: LuckyDrawResponse.EnumBean? = null,
    )

    /**
     * 枚举数据
     */
    @Serializable
    data class EnumBean(
        var value: String = "",
        var label: String = ""
    )

}