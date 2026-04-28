package com.sisyphe.mobile.components

import androidx.compose.runtime.Composable
import com.sisyphe.mobile.viewModel.IndexViewModel

//private val guideComposeUtilList = mutableListOf<GuideComposeUtil>()

//fun guideComposeUtil(id: String): GuideComposeUtil {
//    return guideComposeUtilList.find {
//        it.id == id
//    } ?: run {
//        GuideComposeUtil(id).apply {
//            guideComposeUtilList.add(this)
//        }
//    }
//}

/**
 * 方案二样式处理工具类
 */
//class GuideComposeUtil(val id: String = "") {
//    fun setScrollListening(view: View, indexViewModel: IndexViewModel, cartType: String) {
//        //此处处理页长按引导显示逻辑
//        val itemView = view
//        val halfHeight = itemView.height / 2
//        val rangeHigh = screenHeight - screenHeight * 0.4
//        val rangeLow = screenHeight * 0.3
//        if (indexViewModel.recyclerViewScrollState == RecyclerView.SCROLL_STATE_IDLE) {
//            val location = IntArray(2)
//            itemView.getLocationOnScreen(location)
//            val offsetY = location[1] + halfHeight
//            //显示返回
//            if (offsetY < rangeHigh && offsetY > rangeLow) {
//                indexViewModel.isGuideShow = true
//                indexViewModel.currentItemType = cartType
//            }
//        }
//    }
//}

/**
 * 方案二样式
 */
@Composable
fun GuideComposeTwo(
    indexViewModel: IndexViewModel,
    cartType: String,
    itemIndex: Int,
    isSmallHeight: Boolean = false
) {
    //APP本次生命周期内只展示一次，在下次APP启动时该状态重置为false（但长按后重置失效）
//    if (!Poseidon.getBoolean(CommonConstant.SpKey.GUIDE_SIMILARITY_OVER_SHOW, true)) {
//        if (
//        //屏幕可显示范围内显示引导触发
//            itemIndex == 0//只处理第一条展示
//            && indexViewModel.isGuideShow
//            && !indexViewModel.allowGuideRecoveryShow//非出屏回收
//            && cartType == indexViewModel.currentItemType//判断当前item类型是精品新书/即将上架（解决Compose组件复用问题）
//        ) {
//            if (isSmallHeight) {
//                SimilarityGuideLowView(modifier = Modifier)
//            } else {
//                SimilarityGuideView(modifier = Modifier.padding(start = lego_design_spacing_s, top = lego_design_spacing_s))
//            }
//            indexViewModel.allowGuideRecoveryShow = true
//            indexViewModel.tickHideGuide()
//        }
//        if (
//        //滑出后被回收，重新滑回屏幕时显示
//            itemIndex == 0 //只处理第一条展示
//            && indexViewModel.allowGuideRecoveryShow// 允许滑出恢复时展示
//            && cartType == indexViewModel.currentItemType//判断当前item类型是精品新书/即将上架（解决Compose组件复用问题）
//        ) {
//            if (isSmallHeight) {
//                SimilarityGuideLowView(modifier = Modifier)
//            } else {
//                SimilarityGuideView(modifier = Modifier.padding(start = lego_design_spacing_s, top = lego_design_spacing_s))
//            }
//        }
//    }
}