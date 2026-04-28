package com.sisyphe.order

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ShoppingCartViewModel
import com.lego.basic.LegoAutoFillImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_background_gray_1
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_primary
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_01_500
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_label_05_400
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.lego.design.lego_design_title_serif_04_600
import com.lego.design.lego_design_title_serif_05_600
import com.sisyphe.framework.actualWidth
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.order.ShoppingCartEntityRequest
import com.sisyphe.gaea.pojo.order.ShoppingCartGroupEntity
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.mobile.R

/**
 * 购物车主页面结构
 */
@Composable
fun ShoppingCartLayoutScaffold(
    topBar: @Composable () -> Unit,
    bottomBar: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        topBar()
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
        bottomBar()
    }
}

@Composable
fun ShoppingCartTopComponent(
    modifier: Modifier = Modifier,
    newShoppingCartViewModel: NewShoppingCartViewmodel = viewModel()
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = Color.White)
    ) {
        newShoppingCartViewModel.userDefaultAddressTag.observeAsState()

        ConstraintLayout(
            modifier = modifier
                .fillMaxWidth()
        ) {
            val (left, center, right) = createRefs()

            IconButton(
                onClick = {},
                modifier = Modifier
                    .constrainAs(left) {
                        start.linkTo(parent.start)
                        centerVerticallyTo(parent)
                    }
            ) {
                Icon(
                    imageVector = Lego.Default.ArrowLeft(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_1,
                    modifier = Modifier
                )
            }

            LegoText(
                text = "购物车",
                attribute = lego_design_label_01_500.copy(fontWeight = FontWeight.Bold),
                color = lego_design_color_text_icon_black_1,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .constrainAs(center) {
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        centerVerticallyTo(parent)
                    }
            )

            Row(
                modifier = Modifier
                    .constrainAs(right) {
                        end.linkTo(parent.end)
                        centerVerticallyTo(parent)
                    }
            ) {
                TextButton(
                    onClick = {},
                    contentPadding = PaddingValues(start = 8.dp, end = 8.dp),
                    modifier = Modifier
                ) {
                    LegoText(
                        text = "领券",
                        attribute = lego_design_label_02_400,
                        color = Color(0xFF046626)
                    )
                }

                TextButton(
                    onClick = {},
                    contentPadding = PaddingValues(start = 8.dp, end = 8.dp),
                    modifier = Modifier
                ) {
                    LegoText(
                        text = "管理",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_1
                    )
                }
            }
        }

        val userDefaultAddressEntity by remember { newShoppingCartViewModel.userDefaultAddressEntity }

        if (null != userDefaultAddressEntity) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xxxs)
            ) {
                Icon(
                    imageVector = Lego.Default.LocalMap(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_4,
                    modifier = Modifier.size(16.dp)
                )

                LegoText(
                    text = "配送至：${userDefaultAddressEntity?.address}",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_4,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Lego.Default.ChevronRight(),
                    contentDescription = null,
                    tint = lego_design_color_text_icon_black_4,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        LaunchedEffect(Unit) {
            newShoppingCartViewModel.getUserDefaultAddressForCompose()
        }
    }
}

@Composable
fun ShoppingCartBottomComponent(
    modifier: Modifier = Modifier,
    newShoppingCartViewModel: NewShoppingCartViewmodel = viewModel()
) {
    Column(
        modifier = modifier

            .fillMaxWidth()
            .background(color = Color.White)

    ) {
        LegoText(
            text = "商品满\u002099\u0020元包邮",
            attribute = lego_design_label_02_400,
            color = lego_design_color_text_icon_black_1,
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color(0xFFFEF4F4))
                .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_xxs)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
            modifier = Modifier
                .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_s)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    var isChecked by remember { mutableStateOf(false) }
                    CircleCheckBox(
                        checked = isChecked,
                        onCheckedChange = { isChecked = it },
                        modifier = Modifier,
                    )
                    LegoText(
                        text = "全选",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_1
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
                    modifier = Modifier
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs)
                    ) {
                        LegoText(
                            text = "合计",
                            attribute = lego_design_label_03_500.copy(fontWeight = FontWeight.Bold),
                            color = lego_design_color_text_icon_black_1
                        )
                        LegoText(
                            text = "¥",
                            attribute = lego_design_title_serif_05_600,
                            color = lego_design_color_text_icon_brand_tertiary
                        )
                        LegoText(
                            text = "787.00",
                            attribute = lego_design_title_serif_04_600,
                            color = lego_design_color_text_icon_brand_tertiary
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs)
                    ) {
                        LegoText(
                            text = "优惠金额：¥",
                            attribute = lego_design_label_05_400,
                            color = lego_design_color_text_icon_brand_tertiary
                        )
                        LegoText(
                            text = "40.00",
                            attribute = lego_design_label_05_400,
                            color = lego_design_color_text_icon_brand_tertiary
                        )
                        Icon(
                            imageVector = Lego.Default.ChevronDown(),
                            contentDescription = null,
                            tint = lego_design_color_text_icon_brand_tertiary,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            TextButton(
                onClick = {},
                modifier = Modifier
                    .width(88.dp.actualWidth())
                    .aspectRatio(2f)
                    .background(color = lego_design_color_text_icon_brand_primary, shape = RoundedCornerShape(4.dp))
            ) {
                LegoText(
                    text = "去结算",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_white_1
                )
            }
        }
    }
}

@Composable
fun ShoppingCardContentComponent(
    modifier: Modifier = Modifier,
    newShoppingCartViewModel: NewShoppingCartViewmodel = viewModel()
) {
    newShoppingCartViewModel.shoppingCartEntityTag.observeAsState()

    val shoppingCartEntityList = remember { newShoppingCartViewModel.shoppingCartEntityList }
    val shoppingCartSaleOutEntityList = remember { newShoppingCartViewModel.shoppingCartSaleOutEntityList }
    val shoppingCartInvalidEntityList = remember { newShoppingCartViewModel.shoppingCartInvalidEntityList }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = lego_design_spacing_s),
        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s),
        modifier = modifier
            .fillMaxSize()
            .background(color = lego_design_color_background_gray_1)
    ) {
        /* 正常商品 */
        item {
            shoppingCartEntityList.forEach { shoppingCartGroupEntity ->
                Column(
                    modifier = Modifier
                        .padding(top = lego_design_spacing_s)
                        .fillMaxWidth()
                        .background(color = Color.White, shape = RoundedCornerShape(8.dp))
                ) {
                    ShoppingCartGroupItem(
                        shoppingCartGroupEntity = shoppingCartGroupEntity
                    )

                    shoppingCartGroupEntity.cartSkuDTOS.forEach { productBean ->
                        ShoppingCartGoodItem(productBean = productBean)
                    }
                }

//                it.redeemCartSkuDTOS
            }
        }

        /* 售罄区 */
        items(shoppingCartSaleOutEntityList) {

        }

        /* 下架区 */
        items(shoppingCartInvalidEntityList) {

        }
    }

    LaunchedEffect(Unit) {
        newShoppingCartViewModel.getShoppingCartListForCompose(
            ShoppingCartEntityRequest(
                buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.REFRESH_SHOPPING_CART_LIST_COMMAND,
                responseResult = true,
                addressId = newShoppingCartViewModel.userDefaultAddressEntity.value?.addressId ?: ""
            )
        )
    }
}

/**
 * 购物车分组标题组件
 */
@Composable
private fun ShoppingCartGroupItem(
    modifier: Modifier = Modifier,
    shoppingCartGroupEntity: ShoppingCartGroupEntity
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xs),
        modifier = modifier
    ) {
        var isChecked by remember { mutableStateOf(false) }
        CircleCheckBox(
            checked = isChecked,
            onCheckedChange = { isChecked = it },
        )

        val activityName = if ("CONDITION" == shoppingCartGroupEntity.activityType) {
            when (shoppingCartGroupEntity.conditionActivityType) {
                "REACH_MINUS_REACH_DISCOUNT" -> "满减满折"
                "EACH_REACH" -> "每满"
                "COMBO_SHARE" -> "套餐共享类"
                "DRAW_LIST_PRICE" -> "划线价"
                "EXCHANGE_PURCHASE" -> "换购"
                "REACH_GIFT" -> "赠"
                "EACH_REACH_GIFT" -> "赠"
                else -> ""
            }
        } else {
            "优惠券"
        }

        if (activityName.isNotEmpty()) {
            LegoText(
                text = activityName,
                attribute = lego_design_label_03_400,
                color = lego_design_color_text_icon_white_1,
                modifier = Modifier
                    .background(color = lego_design_color_text_icon_brand_tertiary, shape = RoundedCornerShape(2.dp))
                    .padding(horizontal = lego_design_spacing_xxs)
            )
        }
    }
}

/**
 * 购物车商品组件
 */
@Composable
private fun ShoppingCartGoodItem(
    modifier: Modifier = Modifier,
    productBean: ProductBean
) {
    Row(modifier = modifier.fillMaxWidth()) {
        LegoAutoFillImage(
            model = productBean.imgUrl,
            error = painterResource(
                id = if (productBean.spuType == 1 || productBean.spuType == 4) {
                    R.mipmap.lib_framework_pld_product_article_corner
                } else {
                    R.mipmap.lib_framework_pld_banner_square
                }
            ),
            placeholder = painterResource(
                id = if (productBean.spuType == 1 || productBean.spuType == 4) {
                    R.mipmap.lib_framework_pld_product_article_corner
                } else {
                    R.mipmap.lib_framework_pld_banner_square
                }
            ),
            modifier = Modifier
                .width(80.dp.actualWidth())
                .aspectRatio(80f / 120f)
        )

        Column(modifier = Modifier.weight(1f)) {
            LegoText(
                text = productBean.spuName,
                attribute = lego_design_title_serif_04_600,
                color = lego_design_color_text_icon_black_1,
                modifier = Modifier.fillMaxWidth()
            )

            LegoText(
                text = productBean.authorStr,
                attribute = lego_design_label_03_400,
                color = lego_design_color_text_icon_black_4,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun CircleCheckBox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var isChecked by remember { mutableStateOf(checked) }

    IconButton(
        onClick = {
            isChecked = !isChecked
        },
        modifier = modifier
            .size(24.dp)
    ) {
        Icon(
            imageVector = if (isChecked) Lego.Filled.CheckCircle() else Lego.Default.CircleBlank(),
            contentDescription = null,
            tint = if (isChecked) lego_design_color_text_icon_brand_primary else lego_design_color_text_icon_black_4,
        )
    }

    LaunchedEffect(isChecked) {
        onCheckedChange?.invoke(isChecked)
    }
}

class NewShoppingCartViewmodel(application: Application) : ShoppingCartViewModel(application) {

    val userDefaultAddressEntity = mutableStateOf<UserAddressListResponseX.DataBean?>(null)

    val userDefaultAddressTag = MediatorLiveData<Unit>().apply {
        addSource(getUserDefaultAddressOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    userDefaultAddressEntity.value = response.response?.data
                }
            }
        }
    }

    /**
     * 普通购物车商品
     */
    val shoppingCartEntityList = mutableStateListOf<ShoppingCartGroupEntity>()

    /**
     * 售罄购物车商品
     */
    val shoppingCartSaleOutEntityList = mutableStateListOf<ProductBean>()

    /**
     * 下架购物车商品
     */
    val shoppingCartInvalidEntityList = mutableStateListOf<ProductBean>()

    val shoppingCartEntityTag = MediatorLiveData<Unit>().apply {
        addSource(getShoppingCartListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        shoppingCartEntityList.clear()
                        shoppingCartEntityList.addAll(shoppingCartList)

                        shoppingCartSaleOutEntityList.clear()
                        shoppingCartSaleOutEntityList.addAll(soldOutShoppingCartList)

                        shoppingCartInvalidEntityList.clear()
                        shoppingCartInvalidEntityList.addAll(invalidShoppingCartList)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ShoppingCartLayoutScaffoldPreview() {
    ShoppingCartLayoutScaffold(
        topBar = {
            ShoppingCartTopComponent()
        },
        bottomBar = {
            ShoppingCartBottomComponent()
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color = Color.Blue)
        )
    }
}