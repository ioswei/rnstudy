package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class IntegralStatisticsResponse(var data: DataBean = DataBean()) : SuperResponse() {
    @Serializable
    data class DataBean(
        /**
         * 总积分（当前有效积分+待生效积分)
         */
        val totalAmount: Double = 0.0,
        /**
         * 当前有效积分
         */
        val validAmount: Double = 0.0,
        /**
         * 待生效积分
         */
        val waitAmount: Double = 0.0,
        /**
         * 本月到期积分
         */
        val willDueAmount: Double = 0.0,

        /**
         * 本月到期时间
         */
        val willDueDate: String? = null
    )
}