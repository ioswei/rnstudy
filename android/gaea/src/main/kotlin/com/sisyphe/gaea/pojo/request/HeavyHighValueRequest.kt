package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 重磅列表详情
 */
@Serializable
data class HeavyHighValueRequest(

    //当前页码
    var pageNum: Int = 0,
    //每页显示数量/请求天数
    var pageSize: Int? = 0,
    //HOTTEST,LATEST
    var orderField:String="LATEST"
)