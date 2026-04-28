package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable


@Serializable
data class ShopAroundDiscountsListResponse(var data: PageEntity<ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.ConditionActivityEntity> = PageEntity()) :
    SuperResponse()