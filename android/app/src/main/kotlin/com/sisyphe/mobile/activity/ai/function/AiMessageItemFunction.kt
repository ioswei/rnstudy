package com.sisyphe.mobile.activity.ai.function


import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.data.FunctionType


/**
 * 聊天单个消息
 * 外层是个colum
 */
@Composable
fun AiMessageItemFunction(
    aiMessageDataItem: AiMessageData,
) {

    val function = remember { aiMessageDataItem.function }
    function?.let {

        when (it.isType) {
            FunctionType.MEMBERSHIP_CODE -> {
                AiMembershipCode(aiMessageDataItem)
            }

            FunctionType.INTEGRAL -> {
                AiIntegralCompose(aiMessageDataItem)
            }

            FunctionType.ORDER -> {
                AiMessageItemOrder(aiMessageDataItem = aiMessageDataItem)
            }

            FunctionType.CARD_BAG -> {
                AiCardBagCompose(aiMessageDataItem)
            }

            FunctionType.COUPON -> {
                AiCouponCompose(aiMessageDataItem)
            }
        }

    }


}








