package com.sisyphe.gaea.pojo.mirror.request

import kotlinx.serialization.Serializable

@Serializable
class MirrorStoreNewRequest(
    //站点编号
    var stationCode: String? = null,
    //计算时间
    var arrivalDate: String? = null,
    //[分页]当前页码
    var pageNum: Int = 1,
    //[分页]每页记录数
    var pageSize: Int = 10,
)