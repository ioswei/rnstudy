package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

@Serializable
class MirrorAllProductRequest(
    // 站点编号
    var stationCode: String,
    //[分页]当前页码
    var pageNum: Int = 1,
    //[分页]每页记录数
    var pageSize: Int = 10,
    var orderField: ArrayList<String> = arrayListOf(),
    var orderDirection: String? = null,
)