package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class ChildrenReadingPlanDetailHeaderResponse(var data: ChildrenReadingPlanDetailHeaderEntity = ChildrenReadingPlanDetailHeaderEntity()) : SuperResponse()

@Serializable
@Parcelize
data class ChildrenReadingPlanDetailHeaderEntity(
    /**
     * 阅读计划名称
     */
    var readingPlanName: String = "",
    /**
     * 阅读计划最小年龄
     */
    var minAge: BabyAge = BabyAge.ZERO,
    /**
     * 阅读计划最大年龄
     */
    var maxAge: BabyAge = BabyAge.TWELVE,
    /**
     * 阅读计划简介
     */
    var readingPlanIntroduce: String = "",
    /**
     * 阅读计划已完成数量
     */
    var unlockNumber: Int = 0,
    /**
     * 阅读计划书本总数量
     */
    var productAmount: Int = 0,
    /**
     * 阅读建议
     */
    var readingProposal: String = "",
    /**
     * 阅读建议时长
     */
    var recommendedReading: String = "",
    /**
     * 头部底图
     */
    var readingPlanSmallPictureImgUrl: String = "",
    /**
     * 计划亮点图
     */
    var readingPlanHighlightsImgUrl: String = "",
    /**
     * 阅读计划销量
     */
    var buyNumber: Int = 0,
    /**
     * 目标标签
     */
    var readingPlanTargetLabels: ArrayList<ReadingPlanTargetLabel> = arrayListOf(),
    /**
     * 图书构成
     */
    var readingPlanBookConstitute: String = "",

    /**
     * 阅读计划详情分享文案
     */
    var readingPlanShareCopy: String = "",
    /**
     * 分享 H5 地址
     */
    var h5ShareUrl: String = "",
    /**
     * 反差色
     */
    var textColor: TextColor = TextColor.BLACK
) : Parcelable {
    enum class BabyAge(val age: Int) {
        ZERO(0),
        ONE(1),
        TWO(2),
        THREE(3),
        FOUR(4),
        FIVE(5),
        SIX(6),
        SEVEN(7),
        EIGHT(8),
        NINE(9),
        TEN(10),
        ELEVEN(11),
        TWELVE(12),
    }
}