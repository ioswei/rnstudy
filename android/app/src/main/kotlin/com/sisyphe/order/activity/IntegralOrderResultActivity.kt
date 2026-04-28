package com.sisyphe.order.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.lego.basic.LegoText
import com.lego.button.LegoOutLineButton
import com.lego.button.LegoOutLineButtonStyle
import com.lego.component.LegoActionBar
import com.lego.design.Lego
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_spacing_xxl
import com.lego.design.lego_design_title_01_500
import com.poseidon.Poseidon
import com.sisyphe.framework.actualWidth
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.user.activity.integral.view.ShoppingBagDialogFragment.IntegralCheckList
import com.sisyphe.user.activity.integral.view.ShoppingBagDialogFragment.IntegralCheckList.IntegralCheckStatus
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.integralOrderResultActivity, name = "积分兑换结果页")
@AndroidEntryPoint
class IntegralOrderResultActivity : ComponentActivity() {

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    lateinit var orderCode: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //清除保存购物车逻辑
        Poseidon.putObject(CommonConstant.SpKey.SHOPPING_BAG_RECORD_SELECT_STATE, IntegralCheckList(arrayListOf(IntegralCheckStatus())))
        ARouter.getInstance().inject(this)

        setContent {
            val systemUiController = rememberSystemUiController()
            systemUiController.setStatusBarColor(
                color = Color.White,
                darkIcons = !isSystemInDarkTheme()
            )

            Scaffold(
                topBar = {
                    LegoActionBar(
                        title = "积分兑换",
                        navigationImageVector = Lego.Default.CloseRegular(),
                        navigationIconColor = Color.Black,
                        titleColor = Color.Black,
                        titleSize = 16.sp,
                        backgroundColor = Color.White,
                        navigationClick = { finish() }
                    )
                }
            ) {
                IntegralOrderResultComponent(modifier = Modifier.padding(it), orderCode = orderCode) {
                    finish()
                }
            }
        }
    }
}

@Composable
private fun IntegralOrderResultComponent(modifier: Modifier = Modifier, orderCode: String, finishBlock: () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = Color.White),
    ) {
        Icon(
            imageVector = Lego.Filled.CheckCircle(),
            contentDescription = null,
            tint = Color(0xFF289551),
            modifier = Modifier
                .padding(top = 48.dp.actualWidth())
                .size(72.dp.actualWidth())
                .align(Alignment.CenterHorizontally)
        )

        LegoText(
            text = "兑换成功",
            attribute = lego_design_title_01_500,
            color = lego_design_color_text_icon_black_1,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = lego_design_spacing_m)
        )

        LegoText(
            text = "兑换成功，可前往兑换记录查看~",
            attribute = lego_design_body_02_400,
            color = lego_design_color_text_icon_black_3,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = lego_design_spacing_xs)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = lego_design_spacing_xxl),
            horizontalArrangement = Arrangement.Center
        ) {
            LegoOutLineButton(
                style = LegoOutLineButtonStyle.STYLE_TWO,
                contentStr = "返回积分商城",
                modifier = Modifier

            ) {
                finishBlock()
            }

            Spacer(modifier = Modifier.width(lego_design_spacing_xs))

            LegoOutLineButton(
                contentStr = "\u3000查看订单\u3000",
                modifier = Modifier
            ) {
                ARouter.getInstance()
                    .build(Router.ActivityScope.integralOrderDetailActivity)
                    .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                    .navigation()
            }
        }
    }
}

@Preview
@Composable
private fun IntegralOrderResultComponentPreview() {
    IntegralOrderResultComponent(orderCode = "") {

    }
}