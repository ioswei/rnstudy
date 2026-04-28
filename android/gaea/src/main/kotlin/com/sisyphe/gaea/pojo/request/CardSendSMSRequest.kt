package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 储值卡发送短信
 */
@Serializable
data class CardSendSMSRequest(
    val businessType: String = "",
    val phone: String = "",
    val phoneAreaCode: String = "",
)

