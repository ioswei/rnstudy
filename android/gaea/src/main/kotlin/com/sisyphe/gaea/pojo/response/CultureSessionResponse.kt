package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CultureSessionResponse(var data: CultureDetailResponse.CultureInfoBean.TourActivity = CultureDetailResponse.CultureInfoBean.TourActivity()) : SuperResponse()