package com.sisyphe.order.widget.pojo

import kotlinx.serialization.Serializable

@Serializable
data class PaySDKEntity(
    var `package`: String = "",
    var appid: String = "",
    var sign: String = "",
    var partnerid: String = "",
    var prepayid: String = "",
    var noncestr: String = "",
    var timestamp: String = "",
    var signStr: String = "",
    /***********易宝支付字段************/
    /**
     * 跳转小程序的路径
     */
    var miniProgramPath: String = "",
    /**
     * 小程序原始id
     */
    var miniProgramOrgId: String = "",
    /**
     * 小程序appld
     */
    var appId: String = "",
    /**
     * 预支付标识信息
     */
    var prePayTn: String = "",
)