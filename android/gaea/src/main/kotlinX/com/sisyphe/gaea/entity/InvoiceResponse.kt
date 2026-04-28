package com.sisyphe.gaea.entity

import com.gaea.ext.exec.entity.SuperResponse

@kotlinx.serialization.Serializable
data class InvoiceResponse(var data: InvoiceEntity = InvoiceEntity()) : SuperResponse()