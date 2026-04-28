package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 30周年活动请求
 * preSaleId 预售活动Id
 * preSaleSkuCode 预售活动skuCode
 */
@Serializable
data class City30YearListRequest(var preSaleId: String?, var preSaleSkuCode: String?)