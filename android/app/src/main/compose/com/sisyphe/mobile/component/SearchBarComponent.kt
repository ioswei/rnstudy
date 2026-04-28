package com.sisyphe.mobile.component

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.viewModel.SearchViewModel
import com.lego.LegoSearchBox
import com.lego.LegoSearchBoxEventType
import com.lego.LegoSearchBoxType
import com.lego.basic.dpToPx
import com.lego.design.lego_design_spacing_s
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.mobile.activity.AnimeLocalViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.pick

@Composable
internal fun SearchBarComponent(
    animeLocalViewModel: AnimeLocalViewModel = viewModel(),
    searchLocalViewModel: SearchLocalViewModel = viewModel(),
    onScanClickListener: () -> Unit
) {
    /* 最大滚动阈值，用于渐变搜索框和搜索按钮 */
    val maxScrollableSearchHeight = 90.dp.dpToPx()
    val scrollOffset by remember { animeLocalViewModel.scrollOffset }
    var searchPercent by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(key1 = scrollOffset) {
        searchPercent = (scrollOffset / maxScrollableSearchHeight).coerceIn(0f..1f)
    }

    searchLocalViewModel.tag.observeAsState()

    val wheelList = remember { searchLocalViewModel.wheelList }

    Box(
        modifier = Modifier
            .padding(top = lego_design_spacing_xs)
            .fillMaxWidth()
            .padding(horizontal = lego_design_spacing_s)
            .alpha((1f - searchPercent).coerceIn(0f..1f)),
        contentAlignment = Alignment.Center
    ) {
        LegoSearchBox(
            eventType = LegoSearchBoxEventType.Click,
            marquees = wheelList,
            onChange = { searchKey, _ ->
                searchLocalViewModel.updateCurrentWheel(searchKey)
            }
        ) { event, searchKey ->
            when (event) {
                LegoSearchBoxType.GoSearch -> {}
                LegoSearchBoxType.Search -> {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.searchChildrenActivity)
                        .withString(CommonConstant.BundleKey.SEARCH_SHADING, searchKey)
                        .withString(CommonConstant.BundleKey.SOURCE_FROM_ROUTER, Router.ActivityScope.animeDetailActivity)
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, "动漫馆页")
                        .navigation()
                }

                LegoSearchBoxType.Scan -> {
                    onScanClickListener()
                }
            }
        }
    }
}

internal class SearchLocalViewModel(application: Application) : SearchViewModel(application) {

    val tag = MediatorLiveData<String>().apply {
        addSource(getShadingByChannelOfLiveData) { response ->
            when (response) {
                is CacheWrapResponse.Error -> {}
                is CacheWrapResponse.Cache -> {
                    val wheelList = response.cacheResponse?.data?.pick { it.shadingKey } ?: arrayListOf()
                    updateWheelList(wheelList)
                }
            }
        }
    }

    val wheelList = mutableStateListOf("搜动漫")

    private fun updateWheelList(wheelList: List<String>) {
        this.wheelList.clear()
        this.wheelList.addAll(wheelList)
    }

    val currentWheel = mutableStateOf("搜动漫")

    fun updateCurrentWheel(currentWheel: String) {
        this.currentWheel.value = currentWheel
    }

}