package com.sisyphe.gaea.pojo.valuecard.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.valuecard.bean.StoredValueCardBindingEntity
import kotlinx.serialization.Serializable

/**
 * 弱密码校验
 */
@Serializable
data class MoneyCardBadPasswordCardResponse(var data: StoredValueCardBindingEntity? = null) : SuperResponse()
