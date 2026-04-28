package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
class CityCultureActivityListRequest(

    /**
     * 当前页码
     */
    var pageNum: Int = 1,
    /**
     * 每页记录数
     */
    var pageSize: Int = 10,
    /**
     * 活动时间(yyyy-MM-dd HH:mm:ss)
     */
    var activityTime: String? = null,
    /**
     * 城市名称（例如重庆、北京、天津）不传递查询全国
     */
    var cityName: String? = null,
    /**
     * 站点编码
     */
    var stationCode: String? = null
)