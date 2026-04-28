package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.data.Type
import com.sisyphe.mobile.activity.ai.view.AiExceptionCompose
import com.sisyphe.mobile.activity.ai.view.AiInterruptAnswerCompose
import com.sisyphe.mobile.activity.ai.view.AiMessageItemLoading
import com.sisyphe.mobile.activity.ai.view.AiMessageItemLogin


/**
 * 单个消息父容器
 * view
 * 里面主要包含NEW_VERSION 和 FUNCTION
 * 其他的均已废弃
 */
@Composable
fun AiMessageItem(
    aiMessageDataItem: AiMessageData,
) {

    AiMessageItemHead(aiMessageDataItem) {
        AiMessageItemLoading(aiMessageDataItem) {
            val messageType = aiMessageDataItem.messageType
            Box {
                when (messageType) {
                    Type.AI -> {
                        AiChatCompose(aiMessageDataItem)
                    }

                    Type.FUNCTION -> {
                        AiMessageItemFunction(aiMessageDataItem)
                    }

                    Type.SEARCH_AUTHOR -> {
                        AiMessageItemRecommendBook(aiMessageDataItem)
                    }

                    Type.SEARCH_BOOK -> {
                        AiMessageItemSearchBook(aiMessageDataItem)
                    }

                    Type.RECOMMENDED_BOOK -> {
                        AiMessageItemRecommendBook(aiMessageDataItem)
                    }

                    Type.INDOOR_SEARCH -> {
                        AiMessageItemIndoorSearch(aiMessageDataItem)
                    }

                    Type.STORE_INVENTORY -> {
                        AiMessageItemStoreInventory(aiMessageDataItem)
                    }

                    Type.LOGIN -> {
                        AiMessageItemLogin()
                    }

                    Type.EXCEPTION -> {
                        AiExceptionCompose(aiMessageDataItem)
                    }

                    Type.INTERRUPT_ANSWER -> {
                        AiInterruptAnswerCompose()
                    }

                    Type.NEW_VERSION -> {
                        AiMessageNewCompose(aiMessageDataItem)
                    }
                }
            }
        }
    }
}

/**
 * head
 */
@Composable
fun AiMessageItemHead(aiMessageDataItem: AiMessageData, content: @Composable () -> Unit) {
    Box(
        contentAlignment = if (aiMessageDataItem.isGpt) {
            Alignment.TopStart
        } else {
            Alignment.TopEnd
        },
        modifier = Modifier
            .fillMaxWidth()
    ) {
        content.invoke()
    }
}










