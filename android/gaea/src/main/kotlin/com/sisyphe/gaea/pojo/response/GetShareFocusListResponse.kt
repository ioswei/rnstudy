package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.UserEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 我的关注列表
 */
@Serializable
data class GetShareFocusListResponse(var data: MutableList<UserEntity>? = null) : SuperResponse()