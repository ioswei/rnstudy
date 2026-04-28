package com.sisyphe.gauge.selector

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_label_02_400
import com.lego.design.lego_design_label_03_400
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.lego.modifier.clickableNoInteraction
import com.sisyphe.framework.R
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.pojo.request.CalcPriceRequest
import com.sisyphe.gaea.pojo.response.GaugeSelectorDynNewResponse
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorNewViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router


/**
 * 优惠活动
 */

@Composable
fun GaugeSelectorActivity(gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()) {

    /**
     * 活动信息集合
     */
    val activityList = remember {
        gaugeSelectorViewModel.activityList
    }

    if (activityList.size > 0) {

        Column(modifier = Modifier.padding(bottom = lego_design_spacing_l)) {

            LegoText("优惠活动")

            Spacer(modifier = Modifier.height(12.dp))

            activityList.forEachIndexed { index, activityListEntity ->
                GaugeSelectorActivityItem(
                    index,
                    activityListEntity
                )
            }
        }
    }

}

@Composable
fun GaugeSelectorActivityItem(
    index: Int,
    activityListEntity: GaugeSelectorDynNewResponse.GaugeSelectorNewDynEntity.ActivityInfo.LocalActivityListEntity,
    gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()
) {
    gaugeSelectorViewModel.calcPriceTag.observeAsState()
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .padding(bottom = 12.dp)
            .height(28.dp)
            .clickableNoInteraction {
                if (activityListEntity.activityJoinStatus.value != "SELECTABLE") {
                    gaugeSelectorViewModel.activityList.forEach {
                        if (it.activityJoinStatus.value == "SELECTED") {
                            it.activityJoinStatus.value = "USABLE"
                        }
                    }
                    gaugeSelectorViewModel.activityList[index].activityJoinStatus.value = "SELECTED"
                    gaugeSelectorViewModel.activityCode.value = activityListEntity.activityCode
                    gaugeSelectorViewModel.nowCalculatePrice.value = ""
                    gaugeSelectorViewModel.calcPriceForCompose(
                        CalcPriceRequest(
                            activityCode = gaugeSelectorViewModel.activityCode.value,
                            quantity = gaugeSelectorViewModel.quantity.intValue,
                            skuCode = gaugeSelectorViewModel.nowChooseSku.value,
                            goodsTypeEnum = gaugeSelectorViewModel.goodsType.value,
                            activityType = gaugeSelectorViewModel.activityList[index].activityType
                        )
                    )
                } else {
                    Toast
                        .makeText(context, "暂不满足活动条件", Toast.LENGTH_SHORT)
                        .show()
                }
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {

//        Spacer(modifier = Modifier.width(lego_design_spacing_xs))

        // 选择按钮
        Image(
            painter = painterResource(
                when (activityListEntity.activityJoinStatus.value) {
                    "USABLE" -> {
                        R.drawable.lib_market_ic_preferential_unselect_red
                    }

                    "SELECTED" -> {
                        R.drawable.lib_market_ic_preferential_select_red
                    }

                    else -> {
                        R.drawable.lib_market_ic_preferential_disabled_red
                    }
                }
            ), ""
        )

        Spacer(modifier = Modifier.width(lego_design_spacing_xs))

        Row {
            //文案
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .background(
                        color = Color(0xffFFF2F2),
                        shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                    )
                    .padding(start = lego_design_spacing_s, end = lego_design_spacing_s),
                contentAlignment = Alignment.CenterStart
            ) {
                LegoText(
                    activityListEntity.activityCategoryName,
                    attribute = lego_design_label_02_400,
                    color = Color(0xffc50000)
                )
            }

            Row(
                modifier = Modifier
                    .background(Color.White)
                    .fillMaxHeight()
                    .border(
                        1.dp,
                        color = Color(0xffFFF2F2),
                        shape = RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp)
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Spacer(modifier = Modifier.width(lego_design_spacing_xs))

                Box(modifier = Modifier.weight(1f)) {
                    LegoText(
                        activityListEntity.showText,
                        attribute = lego_design_label_02_400,
                        color = Color(0xff000000),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                }

                if (activityListEntity.activityJoinStatus.value == "SELECTED") {
                    GaugeSelectorActivityChangeGift(activityListEntity)
                }

            }


        }
    }
}


/**
 * 更换赠品
 */
@Composable
fun GaugeSelectorActivityChangeGift(
    activityListEntity: GaugeSelectorDynNewResponse.GaugeSelectorNewDynEntity.ActivityInfo.LocalActivityListEntity,
    gaugeSelectorViewModel: GaugeSelectorNewViewModel = viewModel()
) {

    if (activityListEntity.activityCategory == "REACH_GIFT" || activityListEntity.activityCategory == "EACH_REACH_GIFT") {

        if (activityListEntity.activityJoinStatus.value != "SELECTABLE") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickableNoInteraction {

                    val goodsActivityEntity = GoodsActivityEntity()
                    goodsActivityEntity.activityCode = activityListEntity.activityCode
                    goodsActivityEntity.activityType = activityListEntity.activityType
                    goodsActivityEntity.conditionActivityType =
                        activityListEntity.activityCategory
                    goodsActivityEntity.visibleName = activityListEntity.showText
                    goodsActivityEntity.noStock = activityListEntity.giftClaimedOut
                    goodsActivityEntity.receive = activityListEntity.receive
                    val selectedGoods: ArrayList<ActivityGiftGoodsEntity> = arrayListOf()
                    activityListEntity.recGiftProductList.forEach {
                        val activityGiftGoodsEntity = ActivityGiftGoodsEntity()
                        activityGiftGoodsEntity.spuCode = it.spuCode
                        activityGiftGoodsEntity.skuCode = it.skuCode
                        activityGiftGoodsEntity.quantity = it.quantity
                        activityGiftGoodsEntity.giftTypeEnum = it.giftTypeEnum
                        selectedGoods.add(activityGiftGoodsEntity)
                    }
                    goodsActivityEntity.selectedGoods = selectedGoods

                    //默认选中的sku集合
                    val skuList: ArrayList<String> = arrayListOf()
                    activityListEntity.recGiftProductList.forEach {
                        skuList.add(it.skuCode)
                    }

                    ARouter.getInstance()
                        .build(Router.ActivityScope.giftsListActivity)
                        .withString(
                            CommonConstant.BundleKey.GOODS_SKU_CODE,
                            gaugeSelectorViewModel.nowChooseSku.value
                        )
                        .withBoolean(
                            CommonConstant.BundleKey.GOODS_IS_COMBO,
                            gaugeSelectorViewModel.isCombo.value
                        )
                        .withInt(
                            CommonConstant.BundleKey.GOODS_QUANTITY,
                            gaugeSelectorViewModel.quantity.intValue
                        )
                        .withStringArrayList(
                            CommonConstant.BundleKey.GOODS_CODES,
                            skuList
                        )
                        .withParcelable(
                            CommonConstant.BundleKey.GOODS_ACTIVITY,
                            goodsActivityEntity
                        )
                        .navigation()
                }) {
                LegoText(
                    if (!activityListEntity.giftClaimedOut) {
                        "更换赠品"
                    } else {
                        "赠品已领完"
                    }, attribute = lego_design_label_03_400, color = Color(0xffc50000)
                )
                Icon(
                    imageVector = Lego.Default.ChevronRight(),
                    contentDescription = null,
                    tint = Color(0xffC50000),
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }

}

