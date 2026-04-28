package com.sisyphe.user.event

import com.sisyphe.gaea.entity.StoredValueCardEntity

/**
 * 卡包数据传递
 */
data class CardPackagesDataTransmitEvent(var cardBeansKeyValue: MutableMap<String, MutableList<StoredValueCardEntity>?>, var certificateCode: String? = "")