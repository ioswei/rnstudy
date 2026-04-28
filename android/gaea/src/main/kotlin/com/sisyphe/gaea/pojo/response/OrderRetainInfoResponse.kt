package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 订单挽留文案
 */
@Serializable
data class OrderRetainInfoResponse(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 文案
         */
        var copywriting: String = "",
        /**
         * 高亮部分
         */
        var highlight: String = "",
        /**
         * 温馨提示. V1.13.0取消订单弹窗使用
         */
        var quickTips:String = "",
        /**
         * 是否重新加回购物车( true：展示 | false：不展示)
         */
        var showRestoreCart:Boolean = false,
    )
}