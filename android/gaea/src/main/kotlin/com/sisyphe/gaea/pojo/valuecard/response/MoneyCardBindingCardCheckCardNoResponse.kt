package com.sisyphe.gaea.pojo.valuecard.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.valuecard.bean.StoredValueCardCheckCardNoEntity
import kotlinx.serialization.Serializable

/**
 * 储值卡、礼品卡验证
 */
@Serializable
data class MoneyCardBindingCardCheckCardNoResponse(var data: StoredValueCardCheckCardNoEntity? = null) : SuperResponse()
