package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.CultureActivityEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * 查询文化活动频道页
 */
@Serializable
data class CityCultureActivityListResponse(var data: PageEntity<CultureActivityEntity> = PageEntity()) : SuperResponse()