package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class CertificateModifyRequest(val certificateCode: String? = null)