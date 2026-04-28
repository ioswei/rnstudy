package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 重磅列表详情
 */
@Serializable
data class HeavyDetailPageRequest(
    //	起点日期(yyyyMMdd)
    var beginDate: String = "",
    //重磅分类ID
    var categoryId: Int? = null,
    //是否以人气排序(想要人数降序)
    var hasWantedSort: Boolean = false,
    //操作：BEFORE 日期之前 ，CURRENT 当前日期 ，AFTER 日期之后,可用值:AFTER,BEFORE,CURRENT
    var operator: String? = null,
    //当前页码
    var pageNum: Int = 0,
    //每页显示数量/请求天数
    var pageSize: Int? = 0,
)