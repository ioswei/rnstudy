package com.sisyphe.app.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.component.LegoActionBar
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_title_03_500
import com.sisyphe.devtools.DevTools
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

@Route(path = Router.ActivityScope.reactIndexActivity)
class ReactEntranceActivity : ComponentActivity() {

    data class ReactNativeModuleData(
        val pageName: String,
        val route: String,
        val moduleName: String
    )

    private val reactNativeList = arrayListOf(
        ReactNativeModuleData(
            pageName = "关于我们页面",
            route = Router.ReactNativeScope.ABOUT_US,
            moduleName = "AboutUsView"
        ),
        ReactNativeModuleData(
            pageName = "新增地址页面",
            route = Router.ReactNativeScope.ADD_ADDRESS,
            moduleName = "AddAddressView"
        ),
        ReactNativeModuleData(
            pageName = "帮助与反馈",
            route = Router.ReactNativeScope.HELP_FEED_BACK,
            moduleName = "HelpFeedBack"
        ),
        ReactNativeModuleData(
            pageName = "调试页面",
            route = Router.ReactNativeScope.DEBUG_SCREEN,
            moduleName = "ReactNative"
        ),
        ReactNativeModuleData(
            pageName = "积分商品",
            route = Router.ReactNativeScope.INTEGRAL_PRODUCT_LIST,
            moduleName = "IntegralProductList"
        ),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            window.statusBarColor = ContextCompat.getColor(this, com.sisyphe.mobile.R.color.color_47a8f8)
            Scaffold(
                topBar = {
                    LegoActionBar(
                        title = "ReactNative索引页",
                        navigationImageVector = Lego.Default.ArrowLeft(),
                        navigationIconColor = Color.White,
                        titleColor = Color.White,
                        navigationClick = {
                            finish()
                        },
                        backgroundColor = Color(0xFF47A8F8)
                    )
                }
            ) {
                LazyColumn(
                    modifier = Modifier
                        .padding(it)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 30.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Button(
                            onClick = {
                                DevTools.openSelfNavigation(context = this@ReactEntranceActivity)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF5722),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth(),
                        ) {
                            LegoText(
                                text = "自导航页面",
                                attribute = lego_design_title_03_500,
                                color = lego_design_color_text_icon_white_1
                            )
                        }
                    }
                    itemsIndexed(reactNativeList) { _, item ->
                        Button(
                            onClick = {
                                ARouter.getInstance().build(item.route)
                                    .withString(CommonConstant.BundleKey.MODULE_NAME, item.moduleName)
                                    .navigation()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF47A8F8),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth(),
                        ) {
                            LegoText(
                                text = item.pageName,
                                attribute = lego_design_title_03_500,
                                color = lego_design_color_text_icon_white_1
                            )
                        }
                    }
                }
            }
        }
    }
}