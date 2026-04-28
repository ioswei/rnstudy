package com.sisyphe.gaea.pojo.order.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class OrderDetailCancelApplyResponse(var data: DataBean? = null) : SuperResponse() {
    @Serializable
    @Parcelize
    class DataBean(
        /**
         * 创建时间
         */
        var createTime: String = "",
        /**
         * 订单取消状态 1=取消中、2=取消成功、3=取消失败
         */
        var orderCancelStatus: String = "",
        /**
         * 订单Code
         */
        var orderCode: String = "",
        /**
         * 更新时间
         */
        var updateTime: String = "",
        /**
         * 用户Code
         */
        var userCode: String = ""
    ) : Parcelable
}