package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class IntegralCategoryResponse(var data: MutableList<DataBean> = mutableListOf()) : SuperResponse() {
    @Serializable
    data class DataBean(
        /**
         * 积分商品类目名称
         */
        val categoryName: String = "",
        /**
         * 序号
         */
        val showingOrder: String = "",
        /**
         * 积分商城类目Id
         */
        val id: String = "",
        /************************************非接口字段**************************************/
        /**
         *是否选中
         */
        var isSelected: Boolean = false
    )
}