package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 订单支付
 */
@Serializable
data class OrderPayNewResponseX(var data: DataBean? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        /**
         * 是否支付成功, 不需要支付时返回false,需要时返回true，通过预支付信息唤起支付弹窗
         */
        var needPay: Boolean = false,
        /**
         * 预支付信息
         */
        var prePayData: String = "",
        /**
         * 支付渠道编码
         * 支付宝官方渠道：C030；微信官方渠道：C031；银联支付宝在线支付渠道：C042；银联微信在线支付渠道：C043；易宝支付宝在线支付渠道：C050；易宝微信在线支付渠道：C049
         */
        var channelCode: String? = null,
    )
}