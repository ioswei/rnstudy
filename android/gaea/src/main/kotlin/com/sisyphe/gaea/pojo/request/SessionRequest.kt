package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

@Serializable
class SessionRequest(var csStaffName: String? = "", var sessionId: String? = "")