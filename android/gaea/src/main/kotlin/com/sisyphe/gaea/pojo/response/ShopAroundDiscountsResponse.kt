package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable


@Serializable
data class ShopAroundDiscountsResponse(var data: ArrayList<ShopAroundExclusiveBean> = arrayListOf()) : SuperResponse() {


    @Serializable
    data class ShopAroundExclusiveBean(
        var marketingCategory: String? = null,
        var marketingCategoryName: String = "",
    )

}