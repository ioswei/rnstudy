package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.design.lego_design_color_line_gray_2
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductRequest
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductRequest.SearchKeyEntity
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.view.AiMessageItemRecommendBookCompose
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel

/**
 * 图书推荐
 */
@Composable
fun AiMessageItemRecommendBook(
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel(),
) {

    aiMessageViewModel.searchByKeysForAiTag.observeAsState()

    val aiSearchByKeysItem = remember {
        aiMessageDataItem.aiSearchByKeysItem
    }

    /**
     * 当前消息流
     */
    val gtpMessage = remember { aiMessageDataItem.message }

    /**
     * 通过gpt得到当前的书名
     */
    val bookList = remember {
        mutableListOf<String>()
    }

    //消息是否回答完成
    val gptMessageIsDone = remember { aiMessageViewModel.gptMessageIsDone }

    val isShowBackGround = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .background(
                color = Color.White,
                shape = RoundedCornerShape(
                    topStart = 0.dp,
                    topEnd = 8.dp,
                    bottomStart = 8.dp,
                    bottomEnd = 8.dp
                )
            )
            .border(
                width = if (aiMessageDataItem.isGpt) {
                    1.dp
                } else {
                    0.dp
                },
                shape = RoundedCornerShape(
                    topStart = 0.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp
                ), color = lego_design_color_line_gray_2
            )
    ) {

        AiChatCompose(aiMessageDataItem, isShowBackGround = isShowBackGround.value)

        HorizontalDivider(
            color = lego_design_color_line_gray_2,
            thickness = .5.dp
        )

        //显示推荐的书籍
        if ((aiSearchByKeysItem.value.searchResult.isNotEmpty() && aiSearchByKeysItem.value.searchResult.size > 0) ||
            (aiSearchByKeysItem.value.recommendResult.isNotEmpty() && aiSearchByKeysItem.value.recommendResult.size > 0)
        ) {
            Column(
                modifier = Modifier
                    .padding(top = 12.dp)
            ) {
                //能查询出来书
                if (aiSearchByKeysItem.value.searchResult.isNotEmpty() && aiSearchByKeysItem.value.searchResult.size > 0) {
                    aiSearchByKeysItem.value.searchResult.forEachIndexed { index, item ->
                        AiMessageItemRecommendBookCompose(
                            goodsInfo = item.productInfo!!,
                            productStationStockInfoEntity = item.productStationStockInfo,
                            index = index // 将索引传递给组件
                        )
                    }

                } else if (aiSearchByKeysItem.value.recommendResult.isNotEmpty() && aiSearchByKeysItem.value.recommendResult.size > 0) {
                    aiSearchByKeysItem.value.searchResult.forEachIndexed { index, item ->
                        AiMessageItemRecommendBookCompose(
                            goodsInfo = item.productInfo!!,
                            productStationStockInfoEntity = item.productStationStockInfo,
                            index = index
                        )
                    }
                }
            }
        }

        /**
         * 请求图书消息
         */
        LaunchedEffect(gptMessageIsDone.value) {

            if (gptMessageIsDone.value) {

                //数据切割 通过---来实现,把gtpMessage碎片通过 ---组装成messageList集合
                val messageList = gtpMessage.value.split("---")
                messageList.forEachIndexed { index, _ ->
                    val bookNames = extractBookNames(messageList[index])
                    bookNames.forEach {
                        if (it.isNotEmpty()) {
                            val name = it.replace(Regex("[()]"), "")
                            bookList.add(name)
                        }
                    }
                }

                if (bookList.size <= 0) {
                    return@LaunchedEffect
                }

                if (aiMessageDataItem.aiSearchByKeysItem.value.searchResult.size == 0 &&
                    aiMessageDataItem.aiSearchByKeysItem.value.recommendResult.size == 0
                    && !aiMessageDataItem.aiSearchByKeysItem.value.isRequestData.value
                ) {
                    val requestBookList = bookList.take(5)
                    val aiSearchKeys: ArrayList<SearchKeyEntity> = arrayListOf()
                    requestBookList.forEach { aiSearchKeys.add(SearchKeyEntity(bookName = it)) }
                    aiMessageViewModel.searchByKeysForAiForCompose(
                        aiMessageDataItem.itemIndex.toString(),
                        AiSearchProductRequest(
                            stationCode = aiIntentViewModel.storeList.find { it.isSelected }?.stationCode
                                ?: "",
                            gLatitude = aiIntentViewModel.aiLocationCity.value?.latitude ?: 0.0,
                            gLongitude = aiIntentViewModel.aiLocationCity.value?.longitude ?: 0.0,
                            provinceAddressName = aiIntentViewModel.aiLocationCity.value?.provinceName
                                ?: "",
                            cityAddressName = aiIntentViewModel.aiLocationCity.value?.cityName
                                ?: "",
                            searchKeys = aiSearchKeys,
                            subject = "图书推荐"
                        )
                    )
                    aiMessageDataItem.aiSearchByKeysItem.value.isRequestData.value = true
                }
            }
        }
    }
}

/**
 * 通过正则表达式得到《》此符号书名的第一个
 */
fun extractBookNames(input: String): List<String> {
    val regex = "《(.*?)》".toRegex()
    return regex.findAll(input).map { it.groups[1]?.value ?: "" }.filter { it.isNotEmpty() }
        .distinct().toList()
}
