package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
data class ChildrenReadPlanProductRequest(
    /**
     * 阅读计划内容唯一编码
     */
    var contentCode:String = "",
    var pageNum:Int = 1,
    var pageSize:Int = 10
)
