package com.sisyphe.order

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_line_gray_1
import com.lego.design.lego_design_color_line_gray_2
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_color_text_icon_brand_tertiary
import com.lego.design.lego_design_price_04_600
import com.lego.design.lego_design_price_05_600
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxs
import com.sisyphe.gaea.entity.InvoiceEntity
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.automaticallyOmitDecimalPlaces

@Composable
internal fun IntegralOrderDetailPropertiesComponent(
    modifier: Modifier = Modifier,
    viewModel: IntegralOrderDetailPropertiesViewModel = viewModel(),
    invoiceClick: (Int) -> Unit
) {
    val dataBean by remember { viewModel.dataBean }
    val orderStatus by remember { viewModel.orderStatus }

    if (null != dataBean) {
        Column(
            modifier = modifier
                .background(color = Color(0xFFFAFAFA))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color.White)
                    .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (dataBean?.orderInvoiceDetailV2DTO?.invoiceStatus == "RED_INVOICE") {
                    /* 发票红冲 */
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                    ) {
                        LegoText(
                            text = "发票状态",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_1
                        )
                        LegoText(
                            text = "未申请开票",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_4,
                            modifier = Modifier.padding(start = lego_design_spacing_xs)
                        )
                    }
                    LegoText(
                        text = "申请开票",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_1,
                        modifier = Modifier
                            .border(width = 0.5.dp, color = lego_design_color_line_gray_1, shape = RoundedCornerShape(4.dp))
                            .padding(horizontal = lego_design_spacing_s, vertical = lego_design_spacing_xxs)
                            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                invoiceClick(1)
                            }
                    )
                } else {
                    if (6 == dataBean?.orderMainInfoDTO?.orderStatus) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                        ) {
                            LegoText(
                                text = "发票状态",
                                attribute = lego_design_body_02_400,
                                color = lego_design_color_text_icon_black_1
                            )
                            LegoText(
                                text = "取消开票",
                                attribute = lego_design_body_02_400,
                                color = lego_design_color_text_icon_black_4,
                                modifier = Modifier.padding(start = lego_design_spacing_xs)
                            )
                        }
                    } else {
                        Row(modifier = Modifier.align(Alignment.CenterVertically)) {
                            LegoText(
                                text = "发票状态",
                                attribute = lego_design_body_02_400,
                                color = lego_design_color_text_icon_black_1
                            )

                            when (dataBean?.orderInvoiceDetailV2DTO?.appInvoiceStatusEnum) {
                                InvoiceEntity.InvoiceStatus.NOT_INVOICE.name -> {
                                    LegoText(
                                        text = "未申请开票",
                                        attribute = lego_design_body_02_400,
                                        color = lego_design_color_text_icon_black_4,
                                        modifier = Modifier.padding(start = lego_design_spacing_xs)
                                    )
                                }

                                InvoiceEntity.InvoiceStatus.APPLY_INVOICE.name -> {
                                    LegoText(
                                        text = "已申请开票",
                                        attribute = lego_design_body_02_400,
                                        color = lego_design_color_text_icon_black_4,
                                        modifier = Modifier.padding(start = lego_design_spacing_xs)
                                    )
                                }

                                InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE.name -> {
                                    LegoText(
                                        text = "开票中",
                                        attribute = lego_design_body_02_400,
                                        color = lego_design_color_text_icon_black_4,
                                        modifier = Modifier.padding(start = lego_design_spacing_xs)
                                    )
                                }

                                InvoiceEntity.InvoiceStatus.PROCESSED_INVOICE.name -> {
                                    LegoText(
                                        text = "已开票",
                                        attribute = lego_design_body_02_400,
                                        color = lego_design_color_text_icon_black_4,
                                        modifier = Modifier.padding(start = lego_design_spacing_xs)
                                    )
                                }

                                InvoiceEntity.InvoiceStatus.NO_OPEN_INVOICE.name -> {
                                    LegoText(
                                        text = "不可开票",
                                        attribute = lego_design_body_02_400,
                                        color = lego_design_color_text_icon_black_4,
                                        modifier = Modifier.padding(start = lego_design_spacing_xs)
                                    )
                                }

                                InvoiceEntity.InvoiceStatus.ZERO_AMOUNT_NO_OPEN_INVOICE.name -> {
                                    if (0.0 < (dataBean?.orderMainInfoDTO?.tradeAmount ?: "0.0").toDouble()) {
                                        LegoText(
                                            text = "未申请开票",
                                            attribute = lego_design_body_02_400,
                                            color = lego_design_color_text_icon_black_4,
                                            modifier = Modifier.padding(start = lego_design_spacing_xs)
                                        )
                                    } else {
                                        LegoText(
                                            text = "可开票金额为0，不可开具发票",
                                            attribute = lego_design_body_02_400,
                                            color = lego_design_color_text_icon_black_4,
                                            modifier = Modifier.padding(start = lego_design_spacing_xs)
                                        )
                                    }
                                }

                                InvoiceEntity.InvoiceStatus.CANCEL_INVOICE.name -> {
                                    LegoText(
                                        text = "取消开票",
                                        attribute = lego_design_body_02_400,
                                        color = lego_design_color_text_icon_black_4,
                                        modifier = Modifier.padding(start = lego_design_spacing_xs)
                                    )
                                }
                            }
                        }

                        when (dataBean?.orderInvoiceDetailV2DTO?.appInvoiceStatusEnum) {
                            InvoiceEntity.InvoiceStatus.ZERO_AMOUNT_NO_OPEN_INVOICE.name -> {
                                if (0.0 < (dataBean?.orderMainInfoDTO?.tradeAmount ?: "0.0").toDouble()) {
                                    LegoText(
                                        text = "申请开票",
                                        attribute = lego_design_body_02_400,
                                        color = lego_design_color_text_icon_black_1,
                                        modifier = Modifier
                                            .border(width = 0.5.dp, color = lego_design_color_line_gray_1, shape = RoundedCornerShape(4.dp))
                                            .padding(horizontal = lego_design_spacing_s, vertical = lego_design_spacing_xxs)
                                            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                                invoiceClick(1)
                                            }
                                    )
                                }
                            }

                            InvoiceEntity.InvoiceStatus.NOT_INVOICE.name -> {
                                LegoText(
                                    text = "申请开票",
                                    attribute = lego_design_body_02_400,
                                    color = lego_design_color_text_icon_black_1,
                                    modifier = Modifier
                                        .border(width = 0.5.dp, color = lego_design_color_line_gray_1, shape = RoundedCornerShape(4.dp))
                                        .padding(horizontal = lego_design_spacing_s, vertical = lego_design_spacing_xxs)
                                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                            invoiceClick(1)
                                        }
                                )
                            }

                            InvoiceEntity.InvoiceStatus.APPLY_INVOICE.name -> {
                                LegoText(
                                    text = "修改发票",
                                    attribute = lego_design_body_02_400,
                                    color = lego_design_color_text_icon_black_1,
                                    modifier = Modifier
                                        .border(width = 0.5.dp, color = lego_design_color_line_gray_1, shape = RoundedCornerShape(4.dp))
                                        .padding(horizontal = lego_design_spacing_s, vertical = lego_design_spacing_xxs)
                                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                            invoiceClick(2)
                                        }
                                )
                            }

                            InvoiceEntity.InvoiceStatus.PROCESSING_INVOICE.name -> {
                                LegoText(
                                    text = "发票详情",
                                    attribute = lego_design_body_02_400,
                                    color = lego_design_color_text_icon_black_1,
                                    modifier = Modifier
                                        .border(width = 0.5.dp, color = lego_design_color_line_gray_1, shape = RoundedCornerShape(4.dp))
                                        .padding(horizontal = lego_design_spacing_s, vertical = lego_design_spacing_xxs)
                                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                            invoiceClick(3)
                                        }
                                )
                            }

                            InvoiceEntity.InvoiceStatus.PROCESSED_INVOICE.name -> {
                                LegoText(
                                    text = "发票详情",
                                    attribute = lego_design_body_02_400,
                                    color = lego_design_color_text_icon_black_1,
                                    modifier = Modifier
                                        .border(width = 0.5.dp, color = lego_design_color_line_gray_1, shape = RoundedCornerShape(4.dp))
                                        .padding(horizontal = lego_design_spacing_s, vertical = lego_design_spacing_xxs)
                                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                                            invoiceClick(3)
                                        }
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .padding(top = lego_design_spacing_xs)
                    .fillMaxWidth()
                    .background(color = Color.White)
                    .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegoText(
                    text = "订单编号",
                    attribute = lego_design_body_02_400,
                    color = lego_design_color_text_icon_black_1
                )
                LegoText(
                    text = dataBean?.orderMainInfoDTO?.orderCode ?: "",
                    attribute = lego_design_body_02_400,
                    color = lego_design_color_text_icon_black_4
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color.White)
                    .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegoText(
                    text = "下单时间",
                    attribute = lego_design_body_02_400,
                    color = lego_design_color_text_icon_black_1
                )
                LegoText(
                    text = dataBean?.orderMainInfoDTO?.createTime ?: "",
                    attribute = lego_design_body_02_400,
                    color = lego_design_color_text_icon_black_4
                )
            }

            Spacer(
                modifier = Modifier
                    .height(lego_design_spacing_xs)
                    .background(color = Color(0xFFFAFAFA))
            )

            if (true == dataBean?.orderPayInfoV2DTO?.payMethodName?.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.White)
                        .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegoText(
                        text = "支付方式",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_1
                    )

                    LegoText(
                        text = dataBean?.orderPayInfoV2DTO?.payMethodName ?: "",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_4
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color.White)
                    .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegoText(
                    text = "消耗积分",
                    attribute = lego_design_body_02_400,
                    color = lego_design_color_text_icon_black_1
                )
                LegoText(
                    text = "${(dataBean?.orderMainInfoDTO?.consumeIntegralAmount ?: 0.0).automaticallyOmitDecimalPlaces()}积分",
                    attribute = lego_design_body_02_400,
                    color = lego_design_color_text_icon_black_4
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color.White)
                    .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegoText(
                    text = "运费",
                    attribute = lego_design_body_02_400,
                    color = lego_design_color_text_icon_black_1
                )
                Row {
                    LegoText(
                        text = "¥",
                        attribute = lego_design_price_05_600,
                        color = lego_design_color_text_icon_black_1,
                        modifier = Modifier
                            .padding(end = lego_design_spacing_xxs, top = 1.dp)
                            .align(Alignment.CenterVertically)
                    )
                    LegoText(
                        text = String.format("%.2f", dataBean?.orderMainInfoDTO?.freightAmount ?: 0.0),
                        attribute = lego_design_price_04_600,
                        color = lego_design_color_text_icon_black_1
                    )
                }
            }

            //是否显示"需支付"或者"实际支付",
            val isShowPay = if (1 == orderStatus) {
                true
            } else {
                if (orderStatus != 6) {
                    //非取消订单
                    true
                } else {
                    // 取消订单 已经支付需要展示
                    if (dataBean?.orderMainInfoDTO?.showRefundInfo == true) {
                        true
                    } else {
                        false
                    }
                }
            }
            if (isShowPay) {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = lego_design_color_line_gray_2,
                    modifier = Modifier
                        .background(color = Color.White)
                        .padding(horizontal = lego_design_spacing_m)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.White)
                        .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegoText(
                        text = if (1 == orderStatus) "需支付" else "实际支付",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_1
                    )
                    Row {
                        LegoText(
                            text = "¥",
                            attribute = lego_design_price_05_600,
                            color = lego_design_color_text_icon_brand_tertiary,
                            modifier = Modifier
                                .padding(end = lego_design_spacing_xxs)
                                .align(Alignment.CenterVertically)
                        )
                        LegoText(
                            text = String.format("%s", BigDecimalUtils.formatPrice(dataBean?.orderMainInfoDTO?.tradeAmount)),
                            attribute = lego_design_price_04_600,
                            color = lego_design_color_text_icon_brand_tertiary
                        )
                    }
                }
            }

//            if (6 == orderStatus && !(null == dataBean?.orderPayInfoV2DTO || 3 == dataBean?.orderPayInfoV2DTO?.payStatus)) {
            val isShowRefundInfo = dataBean?.orderMainInfoDTO?.showRefundInfo
            if (isShowRefundInfo != null && isShowRefundInfo) {
                /* 未支付情况下取消 */
                Spacer(modifier = Modifier.height(lego_design_spacing_xs))

                /* 实际退回积分 */
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.White)
                        .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegoText(
                        text = "实际退回积分",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_1
                    )
                    LegoText(
                        text = "${(dataBean?.orderMainInfoDTO?.consumeIntegralAmount ?: 0.0).automaticallyOmitDecimalPlaces()}积分",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_4
                    )
                }

                /* 实际退款金额 */
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.White)
                        .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegoText(
                        text = "实际退款金额",
                        attribute = lego_design_body_02_400,
                        color = lego_design_color_text_icon_black_1
                    )
                    Row {
                        LegoText(
                            text = "¥",
                            attribute = lego_design_price_05_600,
                            color = lego_design_color_text_icon_brand_tertiary,
                            modifier = Modifier
                                .padding(end = lego_design_spacing_xxs)
                                .align(Alignment.CenterVertically)
                        )
                        LegoText(
                            text = String.format("%.2f", dataBean?.orderMainInfoDTO?.afterSaleRefundAmount ?: 0.0),
                            attribute = lego_design_price_04_600,
                            color = lego_design_color_text_icon_brand_tertiary,
                        )
                    }
                }

                var toggle by remember { mutableStateOf(false) }

                if (toggle) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(color = Color.White)
                            .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LegoText(
                            text = "积分到期时间",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_1
                        )
                        LegoText(
                            text = "${dataBean?.orderMainInfoDTO?.expireTime}",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_4
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.White)
                        .padding(vertical = lego_design_spacing_s, horizontal = lego_design_spacing_m)
                        .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                            toggle = !toggle
                        },
                    horizontalArrangement = Arrangement.End
                ) {
                    if (toggle) {
                        LegoText(
                            text = "收起",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_1,
                            modifier = Modifier.padding(end = lego_design_spacing_xxs)
                        )

                        Icon(
                            imageVector = Lego.Default.ChevronUp(),
                            contentDescription = null,
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.CenterVertically)
                        )
                    } else {
                        LegoText(
                            text = "展开",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_1,
                            modifier = Modifier.padding(end = lego_design_spacing_xxs)
                        )

                        Icon(
                            imageVector = Lego.Default.ChevronDown(),
                            contentDescription = null,
                            modifier = Modifier
                                .size(16.dp)
                                .align(Alignment.CenterVertically)
                        )
                    }
                }
            }
        }
    }
}

internal class IntegralOrderDetailPropertiesViewModel : ViewModel() {

    val dataBean = mutableStateOf<OrderDetailV2lResponseX.DataBean?>(null)

    fun updateDataBean(dataBean: OrderDetailV2lResponseX.DataBean) {
        this.dataBean.value = dataBean
        updateOrderStatus(dataBean.orderMainInfoDTO.orderStatus)
    }

    val orderStatus = mutableIntStateOf(0)

    private fun updateOrderStatus(orderStatus: Int) {
        this.orderStatus.value = orderStatus
    }
}

@Preview
@Composable
private fun IntegralOrderDetailPropertiesPreview() {
    IntegralOrderDetailPropertiesComponent(modifier = Modifier.fillMaxWidth()) {

    }
}