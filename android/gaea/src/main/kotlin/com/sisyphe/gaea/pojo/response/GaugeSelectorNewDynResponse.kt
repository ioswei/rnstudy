package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 新版规格选择器响应体
 */
@Serializable
data class GaugeSelectorNewDynResponse(val data: GaugeSelectorNewEntity = GaugeSelectorNewEntity()) :
    SuperResponse() {


    @Serializable
    data class GaugeSelectorNewEntity(
        /**
         * 销售属性列表
         */
        var salePropertyList: ArrayList<SalePropertyEntity> = arrayListOf(),
        /**
         * 组合商品
         */
        var comboInfoList: ArrayList<ComboInfoListEntity> = arrayListOf(),
        /**
         * Sku信息列表
         */
        var skuInfoList: ArrayList<skuInfoListEntity> = arrayListOf(),
    ) {


        /**
         * 销售属性列表
         */
        @Serializable
        data class SalePropertyEntity(
            /**
             * 销售规格名称
             */
            var propertyName: String = "",

            /**
             * 销售规格选项
             */
            var propertyValues: ArrayList<propertyValuesEntity>
        ) {

            @Serializable
            data class propertyValuesEntity(
                /**
                 * 是否默认选中
                 */
                var defaultChecked: Boolean = true,
                /**
                 * 展示文本
                 */
                var showText: String = ""
            )
        }

        /**
         * 组合商品
         */
        @Serializable
        data class ComboInfoListEntity(
            var imgUrl: String = "",
            /**
             * 销售规格状态. 业务上没有这个逻辑，后端整合逻辑后给到端上的值,可用值:NORMAL,PRESALE,SOLD_OUT,STOP_SALE,TIMED_SALE
             */
            var salePropertyStatus: String = "",

            /**
             * 组合内商品总数量
             */
            var comboAmount: Int = 0,
            /**
             * 名称
             */
            var comboName: String = "",
            /**
             * 定价
             */
            var comboPrice: String = "",
            /**
             * 套餐类型,可用值:FIXED_COMBO,OPTION_COMBO
             */
            var comboType: String = "",

            /**
             * 组件集合
             */
            var comboGroupList: ArrayList<ComboGroupListEntity>,
            /**
             * 	优惠金额
             */
            var discountAmount: Int = 0,
            /**
             * 券包用途
             */
            var comboPurpose: String = "",
            /**
             * 编码
             */
            var comboCode: String = "",

            ) {

            @Serializable
            data class ComboGroupListEntity(
                /**
                 * 组件集合
                 */
                var comboGroupDetails: ArrayList<ComboGroupDetailsEntity>,
                /**
                 * 优惠金额
                 */
                var discountAmount: String = "",
                /**
                 * 券包用途
                 */
                var comboPurpose: String = "",

                /**
                 * 编码
                 */
                var comboCode: String = ""


            ) {

                @Serializable
                data class ComboGroupDetailsEntity(
                    var spuCode: String = "",
                    var skuCode: String = "",
                )
            }
        }

        /**
         * Sku信息列表
         */
        @Serializable
        data class skuInfoListEntity(

            /**
             * sku图片地址. 如果sku没图，后端会把spu图赋值
             */
            var imgUrl: String = "",
            /**
             * 销售规格状态. 业务上没有这个逻辑，后端整合逻辑后给到端上的值,可用值:NORMAL,PRESALE,SOLD_OUT,STOP_SALE,TIMED_SALE
             */
            var salePropertyStatus: String = "",
            /**
             * 销售规格. 来自：salePropertyList.propertyValues.showText使用-拼接
             */
            var saleProperty: String = "",
            /**
             * 销售价格
             */
            var salePrice: String = "",
            /**
             * 图书-作者名称
             */
            var authorName: String = "",

            var spuType: String = "",
            var spuCode: String = "",
            /**
             * 划线价格
             */
            var standardPrice: String = "",
            /**
             * 图书-出版社名称
             */
            var pressName: String = "",
            /**
             * sku编码
             */
            var skuCode: String = "",
            /**
             * 关联到的组合商品
             */
            var comboCodeList: ArrayList<String> = arrayListOf()
        )


    }

}



