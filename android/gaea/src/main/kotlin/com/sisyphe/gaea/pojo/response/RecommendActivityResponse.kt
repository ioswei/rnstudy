package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.CultureActivityEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 查询精选推荐的文化活动
 */
@Serializable
data class RecommendActivityResponse(var data: MutableList<CultureActivityEntity> = mutableListOf()) : SuperResponse()