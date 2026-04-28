package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 少儿馆 阅读计划列表
 */
@Serializable
data class ChildrenReadingPlanDetailRequest(var readingPlanCode: String)