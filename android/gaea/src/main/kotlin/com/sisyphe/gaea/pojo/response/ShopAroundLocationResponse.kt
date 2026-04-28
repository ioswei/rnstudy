package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundLocationResponse(var data: ShopAroundLocationEntity) : SuperResponse() {

    @Serializable
    data class ShopAroundLocationEntity(
        var storeVisitMode: String = ""
    )
}