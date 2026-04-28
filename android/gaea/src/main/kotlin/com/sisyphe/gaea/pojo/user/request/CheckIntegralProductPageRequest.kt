package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

/**
 *
 * 检查积分兑换袋商品是否可以兑换
 */
@Serializable
data class CheckIntegralProductPageRequest(var productInfoList: ArrayList<IntegralProductInfoListItem>) {

    @Serializable
    data class IntegralProductInfoListItem(
        var number: Int, var productCode: String, var productType: String, var ruleId: Long
    )
}


