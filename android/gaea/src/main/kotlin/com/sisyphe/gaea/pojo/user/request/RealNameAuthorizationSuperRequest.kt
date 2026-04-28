package com.sisyphe.gaea.pojo.user.request

import kotlinx.serialization.Serializable

@Serializable
open class RealNameAuthorizationSuperRequest(
    var terminal: String = "APP",
    var xxfAppId: String = "101",
    var xxfAppRegisterOriginId: String = "1000",
)