package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundDiscountImageResponse(var data: ShopAroundDiscountImageEntity) : SuperResponse() {
    @Serializable
    data class ShopAroundDiscountImageEntity(
        var imgUrl: String = ""
    )


}