package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class ChildrenReadPlanResponse(var data: ArrayList<ChildrenReadPlanEntity> = arrayListOf()) : SuperResponse() {

    @Serializable
    @Parcelize
    data class ChildrenReadPlanEntity(
        /**
         * 图书数量
         */
        var productAmount: Int = 0,
        /**
         * 图书构成
         */
        var readingPlanBookConstitute: String = "",
        /**
         * 阅读计划唯一编码
         */
        var readingPlanCode: String = "",
        /**
         * 计划封面图
         */
        var readingPlanCoverImgUrl: String = "",
        /**
         * 计划封面小图
         */
        var readingPlanSmallPictureImgUrl: String = "",
        /**
         * 阅读计划标题
         */
        var readingPlanName: String = "",
        /**
         * 阅读目标标签
         */
        var readingPlanTargetLabels: ArrayList<ReadingPlanTargetLabel> = arrayListOf(),
        /**
         * 阅读计划类型（ORDINARY：普通，STAGE：阶段）
         */
        var readingPlanType: ReadingPlanType = ReadingPlanType.ORDINARY,
        /**
         * 阅读建议
         */
        var readingProposal: String = "",
        /**
         * 文本颜色（WHITE：白色，BLACK：黑色）
         */
        var textColor: TextColor = TextColor.BLACK,

        @Transient
        var itemType: ItemType = ItemType.ITEM_NORMAL

    ) : Parcelable {

        enum class ReadingPlanType {
            /**
             * 普通
             */
            ORDINARY,

            /**
             * 阶段
             */
            STAGE
        }

        enum class ItemType {
            ITEM_HEADER,
            ITEM_NORMAL,
            ITEM_FOOTER,
        }

    }

}

enum class TextColor {
    WHITE,
    BLACK
}

@Serializable
@Parcelize
data class ReadingPlanTargetLabel(
    /**
     *标签
     */
    var readingPlanTarget: String = ""
) : Parcelable

@Serializable
data class ChildrenAgeCopyWritingResponse(var data: ChildrenAgeCopyWritingEntity = ChildrenAgeCopyWritingEntity()) : SuperResponse() {

    @Serializable
    data class ChildrenAgeCopyWritingEntity(var copywriting: String = "")
}