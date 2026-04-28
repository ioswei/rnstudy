package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable


@Serializable
data class SearchScanGoodRequest(
    var pageNum:Int = 1,
    var pageSize:Int = 10,
    var skuCode:String="",
    var stationCode:String="")