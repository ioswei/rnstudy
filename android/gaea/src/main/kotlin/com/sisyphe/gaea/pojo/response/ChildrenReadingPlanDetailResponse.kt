package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class ChildrenReadingPlanDetailResponse(var data: ChildrenReadingPlanDetailEntity = ChildrenReadingPlanDetailEntity()) : SuperResponse() {

    @Serializable
    data class ChildrenReadingPlanDetailEntity(
        /**
         * 阅读计划内商品是否包含营销活动
         */
        var isMarketing: Boolean = false,
        /**
         * 计划内容信息
         */
        var readingPlanSlaveInfos: ArrayList<ReadingPlanSlaveInfo> = arrayListOf(),
//        /**
//         * 阅读目标标签
//         */
//        var readingPlanTargetLabels: ArrayList<ReadingPlanTargetLabel> = arrayListOf(),
        /**
         * 阅读计划类型
         */
        var readingPlanType: ReadingPlanType = ReadingPlanType.ORDINARY,
        /**
         * 反差色
         */
        var textColor: TextColor = TextColor.BLACK,
    ) {

        @Serializable
        @Parcelize
        data class ReadingPlanSlaveInfo(
            /**
             * 阅读计划内容编码
             */
            var contentCode: String = "",
            /**
             * 阅读计划内容标题
             */
            var contentTitle: String = "",
            /**
             * 阅读计划内容概述
             */
            var contentSummary: String = "",
            /**
             * 阅读计划图书数量
             */
            var productAmount: Int = 0,
            /**
             * 阅读计划总价
             */
            var salePriceSum: Double = 0.0,
            /**
             * 阅读计划商品列表
             */
            var readingPlanSlaveProductInfos: ArrayList<ReadingPlanSlaveProductInfo> = arrayListOf(),
            /**
             * 是否折叠
             */
            @Transient
            var isCollapsed: Boolean = true,

            @Transient
            var isSelected: Boolean = true,

            ) : Parcelable {

            @Serializable
            @Parcelize
            data class ReadingPlanSlaveProductInfo(
                var sort: Int = 0,
                var spuCode: String = "",
                var skuCode: String = "",
                var recommendReason: String = "",
                var goodsTypeEnum: GoodsType = GoodsType.SKU,
                var goodsSearchResponseDTO: GoodsEntity = GoodsEntity(),
                var appImgUrl: String = "",
                var appShowName: String = "",
                var standardPrice: Double = 0.00,
                var salePrice: Double = 0.00,

                /**
                 * 判断（1：渲染推荐原因 2：渲染内容简介）
                 */
                var judgment: Int = 1,

                @Transient
                var isSelected: Boolean = true


            ) : Parcelable {

                enum class GoodsType {
                    SKU,
                    COMBO
                }
            }
        }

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
    }
}