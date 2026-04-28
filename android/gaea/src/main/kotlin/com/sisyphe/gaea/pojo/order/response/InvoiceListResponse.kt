package com.sisyphe.gaea.pojo.order.response

import com.sisyphe.gaea.entity.InvoiceEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class InvoiceListResponse(var data: InvoiceEntity = InvoiceEntity()) : SuperResponse()