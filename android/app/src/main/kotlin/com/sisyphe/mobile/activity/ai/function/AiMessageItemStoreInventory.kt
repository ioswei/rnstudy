package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_05_500
import com.sisyphe.ai.component.AiIndoorSearchProductComponent
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductRequest
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse
import com.sisyphe.gaea.pojo.response.NearByShopResponse.NearByShopInfo
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import com.sisyphe.mobile.commodity.CommodityMaterialStoreDialogComponent
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.toolkit.limit

/**
 * 门店库存
 */
@Composable
fun AiMessageItemStoreInventory(
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel(),
) {
    val bookList = aiMessageDataItem.intentData.books
    val authorList = aiMessageDataItem.intentData.authors
    val provinceName = aiMessageDataItem.intentData.province
    val cityName = aiMessageDataItem.intentData.city

    if (bookList.isNotEmpty()) {
        aiMessageViewModel.searchProductListTag.observeAsState()

        val aiSearchProductEntity by remember { aiMessageDataItem.aiSearchProductEntity }
        val recommendProductList = remember { aiMessageDataItem.aiSearchProductRecommendEntityList }

        val productInfo = aiSearchProductEntity?.productInfo
        val stationList = aiSearchProductEntity?.productStationStockInfo?.stationInfoList

        val dataLoadingState by remember { aiMessageDataItem.dataIsInLoading }

        if (null != productInfo && true == stationList?.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = lego_design_color_line_gray_2,
                        shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                    )
                    .padding(horizontal = lego_design_spacing_m)
                    .padding(top = lego_design_spacing_m)
            ) {
                /* 商品信息 */
                AiIndoorSearchProductComponent(
                    productInfo = productInfo,
//                    isFromInventory = true,
                    stationCode = aiIntentViewModel.storeList.find { it.isSelected }?.stationCode ?: "",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = lego_design_spacing_xs),
                    aiMessageDataItem = aiMessageDataItem
                )

                if (stationList.any { AiSearchProductResponse.AiSearchProductEntity.StationInfoEntity.StockType.ONLINE_STATION != it.stockType }) {
                    val commodityMaterialViewModel: CommodityMaterialViewModel = viewModel()

                    commodityMaterialViewModel.syncSpuCode(aiSearchProductEntity!!.productInfo?.spuCode ?: "")
                    commodityMaterialViewModel.syncSpuType(aiSearchProductEntity!!.productInfo?.spuType ?: 0)
//                    commodityMaterialViewModel.syncLatAndLng(latitude = locationCity?.latitude ?: 0.0, longitude = locationCity?.longitude ?: 0.0)

                    AiIndoorSearchStoreListComponent(
                        spuCode = aiSearchProductEntity!!.productInfo?.spuCode ?: "",
                        spuType = aiSearchProductEntity!!.productInfo?.spuType ?: 0,
                        provinceName = provinceName,
                        cityName = cityName,
                        storeListBySpuCode = stationList.filter { AiSearchProductResponse.AiSearchProductEntity.StationInfoEntity.StockType.ONLINE_STATION != it.stockType }
                            .map { it.stationInfo },
                        commodityMaterialViewModel = commodityMaterialViewModel
                    )
                }
            }
        } else {
            if (recommendProductList.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .background(
                            color = Color.White,
                            shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = lego_design_color_line_gray_2,
                            shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                        )
                        .padding(lego_design_spacing_m)
                ) {
                    LegoText(
                        text = "这本书暂时无库存呢，看看与它相似的好书吧",
                        attribute = lego_design_title_05_500.copy(fontWeight = FontWeight(600)),
                        color = lego_design_color_text_icon_black_3,
                        modifier = Modifier
                    )

                    recommendProductList.forEach { aiSearchProductRecommendEntity ->
                        val storeList = aiSearchProductRecommendEntity.productStationStockInfo?.stationInfoList ?: arrayListOf()
                        val goodsInfo = aiSearchProductRecommendEntity.productInfo
                        if (null != goodsInfo) {
                            AiIndoorSearchProductComponent(
                                productInfo = goodsInfo,
                                emptyStock = storeList.isEmpty(),
                                showLocation = true,
//                                isFromInventory = true,
                                stationCode = aiSearchProductRecommendEntity.productStationStockInfo?.stationInfoList?.getOrNull(0)?.stationInfo?.stationCode
                                    ?: "",
                                modifier = Modifier
                                    .fillMaxWidth(),
                                aiMessageDataItem = aiMessageDataItem
                            )
                        }
                    }
                }
            } else {
                if (!dataLoadingState) {
                    LegoText(
                        text = "暂无该书，看看与它相似的书吧",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_2,
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .background(
                                color = Color.White,
                                shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = lego_design_color_line_gray_2,
                                shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                            )
                            .padding(horizontal = lego_design_spacing_s, vertical = lego_design_spacing_xs)
                    )
                }
            }
        }

        LaunchedEffect(Unit) {
            if (null == aiMessageDataItem.aiSearchProductEntity.value && aiMessageDataItem.aiSearchProductRecommendEntityList.isEmpty()) {
                val bookName = bookList[0]
                val authorName = if (authorList.isNotEmpty()) {
                    authorList[0]
                } else {
                    ""
                }

                val cityInfo = if (provinceName.isNotEmpty() || cityName.isNotEmpty()) {
                    provinceName to cityName
                } else {
                    (aiIntentViewModel.aiLocationCity.value?.provinceName
                        ?: "") to (aiIntentViewModel.aiLocationCity.value?.cityName ?: "")
                }
                aiMessageViewModel.searchProductListForCompose(
                    tracker = aiMessageDataItem.itemIndex.toString(),
                    AiSearchProductRequest(
                        gLatitude = aiIntentViewModel.aiLocationCity.value?.latitude ?: 0.0,
                        gLongitude = aiIntentViewModel.aiLocationCity.value?.longitude ?: 0.0,
                        provinceAddressName = cityInfo.first,
                        cityAddressName = cityInfo.second,
                        subject = "门店库存",
                        searchKeys = arrayListOf(
                            AiSearchProductRequest.SearchKeyEntity(
                                authorName = authorName,
                                bookName = bookName
                            )
                        )
                    )
                )
            }
        }
    }
}

/**
 * 该商品所在门店库存
 */
@Composable
fun AiIndoorSearchStoreListComponent(
    spuCode: String,
    spuType: Int,
    provinceName: String,
    cityName: String,
    storeListBySpuCode: List<NearByShopInfo>,
    commodityMaterialViewModel: CommodityMaterialViewModel,
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {
    val count = storeListBySpuCode.size
    if (0 < count) {
        Column {
            LegoText(
                text = "共${count}家门店有货",
                attribute = lego_design_title_05_500,
                color = lego_design_color_text_icon_black_1
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
                modifier = Modifier
                    .padding(top = lego_design_spacing_xs, bottom = lego_design_spacing_s)
            ) {
                storeListBySpuCode.limit(3u).forEach {
                    CommodityMaterialStoreDialogComponent(
                        storeEntity = it,
                        commodityMaterialViewModel = commodityMaterialViewModel,
                        modifier = Modifier
                            .border(width = 1.dp, color = lego_design_color_line_gray_2, shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = lego_design_spacing_s)
                            .padding(top = lego_design_spacing_s, bottom = lego_design_spacing_s)
                    )
                }
            }

            if (3 < count) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(bottom = lego_design_spacing_s)
                        .clickable {
                            aiIntentViewModel.insertTargetProductSpuCode(spuCode)
                            aiIntentViewModel.updateOtherStoreList(storeListBySpuCode)
                            commodityMaterialViewModel.syncSpuType(spuType)
                            commodityMaterialViewModel.syncSpuCode(spuCode)
                            if (provinceName.isNotEmpty() || cityName.isNotEmpty()) {
                                commodityMaterialViewModel.syncCityInfo(provinceName, cityName)
                            } else {
                                commodityMaterialViewModel.syncCityInfo(
                                    aiIntentViewModel.aiLocationCity.value?.provinceName ?: "",
                                    aiIntentViewModel.aiLocationCity.value?.cityName ?: ""
                                )
                            }
                            aiIntentViewModel.showOtherStoreListDialog()
                        }
                ) {
                    LegoText(
                        text = "更多门店",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_3,
                    )

                    Icon(
                        imageVector = Lego.Default.ChevronDown(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_3,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}