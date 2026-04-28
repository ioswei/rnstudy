package com.sisyphe.gaea.entity

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CultureReviewResponse(var data: List<CultureActivityEntity> = arrayListOf()) : SuperResponse()