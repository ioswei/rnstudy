package com.sisyphe.gaea.entity

import kotlinx.serialization.Serializable

@Serializable
data class OptimalPriceCalculatorRequest(
        /**
         * 计划商品信息
         */
        val readingPlanSlaveProductInfoList: MutableList<ReadingPlanSlaveProductEntity> = mutableListOf(),
) {
    @Serializable
    class ReadingPlanSlaveProductEntity(
            /**
             * 商品类型,可用值:SKU,COMBO
             */
            val goodsTypeEnum: String? = null,
            /**
             * 销售价格
             */
            val salePrice: Double? = null,
            /**
             * 标准价格
             */
            val standardPrice: Double? = null,
            /**
             * 商品编码(sku编码)
             */
            val skuCode: String? = null,
            /**
             * 商品名称
             */
            val skuName: String? = null,
    )
}