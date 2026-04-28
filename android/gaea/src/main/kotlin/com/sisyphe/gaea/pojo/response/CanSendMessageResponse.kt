package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 *Created by chm
 *on 2021/2/4
 */
@Serializable
class CanSendMessageResponse(val data: Boolean? = true) : SuperResponse()