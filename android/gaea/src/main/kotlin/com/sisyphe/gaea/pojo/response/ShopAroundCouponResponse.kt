package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.CouponActivityEntity
import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundCouponResponse(var data: PageEntity<CouponActivityEntity> = PageEntity()) : SuperResponse()
