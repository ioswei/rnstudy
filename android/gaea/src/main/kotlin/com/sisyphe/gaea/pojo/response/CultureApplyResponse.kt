package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.pojo.response.CultureDetailResponse.ActivityStatus
import com.sisyphe.gaea.pojo.response.CultureDetailResponse.ApplyStatus
import kotlinx.serialization.Serializable

@Serializable
data class CultureGetPreFilledRequest(val activityId: String)

/**
 * 填写/修改预填写信息请求对象
 */
@Serializable
data class CulturePreFilledRequest(
    val activityId: String,
    val applicantInfoList: List<CultureApplicantInfo>,
    /**
     * 报名人数量（非实名时使用）
     */
    val applicantNumber: Int,
    val questionList: List<QuestionAnswer>
) {

    @Serializable
    data class CultureApplicantInfo(
        val applicantId: String,
        val name: String,
    )

    @Serializable
    data class QuestionAnswer(
        val questionId: String,
        val questionAnswer: List<String>
    )
}

@Serializable
data class CulturePreFilledResponse(
    val data: CulturePreFilledEntity = CulturePreFilledEntity()
) : SuperResponse() {

    @Serializable
    data class CulturePreFilledEntity(
        val applicantInfoList: List<ApplicantBean> = arrayListOf(),
        val isRealNameApply: Boolean = false,
        /**
         * 报名人数（非实名使用）
         */
        val applicantNumber: Int = 1,
        val questionList: List<CultureQuestionInfo> = arrayListOf(),
        val singleMaxApplyPeopleNum: Int = 0,
    )
}

@Serializable
data class CultureQuestionListResponse(
    val data: List<CultureQuestionInfo> = arrayListOf()
) : SuperResponse()

@Serializable
data class CultureAnswerListRequest(
    val activityId: String,
    val answerList: List<CulturePreFilledRequest.QuestionAnswer>
)

@Serializable
data class CultureToggleSubscribeStatusResponse(
    val data: Boolean
) : SuperResponse()

@Serializable
data class CultureProductListResponse(val data: List<CultureProductListEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    data class CultureProductListEntity(
        val spuCode: String = "",
        val spuName: String = "",
        val spuType: Int = 0,
        val authorName: String = "",
        val authorAdapter: List<AuthorBean> = arrayListOf(),
        val description: String = "",
        val imgUrl: String = "",
        val press: String = "",
        val price: Double = 0.0,
        val type: VipProductType = VipProductType.CUSTOM_PRODUCT
    ) {

        enum class VipProductType {
            CUSTOM_PRODUCT,
            STATION_PRODUCT
        }
    }
}

@Serializable
data class UserBehaviorInfoResponse(val data: UserBehaviorInfoResponseEntity) : SuperResponse() {

    @Serializable
    data class UserBehaviorInfoResponseEntity(
        //	是否已经报名
        var applied: Boolean = false,
        // 	是否订阅
        var subscribe: Boolean = false,
        // 	是否已收藏
        var collected: Boolean = false,
        //  是否已经预填写报名人
        var existPreApplyInfo: Boolean = false,
    )

}


@Serializable
data class ActivityDetailDynInfoResponse(val data: ActivityDetailDynInfoEntity) : SuperResponse() {

    @Serializable
    data class ActivityDetailDynInfoEntity(
        //	是否已经报名
        var userBehaviorInfo: UserBehaviorInfoResponse.UserBehaviorInfoResponseEntity = UserBehaviorInfoResponse.UserBehaviorInfoResponseEntity(),
        var activityDynInfo: ActivityDynInfoEntity = ActivityDynInfoEntity()

    ) {

        @Serializable
        data class ActivityDynInfoEntity(
            var activityStatus: ActivityStatus = ActivityStatus.NOT_START,
            var applyStatus: ApplyStatus = ApplyStatus.NOT_START,
        )

    }

}



