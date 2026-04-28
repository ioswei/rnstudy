package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gaea.viewModel.SearchViewModel
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel

/**
 * 搜索作者
 * 后续可能会增加，暂时保留
 */
@Composable
fun AiMessageItemSearchAuthor(
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    mSearchViewModel: SearchViewModel = viewModel()
) {
    Column {
        AiChatCompose(aiMessageDataItem)
    }

}