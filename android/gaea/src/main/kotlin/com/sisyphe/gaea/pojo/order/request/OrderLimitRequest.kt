package com.sisyphe.gaea.pojo.order.request

import kotlinx.serialization.Serializable

/**
 * channel 使用渠道：1=app、2=微信小程序
 * cityCode 市编码
 * districtCode 区编码
 * provinceCode 省编码
 */
@Serializable
data class OrderLimitRequest(val channel: Int = 1, val provinceCode: Int, val cityCode: Int, val districtCode: Int)