package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.response.CultureProductListResponse.CultureProductListEntity
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class CultureDetailResponse(val data: CultureInfoBean = CultureInfoBean()) : SuperResponse() {

    @Serializable
    data class CultureInfoBean(
        var baseInfo: BaseInfo = BaseInfo(),
        var activityGuestSortList: List<GuestSortList> = arrayListOf(),
        var authorInfoList: List<CultureAuthorEntity> = arrayListOf(),
        var guestInfoList: List<GuestInfo> = arrayListOf(),
        var tourActivityInfo: TourActivity = TourActivity(),
        /**
         * 是否展示巡回活动查看更多 true:展示 false:不展示
         */
        var isShowSeeMore: Boolean = false,
//        /**
//         * 是否需要实名报名
//         */
//        var isRealNameApply: Boolean = false,

        /**
         * 活动嘉宾信息
         */
        var guestWorksList: List<CultureProductListEntity> = arrayListOf(),

        /**
         * 活动回顾信息
         */
        var activityReviewInfo: CultureReviewEntity? = null,
        /**
         * 是否已经预填写报名人
         */
        var existPreApplyInfo: Boolean? = null,
        /**
         * 是否订阅
         */
        var subscribe: Boolean = false,
    ) {
        @Serializable
        @Parcelize
        data class BaseInfo(
            var headImg: String = "",
            var areaCity: String = "",
            var activityName: String = "",
            var activityStartTime: String = "",
            var activityEndTime: String = "",
            var addressDetail: String = "",
            var stationName: String = "",
            var stationCode: String = "",
            var activityContentUrl: String = "",
            var applyInstructions: String = "",
            var collectCount: Int = 0,
            var applyStartTime: String = "",
            /**
             * 是否需要实名报名
             */
            var isRealNameApply: Boolean = false,
            var applyEndTime: String = "",
            /**
             * 活动状态
             */
            var activityStatus: ActivityStatus = ActivityStatus.NOT_START,
            /**
             * 报名状态
             */
            var applyStatus: ApplyStatus = ApplyStatus.NOT_START,
            /**
             * 活动上架状态
             */
            var publishStatus: PublishStatus = PublishStatus.NOT_RELEASE,

            var currentSystemTime: String = "",

            var typeAttr: Int = 0,

            /**
             * 是否需要答题
             */
            val enableNeedAnswer: Boolean = false,
        ) : Parcelable

        @Serializable
        data class GuestSortList(
            var activityId: String = "",
            var refId: String = "",
            /**
             * 1 站内作者； 2 站外作嘉宾
             */
            var type: Int = 2,
            var sort: Int = 0,
            var createTime: String = "",
            var updateTime: String = "",
        )

        @Serializable
        data class CultureAuthorEntity(
            var authorCode: String = "",
            var authorName: String = "",
            var description: String = "",
            var imgUrl: String = "",
        )

        @Serializable
        @Parcelize
        data class GuestInfo(
            var guestId: String = "",
            var guestName: String = "",
            var description: String = "",
            var imgUrl: String = "",
        ) : Parcelable

        @Serializable
        data class TourActivity(
            /**
             * 巡回活动编码
             */
            var tourActivityId: String = "",
            var tourActivityName: String = "",
            var description: String = "",
            var imgUrl: String = "",
            var tourActivityShareUrl: String = "",
            var activityInfoList: ArrayList<ActivityInfo> = arrayListOf(),
            var renderingStyleEnum: RenderingStyle = RenderingStyle.DIFFERENT
        ) {

            @Serializable
            data class ActivityInfo(
                var activityEndTime: String = "",
                var activityId: String = "",
                var activityName: String = "",
                /**
                 * 活动副标题
                 */
                var activitySecondaryTitle: String = "",
                var activityStartTime: String = "",
                var activityStatus: ActivityStatus = ActivityStatus.NOT_START,
                var areaCity: String = "",
                var addressDetail: String = "",
                var stationName: String = "",
                var stationCode: String = "",
                /**
                 * 0 item different; 1 item same; 2 footer
                 */
                @Transient
                var type: RenderingStyle = RenderingStyle.DIFFERENT,

                /**
                 * 是否选中
                 */
                @Transient
                var isSelected: Boolean = false
            )
        }

        @Serializable
        data class CultureReviewEntity(
            var activityId: String,
            var articleReviewInfo: ArticleReviewEntity? = null,
            var photoReviewInfos: List<PhotoReviewEntity> = arrayListOf(),
            var textReviewInfo: TextReviewEntity? = null,
        ) {
            @Serializable
            data class ArticleReviewEntity(
                var linkType: String = "",
                var skipName: String = "",
                var skipValue: String = "",
                var subSkipType: String = "",
                var subSkipValue: String = "",
            )

            @Serializable
            data class PhotoReviewEntity(
                var description: String = "",
                var imgUrl: String = "",
                /**
                 * 剩余张数（用于超过9张时折叠）
                 */
                @Transient
                var remainingCount: Int = 0
            )

            @Serializable
            data class TextReviewEntity(var text: String = "")
        }
    }

    enum class RenderingStyle {
        SAME_CITY,
        DIFFERENT,

        @Transient
        FOOT,
    }

    enum class ActivityStatus {
        NOT_START,
        IN_PROGRESS,
        OVER
    }

    enum class PublishStatus {
        NOT_RELEASE,
        RELEASED,
        CANCEL_RELEASE,
        DELETED,
    }

    enum class ApplyStatus {
//        /**
//         * 表示用户已报名状态
//         */
//        HasApply,

        /**
         * 报名未开始
         */
        NOT_START,

        /**
         * 报名进行中
         */
        IN_PROGRESS,

        /**
         * 报名人已满
         */
        PEOPLE_FULL,

        /**
         * 报名已结束
         */
        OVER,
    }
}