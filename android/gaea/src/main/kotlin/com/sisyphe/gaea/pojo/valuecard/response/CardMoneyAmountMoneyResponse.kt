package com.sisyphe.gaea.pojo.valuecard.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class CardMoneyAmountMoneyResponse(var data: CardMoneyAmountMoney = CardMoneyAmountMoney()) : SuperResponse() {

    @Serializable
    data class CardMoneyAmountMoney(
        var totalBalance: Double = 0.0
    )
}