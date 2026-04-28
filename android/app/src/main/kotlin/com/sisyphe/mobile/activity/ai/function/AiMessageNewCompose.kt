package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.ai.component.AiIndoorSearchProductComponent
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity.GoodsInfoEntity
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity.StationInfoEntity
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity.StationInfoEntity.ProductStationLocation
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity.StationInfoEntity.StockType
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel

/**
 * 新版图书，现在除了卡片全部走此compose
 */
@Composable
fun AiMessageNewCompose(
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel(),
) {
    val commodityMaterialViewModel: CommodityMaterialViewModel = viewModel()

//    val isThought = aiMessageDataItem.lastIsThought.value != 2 || aiMessageDataItem.message.value.isBlank()

    val isThought = remember(aiMessageDataItem.lastIsThought.value, aiMessageDataItem.message.value) {
        aiMessageDataItem.lastIsThought.value != 2 || aiMessageDataItem.message.value.isBlank()
    }

    val cardId = remember {
        aiMessageDataItem.cardID
    }

    Column(
        modifier = if (!isThought) {
            Modifier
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
        } else {
            Modifier
        }

    ) {

        AiChatCompose(aiMessageDataItem, isShowBackGround = isThought)

        HorizontalDivider(
            color = lego_design_color_line_gray_2,
            thickness = .5.dp
        )

        if (cardId.value.isNotBlank()) {

            when (cardId.value) {
                //站点信息  （类似搜索图书）
                "50001" -> {
                    //头部数据
                    val stationCode = aiMessageDataItem.currentStation.value.stationInfo?.stationCode
                    Box(modifier = Modifier.padding(lego_design_spacing_m)) {
                        AiIndoorSearchProductComponent(
                            productInfo = aiMessageDataItem.goodsInfo.value,
                            cardId = "50001",
                            emptyStock = false,
                            stationCode = stationCode ?: "",
                            inventoryType = 0,
                            aiMessageDataItem = aiMessageDataItem
                        )
                    }

                    val nearByShopInfoList: ArrayList<NearByShopResponse.NearByShopInfo> = arrayListOf()
                    val otherStation = aiMessageDataItem.otherStation
                    otherStation.forEach {
                        nearByShopInfoList.add(it.stationInfo ?: NearByShopResponse.NearByShopInfo())
                    }

                    val stationInfoEntity = StationInfoEntity()
                    val stationInfo = aiMessageDataItem.currentStation.value.stationInfo ?: NearByShopResponse.NearByShopInfo()
                    stationInfoEntity.stationInfo = stationInfo
                    stationInfoEntity.stockType = StockType.CURRENT_STATION
                    val stationLocation = aiMessageDataItem.currentStation.value.goodsStationLocation ?: ProductStationLocation()
                    stationInfoEntity.productStationLocation = stationLocation

                    Box(
                        modifier = Modifier.padding(
                            start = lego_design_spacing_m,
                            end = lego_design_spacing_m,
                            bottom = lego_design_spacing_m
                        )
                    ) {
                        val goodInfo = aiMessageDataItem.goodsInfo
                        AiIndoorSearchStoreLocationComponent(
                            spuType = goodInfo.value.spuType,
                            spuCode = goodInfo.value.spuCode ?: "",
                            stationInfoEntity = stationInfoEntity,
                            storeListBySpuCode = nearByShopInfoList,
                            commodityMaterialViewModel = commodityMaterialViewModel,
                        )
                    }

                }

                //共几家门店有货
                "50002" -> {
                    //头部数据
                    val stationCode = aiMessageDataItem.currentStation.value.stationInfo?.stationCode
                    Box(modifier = Modifier.padding(lego_design_spacing_m)) {
                        AiIndoorSearchProductComponent(
                            productInfo = aiMessageDataItem.goodsInfo.value,
                            cardId = "50002",
                            emptyStock = false,
                            stationCode = stationCode ?: "",
                            inventoryType = 0,
                            aiMessageDataItem = aiMessageDataItem
                        )
                    }

                    //门店列表数据
                    val goodInfo = aiMessageDataItem.goodsInfo
                    val nearByShopInfoList: ArrayList<NearByShopResponse.NearByShopInfo> = arrayListOf()
                    val otherStation = aiMessageDataItem.otherStation
                    otherStation.forEach {
                        nearByShopInfoList.add(it.stationInfo ?: NearByShopResponse.NearByShopInfo())
                    }
                    Box(
                        modifier = Modifier.padding(
                            start = lego_design_spacing_m,
                            end = lego_design_spacing_m,
                        )
                    ) {
                        AiIndoorSearchStoreListComponent(
                            spuCode = goodInfo.value.spuCode ?: "",
                            spuType = goodInfo.value.spuType,
                            provinceName = aiMessageViewModel.aiLocationCity.value?.provinceName ?: "",
                            cityName = aiMessageViewModel.aiLocationCity.value?.cityName ?: "",
                            storeListBySpuCode = nearByShopInfoList,
                            commodityMaterialViewModel = commodityMaterialViewModel
                        )
                    }
                }

                //门店找书 -线上有货
                "50003" -> {

                    Box(
                        modifier = Modifier.padding(
                            start = lego_design_spacing_m,
                            end = lego_design_spacing_m,
                            top = 12.dp,
                            bottom = 12.dp
                        )
                    ) {

                        val stationCode = aiMessageDataItem.currentStation.value.stationInfo?.stationCode
                        AiIndoorSearchProductComponent(
                            productInfo = aiMessageDataItem.goodsInfo.value,
                            cardId = "50003",
                            stationCode = stationCode ?: "",
                            inventoryType = 1,
                            aiMessageDataItem = aiMessageDataItem
                        )
                    }
                }

                //门店找书 -暂无现货
                "50004" -> {

                    Box(
                        modifier = Modifier.padding(
                            start = lego_design_spacing_m,
                            end = lego_design_spacing_m,
                            top = 12.dp,
                            bottom = lego_design_spacing_m
                        )
                    ) {

                        val stationCode = aiMessageDataItem.currentStation.value.stationInfo?.stationCode
                        Box {
                            AiIndoorSearchProductComponent(
                                productInfo = aiMessageDataItem.goodsInfo.value,
                                cardId = "50004",
                                emptyStock = true,
                                stationCode = stationCode ?: "",
                                inventoryType = 0,
                                aiMessageDataItem = aiMessageDataItem
                            )
                        }
                    }
                }


                //推荐书  看看与它相似的好书/商品吧
                "50005" -> {
                    val cardList = aiMessageDataItem.cardList
                    val cardListTopMessage = aiMessageDataItem.cardListTopMessage
                    if (cardListTopMessage.isNotBlank()) {
                        LegoText(
                            text = cardListTopMessage,
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_2,
                            modifier = Modifier
                                .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs)
                        )
                    }


                    cardList.forEach {
                        val cardID = it.cardID
                        Box(
                            modifier = Modifier.padding(
                                start = lego_design_spacing_m,
                                end = lego_design_spacing_m,
                                top = lego_design_spacing_m
                            )
                        ) {
                            if (cardID.isNotBlank()) {
                                when (cardID) {
                                    //本店有货
                                    "5000550001" -> {
                                        val stationCode = it.info?.currentStation?.stationInfo?.stationCode
                                        AiIndoorSearchProductComponent(
                                            productInfo = it.info?.goodsInfo ?: GoodsInfoEntity(),
                                            cardId = "5000550001",
                                            stationCode = stationCode ?: "",
                                            inventoryType = 3,
                                            aiMessageDataItem = aiMessageDataItem
                                        )

                                    }

                                    //本店无货
                                    "5000550002" -> {
                                        //门店列表数据
                                        val nearByShopInfoList: ArrayList<NearByShopResponse.NearByShopInfo> = arrayListOf()
                                        val otherStation = it.info?.otherStation
                                        otherStation?.forEach { item ->
                                            nearByShopInfoList.add(item.stationInfo ?: NearByShopResponse.NearByShopInfo())
                                        }

                                        val stationCode = it.info?.currentStation?.stationInfo?.stationCode
                                        AiIndoorSearchProductComponent(
                                            productInfo = it.info?.goodsInfo ?: GoodsInfoEntity(),
                                            cardId = "5000550002",
                                            stationCode = stationCode ?: "",
                                            inventoryType = 2,
                                            storeListBySpuCode = nearByShopInfoList,
                                            aiMessageDataItem = aiMessageDataItem
                                        )
                                    }

                                    //线上有货
                                    "5000550003" -> {
                                        val stationCode = it.info?.currentStation?.stationInfo?.stationCode
                                        AiIndoorSearchProductComponent(
                                            productInfo = it.info?.goodsInfo ?: GoodsInfoEntity(),
                                            cardId = "5000550003",
                                            stationCode = stationCode ?: "",
                                            inventoryType = 1,
                                            aiMessageDataItem = aiMessageDataItem
                                        )
                                    }

                                    //暂无现货
                                    "5000550004" -> {
                                        val stationCode = it.info?.currentStation?.stationInfo?.stationCode
                                        AiIndoorSearchProductComponent(
                                            productInfo = it.info?.goodsInfo ?: GoodsInfoEntity(),
                                            cardId = "5000550004",
                                            emptyStock = true,
                                            stationCode = stationCode ?: "",
                                            aiMessageDataItem = aiMessageDataItem
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(lego_design_spacing_m))
                }
            }
        }
    }
}


