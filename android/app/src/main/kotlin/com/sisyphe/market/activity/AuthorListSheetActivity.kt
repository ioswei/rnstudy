package com.sisyphe.market.activity

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_03_500
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_title_03_500

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.gaea.pojo.response.CommoditySalePropertiesEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@Route(path = Router.ActivityScope.authorListSheet, name = "专供rn实现多作者弹窗")
class AuthorListSheetActivity : AppCompatActivity() {

    @Autowired(name = "title")
    @JvmField
    var dialogTitle: String? = null

    @Autowired(name = "list")
    @JvmField
    var authorListStr: String? = null

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        if (true == authorListStr?.isNotEmpty()) {
            val authorList = jsonInit().decodeFromString<List<CommoditySalePropertiesEntity.CommodityAuthorEntity>>(authorListStr!!)

            setContent {
                ModalBottomSheet(
                    onDismissRequest = {
                        finish()
                    },
                    dragHandle = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .background(color = Color.White, shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                .padding(horizontal = lego_design_spacing_m)
                        ) {
                            LegoText(
                                text = dialogTitle ?: "作者",
                                attribute = lego_design_title_03_500,
                                color = lego_design_color_text_icon_black_1,
                                modifier = Modifier.align(Alignment.Center)
                            )

                            IconButton(
                                onClick = {
                                    finish()
                                },
                                modifier = Modifier
                                    .size(24.dp)
                                    .align(Alignment.CenterEnd)
                            ) {
                                Icon(
                                    imageVector = Lego.Default.CloseRegular(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(color = Color.White)
                            .padding(horizontal = lego_design_spacing_m),
                        contentPadding = PaddingValues(vertical = lego_design_spacing_s),
                        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_m)
                    ) {
                        items(authorList) { commodityAuthorEntity ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        ARouter
                                            .getInstance()
                                            .build(Router.ActivityScope.authorDetail)
                                            .withString(CommonConstant.BundleKey.AUTHOR_CODE, commodityAuthorEntity.code)
                                            .navigation()
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                LegoText(
                                    text = commodityAuthorEntity.name,
                                    attribute = lego_design_label_03_500,
                                    color = lego_design_color_text_icon_black_1
                                )

                                Icon(
                                    imageVector = Lego.Default.ArrowRight(),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = lego_design_color_text_icon_black_4
                                )
                            }
                        }

                        item {
                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            )
                        }
                    }
                }
            }
        } else {
            toast("作者不能为空")
        }
    }
}