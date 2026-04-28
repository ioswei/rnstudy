package com.sisyphe.mobile.activity.shop_around.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ShopAroundViewModel
import com.sisyphe.gaea.pojo.request.ShopAroundDiscountRequest
import com.sisyphe.gaea.pojo.response.ShopAroundDetailQueryResponse.ShopAroundDetailQueryEntity.CouponActivityEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 可用优惠券
 */
open class ShopAroundCouponViewModel(application: Application) : ShopAroundViewModel(application) {


    var listData = mutableStateListOf<CouponActivityEntity>()


    var isListCanLoadMore = mutableStateOf(true)

    /**
     * 当前是正在刷新
     */
    var inRefreshing = mutableStateOf(false)

    /**
     * 当前正在上拉加载更多
     */
    var inLoadMore = mutableStateOf(false)

    /**
     * 分页数量
     */
    private var nowChoosePageIndexData = 1

    var hasGetData = mutableStateOf(false)


    var stationCode: String = ""


    /**
     * 刷新列表数据
     */
    fun refreshData() {
        nowChoosePageIndexData = 1
        isListCanLoadMore.value = true
        hasGetData.value = false
        getStoreAvailableCouponPagForCompose(
            ShopAroundDiscountRequest(
                stationCode = stationCode,
                pageNum = 1,
            )
        )
    }


    fun loadMoreData() {
        nowChoosePageIndexData += 1
        getStoreAvailableCouponPagForCompose(
            ShopAroundDiscountRequest(
                stationCode = stationCode,
                pageNum = nowChoosePageIndexData,
            )
        )
    }


    /**
     * 请求列表数据
     */
    val getStoreAvailableCouponPagTag = MediatorLiveData<Unit>().apply {
        addSource(getStoreAvailableCouponPagOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {

                }

                is RemoteWrapResponse.Success -> {
                    hasGetData.value = true
                    response.response?.data?.records?.let {

                        if (it.size < 10) {
                            isListCanLoadMore.value = false
                        }

                        if (nowChoosePageIndexData == 1) {
                            listData.clear()
                        }
                        listData.addAll(it.toList())
                    }
                }
            }
        }
    }

    val nowCount = mutableStateOf(0L)

    // 启动全局计时器
    fun startGlobalTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000) // 每秒更新一次
                nowCount.value += 1
            }
        }
    }
}