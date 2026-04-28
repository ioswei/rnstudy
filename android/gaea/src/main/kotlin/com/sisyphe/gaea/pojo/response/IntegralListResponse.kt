package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
class IntegralListResponse(var data: PageEntity<IntegralListBean>? = null) : SuperResponse() {
    @Serializable
    data class IntegralListBean(
        val batchCode: String = "",
        /**
         * 1 获取； 2 消耗； 3 过期
         */
        val batchState: Int = 0,
        val integral: Double = 0.0,
        /**
         * 0 待生效；1 生效
         */
        val integralDetailStatus: Int = 0,
        val isAfterSale: Boolean = false,
        val remark: String = "",
        val time: String = "",
        val title: String = "",
        /**
         * 交易时间
         */
        val tradingHours: String = "",
        /**
         * CONSUME_EVENT 消费获得积分；MANUAL_SUPPLEMENT 手动补录；SYSTEM_SUPPLEMENT 系统补录
         */
        val integralDetailType: String = "",
    )
}