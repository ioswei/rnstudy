package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 亲情卡操作记录
 */
@Serializable
data class FamilyCardOperationLogResponse(var data: MutableList<CardLogBean> = mutableListOf()) : SuperResponse()