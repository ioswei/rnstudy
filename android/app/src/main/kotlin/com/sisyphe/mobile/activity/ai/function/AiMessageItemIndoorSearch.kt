package com.sisyphe.mobile.activity.ai.function

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.basic.shiftShadow
import com.lego.design.Lego
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_background_gray_2
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.sisyphe.ai.component.AiIndoorSearchProductComponent
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductRequest
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity.StationInfoEntity
import com.sisyphe.gaea.pojo.response.NearByShopResponse.NearByShopInfo
import com.sisyphe.mobile.activity.ai.data.AiMessageData
import com.sisyphe.mobile.activity.ai.viewModel.AiIntentViewModel
import com.sisyphe.mobile.activity.ai.viewModel.AiMessageViewModel
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import java.util.Locale

/**
 * 门店找书
 */
@Composable
fun AiMessageItemIndoorSearch(
    aiMessageDataItem: AiMessageData,
    aiMessageViewModel: AiMessageViewModel = viewModel(),
    aiIntentViewModel: AiIntentViewModel = viewModel(),
) {
    val bookList = aiMessageDataItem.intentData.books
    val authorList = aiMessageDataItem.intentData.authors
    val provinceName = aiMessageDataItem.intentData.province
    val cityName = aiMessageDataItem.intentData.city

    if (bookList.isNotEmpty() && bookList[0].isNotEmpty()) {
        aiMessageViewModel.searchProductListTag.observeAsState()

        val aiSearchProductEntity by remember { aiMessageDataItem.aiSearchProductEntity }
        val aiSearchProductRecommendEntityList = remember { aiMessageDataItem.aiSearchProductRecommendEntityList }
        val productInfo = aiSearchProductEntity?.productInfo

        if (null != productInfo) {
            Column(
                modifier = Modifier
                    .background(color = Color.White, shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                    .border(width = 1.dp, color = lego_design_color_line_gray_2, shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            ) {
                val storeList = aiSearchProductEntity!!.productStationStockInfo?.stationInfoList ?: arrayListOf()
                if (storeList.isNotEmpty()) {
                    val storeEntity = storeList[0]
                    if (StationInfoEntity.StockType.ONLINE_STATION == storeEntity.stockType) {
                        LegoText(
                            text = "西西弗线上商城当前有售，点击查看${if (3 == productInfo.spuType) "商品" else "图书"}详情，还有问题可以继续问我",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_2,
                            modifier = Modifier
                                .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs)
                        )
                    } else {
                        val distance = if (0.0 == storeEntity.stationInfo.distance) {
                            "西西弗线上商城当前有售，"
                        } else if (0.0 < storeEntity.stationInfo.distance && storeEntity.stationInfo.distance < 1.0) {
                            String.format(
                                Locale.CHINA,
                                "在距您%dm的%s有%s，",
                                (storeEntity.stationInfo.distance * 1000).toInt(),
                                storeEntity.stationInfo.showName,
                                if (3 == productInfo.spuType) "该商品" else "这本书"
                            )
                        } else {
                            String.format(
                                Locale.CHINA,
                                "在距您%.2fkm的%s有%s，",
                                storeEntity.stationInfo.distance,
                                storeEntity.stationInfo.showName,
                                if (3 == productInfo.spuType) "该商品" else "这本书"
                            )
                        }

                        val displayProps = storeEntity.productStationLocation.displayProps

                        val propLocation = if (displayProps.isNotEmpty()) {
                            String.format(Locale.CHINA, "具体位置在%s，", displayProps[0])
                        } else ""

                        LegoText(
                            text = "${distance}${propLocation}可点击查看门店大图或到店咨询店员，还有问题可以继续问我",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_2,
                            modifier = Modifier
                                .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs)
                        )
                    }
                } else {
                    LegoText(
                        text = "当前${if (3 == productInfo.spuType) "该商品" else "这本书"}暂时无货呢，你可以看看与它相似的商品",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_2,
                        modifier = Modifier
                            .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xs)
                    )
                }

                HorizontalDivider(
                    thickness = .5.dp,
                    color = lego_design_color_line_gray_2,
                )

                Column(
                    modifier = Modifier
                        .padding(horizontal = lego_design_spacing_m)
                        .padding(top = lego_design_spacing_m, bottom = lego_design_spacing_xxs)
                ) {
                    AiIndoorSearchProductComponent(
                        productInfo = productInfo,
                        emptyStock = storeList.isEmpty(),
//                        isFromInventory = false,
                        stationCode = aiIntentViewModel.storeList.find { it.isSelected }?.stationCode ?: "",
                        modifier = Modifier
                            .fillMaxWidth(),
                        aiMessageDataItem = aiMessageDataItem
                    )

                    Box(
                        modifier = Modifier
                            .padding(top = lego_design_spacing_s, bottom = lego_design_spacing_s)
                    ) {
                        val commodityMaterialViewModel: CommodityMaterialViewModel = viewModel()

                        val cityInfo = if (provinceName.isNotEmpty() || cityName.isNotEmpty()) {
                            provinceName to cityName
                        } else {
                            (aiIntentViewModel.aiLocationCity.value?.provinceName ?: "") to (aiIntentViewModel.aiLocationCity.value?.cityName ?: "")
                        }

                        commodityMaterialViewModel.syncSpuCode(aiSearchProductEntity!!.productInfo?.spuCode ?: "")
                        commodityMaterialViewModel.syncLatAndLng(
                            latitude = aiIntentViewModel.aiLocationCity.value?.latitude ?: 0.0,
                            longitude = aiIntentViewModel.aiLocationCity.value?.longitude ?: 0.0
                        )
                        commodityMaterialViewModel.syncCityInfo(province = cityInfo.first, city = cityInfo.second)

                        if (storeList.isNotEmpty()) {
                            val store = storeList[0]
                            if (StationInfoEntity.StockType.ONLINE_STATION != store.stockType) {
                                AiIndoorSearchStoreLocationComponent(
                                    spuType = aiSearchProductEntity!!.productInfo?.spuType ?: 1,
                                    spuCode = aiSearchProductEntity!!.productInfo?.spuCode ?: "",
                                    stationInfoEntity = store,
                                    commodityMaterialViewModel = commodityMaterialViewModel
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .background(color = Color.White, shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                    .border(width = 1.dp, color = lego_design_color_line_gray_2, shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                    .padding(horizontal = lego_design_spacing_m)
                    .padding(top = lego_design_spacing_s, bottom = lego_design_spacing_m)
            ) {
                if (aiSearchProductRecommendEntityList.isNotEmpty()) {
                    LegoText(
                        text = "当前这本书暂时无货呢，你可以看看与它相似的好书",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_2
                    )

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = lego_design_color_line_gray_2,
                        modifier = Modifier.padding(top = lego_design_spacing_xs)
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
                        modifier = Modifier
                            .padding(top = lego_design_spacing_s)
                    ) {
                        aiSearchProductRecommendEntityList.forEach { aiSearchProductRecommendEntity ->
                            val recommendProductInfo = aiSearchProductRecommendEntity.productInfo
                            val storeList = aiSearchProductRecommendEntity.productStationStockInfo?.stationInfoList ?: arrayListOf()
                            if (null != recommendProductInfo) {
                                AiIndoorSearchProductComponent(
                                    productInfo = recommendProductInfo,
                                    emptyStock = storeList.isEmpty(),
//                                    isFromInventory = false,
                                    showLocation = true,
                                    stationCode = aiSearchProductRecommendEntity.productStationStockInfo?.stationInfoList?.getOrNull(0)?.stationInfo?.stationCode ?: "",
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    aiMessageDataItem = aiMessageDataItem
                                )
                            }
                        }
                    }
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
                    (aiIntentViewModel.aiLocationCity.value?.provinceName ?: "") to (aiIntentViewModel.aiLocationCity.value?.cityName ?: "")
                }
                aiMessageViewModel.searchProductListForCompose(
                    tracker = aiMessageDataItem.itemIndex.toString(),
                    AiSearchProductRequest(
                        stationCode = aiIntentViewModel.storeList.find { it.isSelected }?.stationCode ?: "",
                        gLatitude = aiIntentViewModel.aiLocationCity.value?.latitude ?: 0.0,
                        gLongitude = aiIntentViewModel.aiLocationCity.value?.longitude ?: 0.0,
                        provinceAddressName = cityInfo.first,
                        cityAddressName = cityInfo.second,
                        subject = "门店找书",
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
 * 该商品所在门店位置
 */
@Composable
fun AiIndoorSearchStoreLocationComponent(
    spuType: Int,
    spuCode: String,
    stationInfoEntity: StationInfoEntity,
    commodityMaterialViewModel: CommodityMaterialViewModel,
    storeListBySpuCode: List<NearByShopInfo> = arrayListOf(),
    aiIntentViewModel: AiIntentViewModel = viewModel()
) {
    val titleName = when (stationInfoEntity.stockType) {
        StationInfoEntity.StockType.ONLINE_STATION -> {
            ""
        }

        StationInfoEntity.StockType.CURRENT_STATION -> {
            "店内位置"
        }

        StationInfoEntity.StockType.NON_CURRENT_STATION -> {
            "本店无货，附近门店有货"
        }
    }

    Column(modifier = Modifier) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (titleName.isNotEmpty()) {
                LegoText(
                    text = titleName,
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_1
                )
            }

            if (StationInfoEntity.StockType.ONLINE_STATION != stationInfoEntity.stockType) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        aiIntentViewModel.insertTargetProductSpuCode(spuCode)
                        aiIntentViewModel.updateOtherStoreList(storeListBySpuCode)
                        commodityMaterialViewModel.syncSpuType(spuType)
                        commodityMaterialViewModel.syncSpuCode(spuCode)
                        commodityMaterialViewModel.syncCityInfo(aiIntentViewModel.aiLocationCity.value?.provinceName ?: "", aiIntentViewModel.aiLocationCity.value?.cityName ?: "")
                        aiIntentViewModel.showOtherStoreListDialog()
                    }
                ) {
                    LegoText(
                        text = "其他门店",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_3
                    )

                    Icon(
                        imageVector = Lego.Default.ChevronRight(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_4,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(start = lego_design_spacing_xxxs)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
            modifier = Modifier
                .padding(top = lego_design_spacing_xs)
                .fillMaxWidth()
                .border(width = 1.dp, color = lego_design_color_line_gray_2, shape = RoundedCornerShape(4.dp))
                .padding(lego_design_spacing_s),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                modifier = Modifier.weight(1f)
            ) {
                LegoText(
                    text = stationInfoEntity.stationInfo.showName,
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable {
                            commodityMaterialViewModel.syncStoreLatAndLng(
                                storeName = stationInfoEntity.stationInfo.showName,
                                distance = stationInfoEntity.stationInfo.distance,
                                bLatitude = stationInfoEntity.stationInfo.blatitude,
                                bLongitude = stationInfoEntity.stationInfo.blongitude,
                                gLatitude = stationInfoEntity.stationInfo.glatitude,
                                gLongitude = stationInfoEntity.stationInfo.glongitude
                            )

                            commodityMaterialViewModel.showNavigationDialog()
                        }
                ) {
                    val distance = if (0.0 == stationInfoEntity.stationInfo.distance) {
                        ""
                    } else if (0.0 < stationInfoEntity.stationInfo.distance && stationInfoEntity.stationInfo.distance < 1.0) {
                        String.format(Locale.CHINA, "%dm", (stationInfoEntity.stationInfo.distance * 1000).toInt())
                    } else {
                        String.format(Locale.CHINA, "%.2fkm", stationInfoEntity.stationInfo.distance)
                    }
                    if (distance.isNotEmpty()) {
                        LegoText(
                            text = "距您\u0020${distance}\u0020·\u0020",
                            attribute = lego_design_label_03_400,
                            color = lego_design_color_text_icon_black_4
                        )
                    }

                    LegoText(
                        text = stationInfoEntity.stationInfo.addressDetail,
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_4,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, false)
                    )

                    Icon(
                        imageVector = Lego.Default.ChevronRight(),
                        contentDescription = null,
                        tint = lego_design_color_text_icon_black_4,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(start = lego_design_spacing_xxxs)
                    )
                }
            }

            val displayProps = stationInfoEntity.productStationLocation.displayProps

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .border(width = 1.dp, color = lego_design_color_line_gray_2, shape = RoundedCornerShape(4.dp))
                    .shiftShadow(
                        cornersRadius = 4.dp,
                        color = lego_design_color_background_gray_2,
                        shadowBlurRadius = 6.dp,
                        offsetX = 0.dp,
                        offsetY = 2.dp,
                    )
                    .background(color = lego_design_color_background_gray_2, shape = RoundedCornerShape(4.dp))
                    .clickable {
                        ARouter
                            .getInstance()
                            .build(Router.ActivityScope.indoorMapShowActivity)
                            .withString(CommonConstant.BundleKey.STATION_CODE, stationInfoEntity.stationInfo.stationCode)
                            .withString(CommonConstant.BundleKey.SPU_CODE, spuCode)
                            .withBoolean(CommonConstant.BundleKey.COME_FROM_INFO, true)
                            .navigation()
                    }
            ) {
                var anchorWidth by remember { mutableStateOf(0.dp) }
                val density = LocalDensity.current

                LegoText(
                    text = if (1 == spuType) "店内图书位置" else "店内商品位置",
                    attribute = lego_design_label_05_400,
                    color = lego_design_color_text_icon_black_3,
                    modifier = Modifier
                        .padding(horizontal = lego_design_spacing_xs, vertical = lego_design_spacing_xxs)
                        .onGloballyPositioned {
                            anchorWidth = with(density) {
                                it.size.width.toDp() + lego_design_spacing_xs * 2
                            }
                        }
                )

                if(displayProps!=null){
                    LegoText(
                        text = if (displayProps.isNotEmpty()) displayProps[0] else "请咨询店员",
                        attribute = lego_design_label_03_500,
                        color = lego_design_color_text_icon_brand_primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .width(anchorWidth)
                            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
                            .padding(vertical = lego_design_spacing_xxxs)
                    )
                }

            }
        }
    }
}