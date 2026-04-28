package com.sisyphe.order.activity

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.MediatorLiveData
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.AfterSaleViewModel
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.component.LegoActionBar
import com.lego.design.Lego
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_2
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_secondary
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_price_04_600
import com.lego.design.lego_design_price_05_400
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.sisyphe.gaea.pojo.request.IntegralAfterSaleRequest
import com.sisyphe.gaea.pojo.request.IntegralAfterSaleResponse.IntegralAfterSaleEntity
import com.sisyphe.gaea.pojo.request.OrderStatus
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.automaticallyOmitDecimalPlaces
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.integralAfterSaleListActivity, name = "积分兑换商品售后列表")
@AndroidEntryPoint
class IntegralAfterSaleListActivity : ComponentActivity() {

    private val afterSaleViewModel: IntegralAfterSaleViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    lateinit var orderCode: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)

        setContent {
            val systemBarController = rememberSystemUiController()
            systemBarController.setStatusBarColor(color = Color.White)

            Scaffold(
                topBar = {
                    LegoActionBar(
                        title = "售后详情",
                        navigationImageVector = Lego.Default.ArrowLeft(),
                        navigationClick = { finish() }
                    )
                }
            ) {
                afterSaleViewModel.tag.observeAsState()
                val integralAfterSaleList = remember { afterSaleViewModel.integralAfterSaleList }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(it),
                    contentPadding = PaddingValues(vertical = lego_design_spacing_s),
                    verticalArrangement = Arrangement.spacedBy(lego_design_spacing_s)
                ) {
                    itemsIndexed(integralAfterSaleList) { _, item ->
                        IntegralAfterSaleItemComponent(
                            integralAfterSaleEntity = item,
                            modifier = Modifier.padding(horizontal = lego_design_spacing_s)
                        )
                    }
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        afterSaleViewModel.getIntegralAfterSaleListForCompose(IntegralAfterSaleRequest(sourceOrderCode = orderCode))
    }
}

@Composable
private fun IntegralAfterSaleItemComponent(modifier: Modifier = Modifier, integralAfterSaleEntity: IntegralAfterSaleEntity) {
    Column(
        modifier = modifier
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
    ) {
        LegoText(
            text = "售后状态：${integralAfterSaleEntity.orderStatusMark}",
            attribute = lego_design_label_03_400,
            color = lego_design_color_text_icon_black_2,
            modifier = Modifier
                .padding(vertical = 10.dp)
                .padding(horizontal = lego_design_spacing_s)
        )

        integralAfterSaleEntity.detailList.forEach {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = lego_design_color_line_gray_2,
                modifier = Modifier.padding(horizontal = lego_design_spacing_s)
            )

            Row(
                modifier = Modifier
                    .padding(vertical = lego_design_spacing_s)
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(horizontal = lego_design_spacing_s)
            ) {
                LegoImage(
                    model = it.skuImageUrl,
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f, true)
                        .clip(RoundedCornerShape(4.dp)),
                    placeholder = painterResource(id = R.mipmap.lib_framework_pld_banner_square),
                    error = painterResource(id = R.mipmap.lib_framework_pld_banner_square),
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(start = lego_design_spacing_s),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier,
                    ) {
                        LegoText(
                            text = it.skuName,
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_1,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = lego_design_spacing_xs),
                        )

                        LegoText(
                            text = "x${it.afterSaleAmount}",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_4,
                        )
                    }

                    LegoText(
                        text = "${it.applyRefundIntegralAmount.automaticallyOmitDecimalPlaces()}积分",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_brand_secondary,
                        maxLines = 1,
                    )
                }
            }
        }

        HorizontalDivider(
            thickness = 0.5.dp,
            color = lego_design_color_line_gray_2
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = lego_design_spacing_s)
                .padding(top = lego_design_spacing_s, bottom = lego_design_spacing_s / 2),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegoText(
                text = "售后单号",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_2
            )

            LegoText(
                text = integralAfterSaleEntity.afterSaleOrderCode,
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_4
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = lego_design_spacing_s)
                .padding(vertical = lego_design_spacing_s / 2),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegoText(
                text = "售后时间",
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_2
            )

            LegoText(
                text = integralAfterSaleEntity.createTime,
                attribute = lego_design_label_02_400,
                color = lego_design_color_text_icon_black_4
            )
        }

        //预计显示积分和运费
        val status = OrderStatus.fromInt(integralAfterSaleEntity.orderStatus)
        //预计退回积分 实际退回积分
        if (status == OrderStatus.PENDING_REFUND_REVIEW
            || status == OrderStatus.PENDING_RETURN_REVIEW
            || status == OrderStatus.REFUND_IN_PROGRESS
            || status == OrderStatus.PENDING_EXCHANGE_REVIEW
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = lego_design_spacing_s)
                    .padding(vertical = lego_design_spacing_s / 2),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegoText(
                    text = "预计退回积分",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_2
                )

                LegoText(
                    text = "${integralAfterSaleEntity.applyRefundIntegralAmount.automaticallyOmitDecimalPlaces()}积分",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_brand_secondary
                )
            }

            //预计退回运费
            if (integralAfterSaleEntity.applyFreightRefundAmount > 0) {

                //预计退回运费
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = lego_design_spacing_s)
                        .padding(vertical = lego_design_spacing_s / 2),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    LegoText(
                        text = "预计退回运费",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_2
                    )

                    Row {
                        LegoText(
                            text = "¥",
                            attribute = lego_design_price_05_400,
                            color = lego_design_color_text_icon_brand_tertiary,
                            modifier = Modifier
                                .padding(end = lego_design_spacing_xxs)
                                .padding(top = 1.5.dp)
                        )

                        LegoText(
                            text = "${integralAfterSaleEntity.applyFreightRefundAmount}",
                            attribute = lego_design_price_04_600,
                            color = lego_design_color_text_icon_brand_tertiary
                        )
                    }
                }
            }
        }

        //实际退回积分和实际退回运费
        if (OrderStatus.fromInt(integralAfterSaleEntity.orderStatus) == OrderStatus.AFTER_SALE_SUCCESS) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = lego_design_spacing_s)
                    .padding(vertical = lego_design_spacing_s / 2),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegoText(
                    text = "实际退回积分",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_black_2
                )

                LegoText(
                    text = "${integralAfterSaleEntity.actualRefundIntegralAmount.automaticallyOmitDecimalPlaces()}积分",
                    attribute = lego_design_label_02_400,
                    color = lego_design_color_text_icon_brand_secondary
                )
            }


            //实际退回运费
            if (integralAfterSaleEntity.actualFreightRefundAmount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = lego_design_spacing_s)
                        .padding(vertical = lego_design_spacing_s / 2),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    LegoText(
                        text = "实际退回运费",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_2
                    )

                    Row {
                        LegoText(
                            text = "¥",
                            attribute = lego_design_price_05_400,
                            color = lego_design_color_text_icon_brand_tertiary,
                            modifier = Modifier
                                .padding(end = lego_design_spacing_xxs)
                                .padding(top = 1.5.dp)
                        )

                        LegoText(
                            text = "${integralAfterSaleEntity.actualFreightRefundAmount}",
                            attribute = lego_design_price_04_600,
                            color = lego_design_color_text_icon_brand_tertiary
                        )
                    }
                }
            }
        }


        if (integralAfterSaleEntity.expireTime.isNotEmpty()) {
            var isCollapsed by remember { mutableStateOf(false) }

            if (isCollapsed) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = lego_design_spacing_s)
                        .padding(vertical = lego_design_spacing_s / 2),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegoText(
                        text = "积分到期时间",
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_2,
                        modifier = Modifier.weight(1f)
                    )

                    LegoText(
                        text = integralAfterSaleEntity.expireTime,
                        attribute = lego_design_label_02_400,
                        color = lego_design_color_text_icon_black_2
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(horizontal = lego_design_spacing_s)
                    .padding(top = lego_design_spacing_s / 2, bottom = lego_design_spacing_s)
                    .clickable {
                        isCollapsed = !isCollapsed
                    },
            ) {
                if (isCollapsed) {
                    LegoText(
                        text = "收起",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_1
                    )

                    Icon(
                        imageVector = Lego.Default.ChevronUp(),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                } else {
                    LegoText(
                        text = "展开",
                        attribute = lego_design_label_03_400,
                        color = lego_design_color_text_icon_black_1
                    )

                    Icon(
                        imageVector = Lego.Default.ChevronDown(),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun IntegralAfterSaleItemPreview() {
    IntegralAfterSaleItemComponent(
        integralAfterSaleEntity = IntegralAfterSaleEntity(
            orderStatusMark = "等待客服审核",
            detailList = arrayListOf(
                IntegralAfterSaleEntity.IntegralAfterSaleEntity(
                    skuImageUrl = "",
                    skuName = "小王子小王子小王子小王子小王子小王子小王子小王子小王子小王子小王子小王子小王子小王子",
                    skuType = 1,
                    afterSaleAmount = 25,
                    applyRefundIntegralAmount = 299.0
                )
            ),
            afterSaleOrderCode = "93787465773353",
            createTime = "2024-06-27 16:02:22",
            actualRefundIntegralAmount = 9000.0,
            actualFreightRefundAmount = 6.0,
            expireTime = "2024-06-28",
        )
    )
}

internal class IntegralAfterSaleViewModel(application: Application) : AfterSaleViewModel(application) {

    val tag = MediatorLiveData<Unit>().apply {
        addSource(getIntegralAfterSaleListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.let {
                        it.data.apply {
                            this.records.apply {
                                updateIntegralAfterSaleList(this)
                            }
                        }
                    }
                }
            }
        }
    }

    val integralAfterSaleList = mutableStateListOf<IntegralAfterSaleEntity>()

    private fun updateIntegralAfterSaleList(arrayList: List<IntegralAfterSaleEntity>) {
        this.integralAfterSaleList.clear()
        val integralAfterSaleList = arrayListOf<IntegralAfterSaleEntity>()
        arrayList.forEach {
            integralAfterSaleList.add(it)
        }
        this.integralAfterSaleList.addAll(integralAfterSaleList)
    }

}