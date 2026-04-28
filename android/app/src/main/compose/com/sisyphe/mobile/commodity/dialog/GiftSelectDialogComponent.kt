package com.sisyphe.mobile.commodity.dialog

import android.app.Application
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAny
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewmodel.compose.viewModel
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.GiftViewModel
import com.lego.basic.LegoAutoFillImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_label_01_400
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_title_serif_04_600
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.actualWidth
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest.CartExecuteCommandGoods
import com.sisyphe.gaea.pojo.request.MarketActivityGiftRequest
import com.sisyphe.gaea.pojo.response.CommodityBasicEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.commodity.CommodityMaterialViewModel
import com.sisyphe.order.CircleCheckBox
import com.sisyphe.read.event.AddShoppingCartSuccessEvent
import com.sisyphe.toolkit.toast
import org.greenrobot.eventbus.EventBus
import java.util.Locale

/**
 * 赠品弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftSelectDialogComponent(
    modifier: Modifier = Modifier,
    commodityMaterialViewModel: CommodityMaterialViewModel = viewModel(),
    giftDialogViewModel: GiftDialogViewModel = viewModel(),
) {
    giftDialogViewModel.queryActivityGiftListOfLiveDataTag.observeAsState()
    giftDialogViewModel.executeCartCommandTag.observeAsState()
    giftDialogViewModel.insertGiftProductInfo(commodityMaterialViewModel.giftProductInfo.value)

    ModalBottomSheet(
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        ),
        shape = RoundedCornerShape(12.dp),
        onDismissRequest = {
            commodityMaterialViewModel.hideGiftDialog()
        },
        dragHandle = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color.White, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
            ) {
                val giftProductInfo by remember { giftDialogViewModel.giftProductInfo }
                LegoText(
                    text = if ("EACH_REACH_GIFT" == giftProductInfo?.conditionActivityType) "查看赠品" else "选择赠品",
                    attribute = lego_design_label_01_500,
                    color = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                        .padding(vertical = lego_design_spacing_s)
                )

                val tips by remember { giftDialogViewModel.tips }
                if (tips.isNotEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(color = Color(0x1ADFA450))
                            .padding(vertical = lego_design_spacing_xs)
                    ) {
                        LegoText(
                            text = tips,
                            attribute = lego_design_label_02_400,
                            color = lego_design_color_text_icon_brand_tertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                        )
                    }
                }
            }
        },
        modifier = modifier
            .fillMaxWidth()
    ) {
        val addShoppingCartSuccess by remember { giftDialogViewModel.addShoppingCartSuccess }
        val addShoppingCartLoading by remember { giftDialogViewModel.addShoppingCartLoading }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(.8f)
                .background(color = Color.White)
                .padding(horizontal = lego_design_spacing_m)
        ) {
            val activityGiftGoodsList = remember { giftDialogViewModel.activityGiftGoodsList }
            if (activityGiftGoodsList.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(state = rememberScrollState())
                    ) {
                        activityGiftGoodsList.groupBy { it.giftTypeEnum }.forEach { (productType, activityGiftGoods) ->
                            when (productType) {
                                "REAL_GIFT" -> {
                                    Column(
                                        modifier = Modifier
                                            .padding(top = lego_design_spacing_s)
                                            .fillMaxWidth()
                                    ) {
                                        activityGiftGoods.forEach { activityGiftGoodsEntity ->
                                            GiftItemComponent(activityGiftGoodsEntity = activityGiftGoodsEntity)
                                        }
                                    }
                                }

                                else -> {
                                    LegoText(
                                        text = "附赠：",
                                        attribute = lego_design_label_02_400,
                                        color = lego_design_color_text_icon_black_1,
                                        modifier = Modifier.padding(start = 48.dp, top = lego_design_spacing_s)
                                    )

                                    Column(
                                        modifier = Modifier
                                            .padding(top = lego_design_spacing_xs)
                                            .fillMaxWidth()
                                    ) {
                                        activityGiftGoods.forEach { activityGiftGoodsEntity ->
                                            GiftItemComponent(activityGiftGoodsEntity = activityGiftGoodsEntity)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (addShoppingCartLoading) {
                        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.book_flipping_green))
                        val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
                        LottieAnimation(
                            composition = composition,
                            progress = { progress },
                            modifier = Modifier
                                .size(72.dp)
                                .align(Alignment.Center)
                        )
                    }
                }

                val isInShoppingCart by remember { giftDialogViewModel.isInShoppingCart }
                val isGiftEmpty by remember { giftDialogViewModel.isGiftEmpty }
                val context = LocalContext.current

                if (activityGiftGoodsList.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            if (isGiftEmpty) {
                                giftDialogViewModel.openAddShoppingCartLoading()
                                giftDialogViewModel.executeCartCommandForCompose(
                                    CartExecuteCommandRequest(
                                        responseResult = true,
                                        buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.ADD_GOODS_COMMAND,
                                        goodsList = arrayListOf(
                                            CartExecuteCommandGoods(
                                                spuCode = commodityMaterialViewModel.spuCode.value,
                                                skuCode = commodityMaterialViewModel.skuCode.value,
                                                quantity = commodityMaterialViewModel.giftProductInfo.value?.mainProductMinQuantity,
                                                giftTypeEnum = commodityMaterialViewModel.giftProductInfo.value?.conditionActivityType,
                                            )
                                        ),
                                    )
                                )
                            } else {
                                val selectedGiftList = activityGiftGoodsList.filter { it.selected && it.giftTypeEnum == "REAL_GIFT" }
                                if (selectedGiftList.isNotEmpty()) {
                                    giftDialogViewModel.openAddShoppingCartLoading()
                                    if (!isInShoppingCart) {
                                        /* 加购操作 */
                                        giftDialogViewModel.executeCartCommandForCompose(
                                            CartExecuteCommandRequest(
                                                responseResult = true,
                                                buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.ADD_GOODS_COMMAND,
                                                goodsList = arrayListOf(
                                                    CartExecuteCommandGoods(
                                                        spuCode = commodityMaterialViewModel.spuCode.value,
                                                        skuCode = commodityMaterialViewModel.skuCode.value,
                                                        quantity = commodityMaterialViewModel.giftProductInfo.value?.mainProductMinQuantity,
                                                        giftTypeEnum = commodityMaterialViewModel.giftProductInfo.value?.conditionActivityType,
                                                        giftInfo = CartExecuteCommandGoods.GiftInfo(
                                                            activityCode = commodityMaterialViewModel.giftProductInfo.value?.activityCode ?: "",
                                                            giftProductInfoList = selectedGiftList.map {
                                                                CartExecuteCommandGoods.GiftInfo.GiftProductEntity(
                                                                    quantity = it.recommendAmount,
                                                                    skuCode = it.skuCode
                                                                )
                                                            }
                                                        )
                                                    )
                                                ),
                                            )
                                        )
                                    } else {
                                        /* 换赠品操作 */
                                        giftDialogViewModel.executeCartCommandForCompose(
                                            CartExecuteCommandRequest(
                                                buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.CHANGE_GIFT_COMMAND,
                                                giftMainSkuCode = commodityMaterialViewModel.skuCode.value,
                                                giftActivityCode = commodityMaterialViewModel.giftProductInfo.value?.activityCode ?: "",
                                                goodsList = selectedGiftList.map {
                                                    CartExecuteCommandGoods(
                                                        spuCode = it.spuCode,
                                                        skuCode = it.skuCode,
                                                        quantity = it.recommendAmount,
                                                        giftTypeEnum = commodityMaterialViewModel.giftProductInfo.value?.conditionActivityType,
                                                        activityCode = commodityMaterialViewModel.giftProductInfo.value?.activityCode ?: "",
                                                    )
                                                },
                                            )
                                        )
                                    }
                                } else {
                                    context.toast("请至少选择1个赠品")
                                }
                            }
                        },
                        modifier = Modifier
                            .padding(vertical = lego_design_spacing_s)
                            .align(Alignment.End)
                            .background(
                                color = lego_design_color_text_icon_brand_primary,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = lego_design_spacing_m)
                    ) {
                        LegoText(
                            text = if (isGiftEmpty) {
                                "关闭"
                            } else {
                                "完成"
                            },
                            attribute = lego_design_label_02_400,
                            color = Color.White
                        )
                    }
                }
            } else {
                ConstraintLayout(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val isErrorVisible by remember { giftDialogViewModel.isErrorVisible }
                    if (isErrorVisible) {
                        val (image, text) = createRefs()
                        Image(
                            painter = painterResource(R.mipmap.lib_framework_v2_net_failed),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth(.5f)
                                .constrainAs(image) {
                                    verticalBias = .3f
                                    start.linkTo(parent.start)
                                    top.linkTo(parent.top)
                                    end.linkTo(parent.end)
                                    bottom.linkTo(parent.bottom)
                                }
                        )

                        LegoText(
                            text = "请求数据失败，请稍后再试",
                            attribute = lego_design_label_01_400,
                            color = lego_design_color_text_icon_black_4,
                            modifier = Modifier
                                .padding(top = lego_design_spacing_m)
                                .constrainAs(text) {
                                    start.linkTo(parent.start)
                                    top.linkTo(image.bottom)
                                    end.linkTo(parent.end)
                                }
                        )
                    } else {
                        val lottie = createRef()
                        val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.book_flipping_green))
                        val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
                        LottieAnimation(
                            composition = composition,
                            progress = { progress },
                            modifier = Modifier
                                .size(72.dp)
                                .constrainAs(lottie) {
                                    verticalBias = .25f
                                    start.linkTo(parent.start)
                                    top.linkTo(parent.top)
                                    end.linkTo(parent.end)
                                    bottom.linkTo(parent.bottom)
                                }
                        )
                    }
                }
            }
        }

        LaunchedEffect(Unit) {
            val giftProductInfo = commodityMaterialViewModel.giftProductInfo.value
            giftProductInfo?.apply {
                giftDialogViewModel.queryActivityGiftListForCompose(
                    MarketActivityGiftRequest(
                        activityCode = this.activityCode,
                        productInfoList = arrayListOf(
                            MarketActivityGiftRequest.ProductEntity(
                                amount = this.mainProductMinQuantity,
                                productCode = commodityMaterialViewModel.skuCode.value,
                                productType = if ("COMBO" == commodityMaterialViewModel.goodsType.value) {
                                    MarketActivityGiftRequest.ProductType.MEAL_PACKAGE
                                } else {
                                    MarketActivityGiftRequest.ProductType.SKU
                                }
                            )
                        ),
                    )
                )
            }

            giftDialogViewModel.resetAddShoppingCartState()
        }

        LaunchedEffect(addShoppingCartSuccess) {
            if (addShoppingCartSuccess) {
                commodityMaterialViewModel.hideGiftDialog()
            }
        }
    }
}

/**
 * 赠品商品组件
 */
@Composable
private fun GiftItemComponent(
    modifier: Modifier = Modifier,
    activityGiftGoodsEntity: ActivityGiftGoodsEntity,
    giftDialogViewModel: GiftDialogViewModel = viewModel()
) {
    val checkedEnable by remember { giftDialogViewModel.checkedEnable }
    val giftProductInfo by remember { giftDialogViewModel.giftProductInfo }

    Row(
        modifier = modifier
            .clickable {
                jumpGoodsDetails(spuCode = activityGiftGoodsEntity.spuCode)
            }
    ) {
        var coverHeight by remember { mutableStateOf(0.dp) }
        val density = LocalDensity.current
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(48.dp)
                .height(coverHeight)
        ) {
            if ("REAL_GIFT" == activityGiftGoodsEntity.giftTypeEnum) {
                if (0 < activityGiftGoodsEntity.recommendAmount) {
                    if ("REACH_GIFT" == giftProductInfo?.conditionActivityType) {
                        /* 满赠 */
                        if (checkedEnable) {
                            CircleCheckBox(
                                checked = activityGiftGoodsEntity.selected,
                                onCheckedChange = {
                                    giftDialogViewModel.toggleSelected(selected = it, skuCode = activityGiftGoodsEntity.skuCode)
                                },
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            if (activityGiftGoodsEntity.selected) {
                                CircleCheckBox(
                                    checked = true,
                                    onCheckedChange = {
                                        giftDialogViewModel.toggleSelected(selected = it, skuCode = activityGiftGoodsEntity.skuCode)
                                    },
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                val context = LocalContext.current
                                Image(
                                    painter = painterResource(R.drawable.lib_market_ic_selected_d),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickableNoInteraction {
                                            context.toast("最多可选${giftDialogViewModel.maxSelectedGiftCount.value}件，请取消已选赠品后再选择其他赠品")
                                        }
                                )
                            }
                        }
                    } else if ("EACH_REACH_GIFT" == giftProductInfo?.conditionActivityType) {
                        /* 每满赠，不能取消 */
                        Icon(
                            imageVector = Lego.Filled.CheckCircle(),
                            contentDescription = null,
                            tint = lego_design_color_text_icon_brand_primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Image(
                        painter = painterResource(R.drawable.lib_market_ic_selected_d),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                /* 激励 */
                Spacer(modifier = Modifier)
            }
        }

        LegoAutoFillImage(
            model = activityGiftGoodsEntity.imgUrl,
            error = painterResource(
                id = if (activityGiftGoodsEntity.spuType == 1 || activityGiftGoodsEntity.spuType == 4) {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                } else {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                }
            ),
            placeholder = painterResource(
                id = if (activityGiftGoodsEntity.spuType == 1 || activityGiftGoodsEntity.spuType == 4) {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_product_article_corner
                } else {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_banner_square
                }
            ),
            modifier = Modifier
                .width(90.dp.actualWidth())
                .onGloballyPositioned {
                    with(density) {
                        coverHeight = it.size.height.toDp()
                    }
                }
                .aspectRatio(ratio = if (3 == activityGiftGoodsEntity.spuType) 1f else 9f / 15f)
                .clip(RoundedCornerShape(4.dp))
        )

        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .weight(1f)
                .height(coverHeight)
                .padding(horizontal = lego_design_spacing_s)
                .padding(top = lego_design_spacing_xs, bottom = lego_design_spacing_s)
        ) {
            LegoText(
                text = activityGiftGoodsEntity.appShowName,
                attribute = lego_design_title_serif_04_600,
                color = lego_design_color_text_icon_black_1,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            when (giftProductInfo?.conditionActivityType) {
                "REACH_GIFT" -> {
                    if (0 >= activityGiftGoodsEntity.recommendAmount) {
                        LegoText(
                            text = "已领完",
                            attribute = lego_design_label_05_400,
                            color = lego_design_color_text_icon_brand_tertiary,
                            modifier = Modifier
                                .background(color = Color(0x0DC50000), shape = RoundedCornerShape(2.dp))
                                .padding(horizontal = lego_design_spacing_xs, vertical = lego_design_spacing_xxs)
                        )
                    }
                }

                "EACH_REACH_GIFT" -> {
                    if (0 >= activityGiftGoodsEntity.recommendAmount && 0 >= activityGiftGoodsEntity.stockAmount) {
                        LegoText(
                            text = "已领完",
                            attribute = lego_design_label_05_400,
                            color = lego_design_color_text_icon_brand_tertiary,
                            modifier = Modifier
                                .background(color = Color(0x0DC50000), shape = RoundedCornerShape(2.dp))
                                .padding(horizontal = lego_design_spacing_xs, vertical = lego_design_spacing_xxs)
                        )
                    }
                }
            }
        }

        val recommendAmount = activityGiftGoodsEntity.recommendAmount
        if (0 < recommendAmount) {
            LegoText(
                text = "x${recommendAmount}",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_4,
                modifier = Modifier
                    .padding(top = lego_design_spacing_xs)
                    .align(Alignment.Top)
            )
        }
    }
}

class GiftDialogViewModel(application: Application) : GiftViewModel(application) {

    val giftProductInfo = mutableStateOf<CommodityBasicEntity.GiftProductInfo?>(null)

    fun insertGiftProductInfo(giftProductInfo: CommodityBasicEntity.GiftProductInfo?) {
        this.giftProductInfo.value = giftProductInfo
    }

    /**
     * 赠品列表
     */
    val activityGiftGoodsList = mutableStateListOf<ActivityGiftGoodsEntity>()

    /**
     * 最大可选择赠品
     */
    val maxSelectedGiftCount = mutableStateOf(0)

    /**
     * 赠品是否送完
     */
    val isGiftEmpty = mutableStateOf(true)

    /**
     * 是否已经在购物车中
     */
    val isInShoppingCart = mutableStateOf(false)

    /**
     * 是否显示错误视图
     */
    val isErrorVisible = mutableStateOf(false)

    val queryActivityGiftListOfLiveDataTag = MediatorLiveData<Unit>().apply {
        addSource(queryActivityGiftListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    isErrorVisible.value = true
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        /* 通过 selectedSkuCodeList 列表将赠品列表中的选中状态刷新 */
                        this.selectedSkuCodeList.forEach { selectedSkuCode ->
                            this.gifts.forEach {
                                it.selected = it.skuCode == selectedSkuCode
                            }
                        }

                        isInShoppingCart.value = this.selectedSkuCodeList.isNotEmpty()
                        maxSelectedGiftCount.value = this.categoryAmount

                        if ("REACH_GIFT" == giftProductInfo.value?.conditionActivityType) {
                            isGiftEmpty.value = !this.gifts.fastAny { 0 < it.stockAmount && "REAL_GIFT" == it.giftTypeEnum }
                        } else if ("EACH_REACH_GIFT" == giftProductInfo.value?.conditionActivityType) {
                            isGiftEmpty.value = !this.gifts.fastAny { 0 < it.stockAmount && 0 < it.recommendAmount && "REAL_GIFT" == it.giftTypeEnum }
                        }

                        activityGiftGoodsList.clear()

                        this.selectedSkuCodeList.forEach { skuCode ->
                            this.gifts.find { it.skuCode == skuCode }?.selected = true
                        }

                        activityGiftGoodsList.addAll(this.gifts)

                        if ("REACH_GIFT" == giftProductInfo.value?.conditionActivityType) {
                            /* 满赠 */
                            if (this.gifts.any { 0 < it.recommendAmount }) {
                                val selectedCount = activityGiftGoodsList.count { it.selected && "REAL_GIFT" == it.giftTypeEnum }
                                updateTips("已领取${selectedCount}件，还可以领取${this.categoryAmount - selectedCount}件")
                            } else {
                                /* 所有赠品都没有库存时，则显示不可领取 */
                                updateTips("赠品已领完")
                            }
                        } else if ("EACH_REACH_GIFT" == giftProductInfo.value?.conditionActivityType) {
                            /* 每满赠 */
                            if (0 >= this.categoryAmount) {
                                updateTips("赠品已领完")
                            } else {
                                updateTips("可领取以下所有未领光的赠品")
                            }
                        }

                        if (maxSelectedGiftCount.value <= activityGiftGoodsList.filter { "REAL_GIFT" == it.giftTypeEnum }.count { it.selected }) {
                            checkedEnable.value = false
                        } else {
                            checkedEnable.value = true
                        }
                    }
                }
            }
        }
    }

    /**
     * 未选中的 checkbox 是否可以点击
     */
    val checkedEnable = mutableStateOf(true)

    fun toggleSelected(selected: Boolean, skuCode: String) {
        activityGiftGoodsList.find { it.skuCode == skuCode }?.selected = selected
        if ("REACH_GIFT" == giftProductInfo.value?.conditionActivityType) {
            /* 满赠 */
            if (this.activityGiftGoodsList.any { 0 < it.recommendAmount }) {
                val selectedCount = activityGiftGoodsList.count { it.selected && "REAL_GIFT" == it.giftTypeEnum }
                updateTips("已领取${selectedCount}件，还可以领取${this.maxSelectedGiftCount.value - selectedCount}件")
            } else {
                /* 所有赠品都没有库存时，则显示不可领取 */
                updateTips("已领取0件，还可以领取0件")
            }
        } else if ("EACH_REACH_GIFT" == giftProductInfo.value?.conditionActivityType) {
            /* 每满赠 */
            updateTips("可领取以下所有商品")
        }

        if (selected && maxSelectedGiftCount.value <= activityGiftGoodsList.filter { "REAL_GIFT" == it.giftTypeEnum }.count { it.selected }) {
            checkedEnable.value = false
        } else {
            checkedEnable.value = true
        }
    }

    val tips = mutableStateOf("")

    private fun updateTips(tips: String) {
        this.tips.value = String.format(Locale.CHINA, "%s", tips)
    }

    val addShoppingCartSuccess = mutableStateOf(false)

    val addShoppingCartLoading = mutableStateOf(false)

    fun openAddShoppingCartLoading() {
        addShoppingCartLoading.value = true
    }

    fun resetAddShoppingCartState() {
        addShoppingCartLoading.value = false
        addShoppingCartSuccess.value = false
    }

    val executeCartCommandTag = MediatorLiveData<Unit>().apply {
        addSource(executeCartCommandOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    EventBus.getDefault().postSticky(AddShoppingCartSuccessEvent(response.response?.data?.skuCodeActivityGroupMobileDTOList?.size ?: 0))
                    addShoppingCartSuccess.value = true
                }
            }
        }
    }
}