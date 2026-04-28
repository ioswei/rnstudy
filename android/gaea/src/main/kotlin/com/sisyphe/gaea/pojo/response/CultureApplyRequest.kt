package com.sisyphe.gaea.pojo.response

import kotlinx.serialization.Serializable

@Serializable
data class CultureApplyRequest(

    var activityId: String = "",
    /**
     * 报名人姓名（非实名使用）
     */
    var applicantName: String = "",
    /**
     * 报名人人数（非实名使用）
     */
    var applicantNumber: Int = 1,
    /**
     * 报名人信息列表（实名使用）
     */
    var applicantIdList: List<String> = arrayListOf(),
    /**
     * 问卷答案
     */
    var questionList: List<CulturePreFilledRequest.QuestionAnswer> = arrayListOf()
)