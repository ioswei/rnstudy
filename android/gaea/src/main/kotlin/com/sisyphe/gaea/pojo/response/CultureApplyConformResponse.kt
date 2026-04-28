package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class CultureApplyConformResponse(var data: CultureApplyConfirmBean = CultureApplyConfirmBean()) : SuperResponse() {

    @Serializable
    data class CultureApplyConfirmBean(
        var singleMaxApplyPeopleNum: Int = 0,
        val applicantNumber: Int = 0,
        var applicantInfoList: ArrayList<ApplicantBean> = arrayListOf(),
        var questionList: ArrayList<CultureQuestionInfo> = arrayListOf(),
    )
}

@Serializable
data class CultureQuestionInfo(
    /**
     * 是否是必填
     */
    var required: Boolean = false,
    var questionId: String = "",
    var questionTitle: String = "",
    var questionType: QuestionType = QuestionType.SINGLE,
    var questionContentList: List<QuestionContent> = arrayListOf(),
    /**
     * 只有预填了信息的才会有数据
     */
    val questionAnswer: List<String> = arrayListOf(),
    /**
     * 上次是否选中
     */
    val selected: Boolean = false,
) {

    @Serializable
    data class QuestionContent(
        var contentItemId: String = "",
        var contentItemValue: String = "",

        @Transient
        var isCheck: Boolean = false
    )

}

enum class QuestionType {
    /**
     * 单选题
     */
    SINGLE,

    /**
     * 多选题
     */
    MULTIPLE,

    /**
     * 主观题
     */
    SUBJECTIVE,
}