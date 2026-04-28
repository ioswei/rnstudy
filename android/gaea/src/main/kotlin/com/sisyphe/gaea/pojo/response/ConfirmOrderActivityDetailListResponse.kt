package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import kotlinx.serialization.Serializable

@Serializable
data class ConfirmOrderActivityDetailListResponse(var data: ArrayList<ProductBean> = arrayListOf()) : SuperResponse()