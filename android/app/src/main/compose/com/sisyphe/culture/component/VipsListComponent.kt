package com.sisyphe.culture.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.LegoExpandableText
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_text_icon_black_1
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.design.lego_design_title_serif_03_600
import com.lego.design.lego_design_title_serif_04_600
import com.sisyphe.culture.adapter.entity.VipsEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

@Composable
internal fun VipsListComponent(cultureVipsLocalViewModel: CultureVipsLocalViewModel) {
    val vipsList by cultureVipsLocalViewModel.vipsList.observeAsState(initial = arrayListOf())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(4.dp))
            .padding(lego_design_spacing_s),
    ) {
        LegoText(
            text = "活动嘉宾",
            attribute = lego_design_title_serif_03_600,
            color = lego_design_color_text_icon_black_1
        )

        vipsList.forEach {
            VipsItemComponent(vipsEntity = it)
        }
    }
}

@Composable
internal fun VipsItemComponent(vipsEntity: VipsEntity) {
    Column(
        modifier = Modifier
            .padding(top = lego_design_spacing_s + lego_design_spacing_m)
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = arrayListOf(
                        Color(0xFFF7F7F7),
                        Color(0x1AF7F7F7),
                    )
                ),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                if (VipsEntity.VipType.VIP_AUTHOR == vipsEntity.vipType) {
                    ARouter
                        .getInstance()
                        .build(Router.ActivityScope.authorDetail)
                        .withString(CommonConstant.BundleKey.AUTHOR_CODE, vipsEntity.id)
                        .navigation()
                }
            }
    ) {
        Row(
            modifier = Modifier
                .padding(start = lego_design_spacing_m)
                .offset(y = -lego_design_spacing_m)
        ) {
            LegoImage(
                model = vipsEntity.imgUrl,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.FillBounds,
            )

            ConstraintLayout(modifier = Modifier.align(Alignment.Bottom)) {
                val (title, indicator) = createRefs()
                var titleHeight by remember { mutableStateOf(0.dp) }
                val density = LocalDensity.current

                LegoText(
                    text = vipsEntity.vipName,
                    attribute = lego_design_title_serif_04_600,
                    color = Color(0xFF333333),
                    modifier = Modifier
                        .padding(start = lego_design_spacing_xs, bottom = lego_design_spacing_xs)
                        .constrainAs(title) {
                            top.linkTo(parent.top)
                            start.linkTo(parent.start)
                            bottom.linkTo(parent.bottom)
                        }
                        .onGloballyPositioned {
                            with(density) {
                                titleHeight = it.size.height.toDp()
                            }
                        }
                )

                if (VipsEntity.VipType.VIP_AUTHOR == vipsEntity.vipType) {
                    Box(
                        modifier = Modifier
                            .height(titleHeight)
                            .constrainAs(indicator) {
                                baseline.linkTo(title.baseline)
                                start.linkTo(title.end)
                            }
                            .padding(top = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Lego.Default.ArrowRight(),
                            contentDescription = null,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .padding(horizontal = lego_design_spacing_m)
                .padding(bottom = lego_design_spacing_m)
                .offset(y = -lego_design_spacing_xs)
        ) {
            LegoExpandableText(
                text = vipsEntity.description,
                collapsedMaxLine = 3,
            )
        }
    }
}

@Preview
@Composable
fun Preview() {
    VipsItemComponent(
        vipsEntity = VipsEntity(
            vipName = "冉丽",
            description = "但我必须向你解释这一切谴责快乐和赞美痛苦的错误想法是但我必须向你解释这一切谴责快乐和赞美痛苦的错误想法是但我必须向你解释这一切谴责快乐和赞美痛苦的错误想法是",
            imgUrl = "https://c-ssl.duitang.com/uploads/item/201807/03/20180703194249_ZNGcP.jpeg",
        )
    )
}

internal class CultureVipsLocalViewModel : ViewModel() {

    var vipsList = MutableLiveData<ArrayList<VipsEntity>>()

    fun insertVipsList(vipsList: List<VipsEntity>) {
        val currentList = this.vipsList.value ?: arrayListOf()
        currentList.clear()
        vipsList.forEach {
            currentList.add(it)
        }

        this.vipsList.value = currentList
    }
}