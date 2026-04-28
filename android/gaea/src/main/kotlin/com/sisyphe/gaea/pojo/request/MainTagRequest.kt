package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable


/**
 * filterCode 是否过滤登录用户订阅及浏览历史，未登录用户不过滤,默认不过滤 1.15版本新增字段
 */
@Serializable
data class MainTagRequest(val categoryCode: String? = null, val type: Int? = null, val keyword: String? = null, val filterCode: Boolean? = false, val pageNum: Int = 1, val pageSize: Int = 100)