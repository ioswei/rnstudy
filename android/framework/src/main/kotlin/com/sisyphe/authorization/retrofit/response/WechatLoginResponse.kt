package com.sisyphe.authorization.retrofit.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
class WechatLoginResponse(var data: String = "") : SuperResponse()