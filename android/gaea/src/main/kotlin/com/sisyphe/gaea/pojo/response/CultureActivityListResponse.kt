package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.CultureActivityEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * 获取我的活动列表
 */
@Serializable
data class CultureActivityListResponse(var data: PageEntity<CultureActivityEntity> = PageEntity()) : SuperResponse()