package com.sisyphe.gaea.pojo.market.response

import com.sisyphe.gaea.entity.PreSaleEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 预售商品信息
 */
@Serializable
data class PresaleInfoResponse(var data: PreSaleEntity = PreSaleEntity()) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 预售运营文案
         */
        @Deprecated(
            message = "该字段由于功能已经废弃，所以不在提供，请不要使用",
            level = DeprecationLevel.HIDDEN
        )
        var advanceDescription: String = "",
        /**
         * 预售状态： 1 创建； 2 开始； 3 取消； 4 结束
         */
        var advanceStatus: Int = 0,
        /**
         * 预售总库存（所有sku总库存）
         */
        var presentAdvanceStock: Int = 0,
        /**
         * 开始时间
         */
        var advanceTime: String = "",
        /**
         * 批次名称
         */
        var batchName: String? = "",
        /**
         * 创建时间
         */
        var createTime: String = "",
        /**
         * 预计发货时间
         */
        var estimateDate: String = "",
        /**
         * 结束时间
         */
        var finishTime: String = "",
        /**
         * 预售ID
         */
        var id: String = "",
        /**
         * 商品是否订阅预售 true是 false否
         */
        var isRemind: Boolean = false,
        /**
         * 限购数量
         */
        var quantityLimit: Int = 0,
        /**
         * 商品名称
         */
        var spuName: String? = "",

        var skuList: ArrayList<PresaleLimitEntity> = arrayListOf()
    ) {

        @Serializable
        data class PresaleLimitEntity(
            var advanceStock: Int = 0,
            var quantityLimit: Long = 0L,
            var skuCode: String = "",
        )
    }
}