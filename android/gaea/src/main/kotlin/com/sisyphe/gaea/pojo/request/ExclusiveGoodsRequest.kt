package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ExclusiveGoodsRequest(
    var pageNum:Int = 1,
    var pageSize:Int = 10,
    var tagCode:String
    //var goodsType:String?=""
)
