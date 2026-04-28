package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 新订单支付
 */
@Serializable
data class OrderPayNewRequest(

    var orderCodeList: ArrayList<String> = arrayListOf(),

    var payMethodCode: String,
    /**
     * 支付方式编码  paymentMethodCode  （支付宝：M005；微信：M007）
     */
    var paymentMethodCode: String,
    )