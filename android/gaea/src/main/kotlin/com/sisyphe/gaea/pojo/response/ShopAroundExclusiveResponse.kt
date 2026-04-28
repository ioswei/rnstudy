package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable


@Serializable
data class ShopAroundExclusiveResponse(var data: ArrayList<ShopAroundExclusiveBean> = arrayListOf()) : SuperResponse() {


    @Serializable
    data class ShopAroundExclusiveBean(
        var categoryCode: String? = null,
        var categoryName: String = "",
    )

}