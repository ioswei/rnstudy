package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 规格选择器数据请求
 */
@Serializable
open class GaugeSelectorDynRequest(
    var activityCode: String = "",
    var quantity: Int = 0,
    var spuCode: String = "",
    var skuCode: String = "",
    var goodsType: String = "",
    var usageChannel: String = ""
)