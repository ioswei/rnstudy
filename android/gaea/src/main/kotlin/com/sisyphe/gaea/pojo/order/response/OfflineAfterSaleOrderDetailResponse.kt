package com.sisyphe.gaea.pojo.order.response

import com.gaea.ext.exec.entity.SuperResponse

@kotlinx.serialization.Serializable
data class OfflineAfterSaleOrderDetailResponse(var data: OfflineAfterSaleOrderRecordEntity = OfflineAfterSaleOrderRecordEntity()) : SuperResponse()