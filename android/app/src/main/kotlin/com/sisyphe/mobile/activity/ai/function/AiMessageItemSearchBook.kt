package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_05_500
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductRequest
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductRequest.SearchKeyEntity
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.view.AiMessageItemSearchBookCompose
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 搜索图书
 * 搜索图书和推荐图书区别就是，搜索图书显示的是intent返回的值 ，而推荐图书是数据流里面获取的值
 * item 显示的图书风格不一致
 */
@Composable
fun AiMessageItemSearchBook(
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel(),
    commodityMaterialViewModel: CommodityMaterialViewModel = viewModel()
) {

    aiMessageViewModel.searchByKeysForAiTag.observeAsState()

    val aiSearchByKeysItem = remember {
        aiMessageDataItem.aiSearchByKeysItem
    }

    /**
     * 通过gpt得到当前的书名
     */
    val bookList = remember {
        mutableListOf("")
    }

    /**
     * 消息是否回答完成
     */
    val gptMessageIsDone = remember { aiMessageViewModel.gptMessageIsDone }

    val books = aiMessageDataItem.intentData.books
    if (books.isNotEmpty()) {
        bookList.clear()
        bookList.add(books[0])
    }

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

        if ((aiSearchByKeysItem.value.searchResult.isNotEmpty() && aiSearchByKeysItem.value.searchResult.size > 0) ||
            (aiSearchByKeysItem.value.recommendResult.isNotEmpty() && aiSearchByKeysItem.value.recommendResult.size > 0)
        ) {
            Column(
                modifier = Modifier
                    .padding(
                        top = 12.dp,

                        )
            ) {
                //能查询出来书
                if (aiSearchByKeysItem.value.searchResult.isNotEmpty() && aiSearchByKeysItem.value.searchResult.size > 0) {
                    val infoList =
                        aiSearchByKeysItem.value.searchResult[0].productStationStockInfo?.stationInfoList
                    for (item in aiSearchByKeysItem.value.searchResult) {
                        AiMessageItemSearchBookCompose(
                            goodsInfo = item.productInfo!!,
                            productStationStockInfoEntity = item.productStationStockInfo
                        )
                    }

                    val goodsInfo = aiSearchByKeysItem.value.searchResult[0].productInfo

                    if (true == infoList?.isNotEmpty()) {
                        val storeInfo = infoList[0]
                        if (storeInfo.stockType != AiSearchProductResponse.AiSearchProductEntity.StationInfoEntity.StockType.ONLINE_STATION) {
                            Box(
                                modifier = Modifier
                                    .padding(
                                        start = lego_design_spacing_m,
                                        end = lego_design_spacing_m,
                                        bottom = lego_design_spacing_m
                                    )
                            ) {
                                AiIndoorSearchStoreLocationComponent(
                                    spuType = goodsInfo!!.spuType,
                                    spuCode = goodsInfo.spuCode?:"",
                                    stationInfoEntity = storeInfo,
                                    commodityMaterialViewModel = commodityMaterialViewModel
                                )
                            }
                        }
                    }


                } else {

                    LegoText(
                        text = "暂无该书，看看与它相似的书吧",
                        attribute = lego_design_title_05_500,
                        color = lego_design_color_text_icon_black_3,
                        modifier = Modifier.padding(
                            start = lego_design_spacing_m,
                            bottom = lego_design_spacing_xs
                        )
                    )


                    //查询推荐
                    if (aiSearchByKeysItem.value.recommendResult.isNotEmpty() && aiSearchByKeysItem.value.recommendResult.size > 0) {
                        for (item in aiSearchByKeysItem.value.recommendResult) {
                            AiMessageItemSearchBookCompose(
                                goodsInfo = item.productInfo!!,
                                productStationStockInfoEntity = item.productStationStockInfo
                            )
                        }
                    }
                }
            }
        }
    }


    /**
     * 消息是否回答完成
     */
    LaunchedEffect(gptMessageIsDone.value) {
        snapshotFlow { gptMessageIsDone.value }.distinctUntilChanged().collect {
            if (gptMessageIsDone.value && bookList.size > 0 && !aiMessageDataItem.aiSearchByKeysItem.value.isRequestData.value) {
                aiMessageDataItem.aiSearchByKeysItem.value.isRequestData.value = true
                if (aiMessageDataItem.aiSearchByKeysItem.value.searchResult.size == 0 && aiMessageDataItem.aiSearchByKeysItem.value.recommendResult.size == 0) {
                    val aiSearchKeys: ArrayList<SearchKeyEntity> = arrayListOf()
                    bookList.forEach { aiSearchKeys.add(SearchKeyEntity(bookName = it)) }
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
                            subject = "搜索图书"
                        )
                    )
                }
            }
        }
    }
}

