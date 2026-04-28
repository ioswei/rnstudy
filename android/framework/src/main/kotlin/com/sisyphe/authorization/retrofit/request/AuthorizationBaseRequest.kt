package com.sisyphe.authorization.retrofit.request

import com.sisyphe.authorization.Authorization
import kotlinx.serialization.Serializable

@Serializable
open class AuthorizationBaseRequest(
    var xxfAppId: String = Authorization.appId,
    var xxfAppRegisterOriginId: String = Authorization.channelId,
    var stationCode: String = "CSNA00",
    var stationName: String = "线上商城_书店",
)