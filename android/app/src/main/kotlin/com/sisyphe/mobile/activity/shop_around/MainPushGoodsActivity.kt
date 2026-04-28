package com.sisyphe.mobile.activity.shop_around

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.facade.annotation.Route
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_03_400
import com.sisyphe.framework.setNavigatorBarColor
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

/**
 * 主推商品
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.mainPushGoodsActivity, name = "主推商品")
class MainPushGoodsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)
        setNavigatorBarColor(R.color.color_f5f5f5)

        setContent {
            MainPushGoodsContent()
        }
    }


    @Composable
    fun MainPushGoodsContent() {
        //tabBar标题栏数据
        val pagerState = rememberPagerState(initialPage = 0) {
            2
        }

        val tabBarList = mutableListOf(
            "新品上架",
            "门店畅销",
        )

        Column(modifier = Modifier.fillMaxSize()) {

            Box(modifier = Modifier.padding(top = 44.dp)) {
                LegoText("主推商品", attribute = lego_design_body_03_400)
            }


//            LegoTabBar(
//                tabBarList = tabBarList
//
//            )


//            LazyGridDragAndDropDemo()

            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 2,
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color.Green),
            ) { pageIndex ->
                MainPushGoodsActivityItem(pageIndex)
            }
        }
    }


    @Composable
    fun MainPushGoodsActivityItem(pageIndex: Int) {
        Box(
            modifier = Modifier
                .background(
                    color = if (pageIndex == 0) {
                        Color.White
                    } else {
                        Color.Red
                    }
                )
                .fillMaxSize()
        ) {

        }
    }

}