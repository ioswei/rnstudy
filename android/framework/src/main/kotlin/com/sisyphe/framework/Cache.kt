package com.sisyphe.framework

import com.sisyphe.authorization.response.UserInfoResponse
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import kotlin.properties.Delegates

object Cache {

    var userInfo: UserInfoResponse? by Delegates.observable(
        Poseidon.getObject(CommonConstant.SpKey.USER_INFO, UserInfoResponse::class.java) ?: UserInfoResponse()
    ) { _, old, new ->
        if (null == new) {
            Poseidon.putString(CommonConstant.SpKey.USER_INFO, null)
        }
        if (old != new && null != new) {
            Poseidon.putObject(CommonConstant.SpKey.USER_INFO, new)
        }
    }
}