package com.sisyphe.mobile.viewModel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MediatorLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.HeavyDetailViewModel
import com.sisyphe.gaea.pojo.response.ExclusiveBannerEntityResponse
import com.sisyphe.gaea.pojo.response.IndexPagerEntityResponse.IndexPagerEntity
import com.sisyphe.gaea.pojo.response.PagerEntityExclusiveRequest
import com.sisyphe.gaea.pojo.response.PagerEntityRequest

/**
 * 独家专享
 */
class HeavyAggregateExclusiveModel(application: Application) : HeavyDetailViewModel(application) {

    /**
     * 当前是正在刷新
     */
    var inExclusiveSpecialRefreshing = mutableStateOf(false)

    /**
     * 当前正在上拉加载更多
     */
    var inExclusiveSpecialLoadMore = mutableStateOf(false)

    /**
     * 当前分页值
     */
    private var nowChooseIndex = 1

    /**
     * 是还有加载更多数据
     */
    var hasMoreData = mutableStateOf(true)

    /**
     * 当前顶部tab index
     */
    var nowChooseTabIndex = mutableIntStateOf(0)

    /**
     * 顶部标题
     */
    var topTitleList: MutableList<String> = mutableStateListOf()
    private var topTitleCodeList: MutableList<String> = mutableStateListOf()

    /**
     * 当前是否请求完成顶部标题
     */
    var nowRequestTabDataHasDone = mutableStateOf(false)

    /**
     * 最后一次选择的tab位置
     */
    var lastChooseTabIndex = mutableStateOf(-1)

    /**
     * 重磅小图列表
     */
    val exclusiveSmallList = mutableStateListOf<IndexPagerEntity>()

    /**
     * 重磅大图列表
     */
    val exclusiveBigList = mutableStateListOf<ExclusiveBannerEntityResponse.ExclusiveBannerEntity>()

    var hasRequestSmallData = mutableStateOf(false)

    var hasRequestBigData = mutableStateOf(false)


    /**
     * 清除全部数据
     */
    fun cleanData() {
        nowChooseIndex = 1
        exclusiveSmallList.clear()
        exclusiveBigList.clear()
        hasRequestSmallData.value = false
        hasRequestBigData.value = false
    }


    /**
     * 请求独家专享tabBar
     */
    val tabBarTag: MediatorLiveData<Unit> = MediatorLiveData<Unit>().apply {
        addSource(
            doGetExclusiveSpecialTabListOfLiveData
        ) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    Log.d("tabBarTag", "tabBarTag=" + response.response.toString())
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        topTitleList.clear()
                        topTitleCodeList.clear()
                        topTitleList.add("全部")
                        topTitleCodeList.add("")
                        topTitleList.add("编辑推荐")
                        topTitleCodeList.add("")
                        if (it.size > 0) {
                            it.forEach { bean ->
                                topTitleList.add(bean.categoryName)
                                topTitleCodeList.add(bean.categoryCode)
                            }
                        }
                        nowRequestTabDataHasDone.value = true
                    }
                }
            }
        }
    }


    /**
     * 请求独家专享大图
     */
    val bigCardTag: MediatorLiveData<Unit> = MediatorLiveData<Unit>().apply {
        addSource(
            doGetExclusiveSpecialBListOfLiveData
        ) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                }

                is RemoteWrapResponse.Success -> {

                    if (!hasRequestBigData.value) {
                        hasRequestBigData.value = true
                    }

                    if (nowChooseTabIndex.value == 1) {
                        inExclusiveSpecialRefreshing.value = false
                        inExclusiveSpecialLoadMore.value = false
                    }

                    response.response?.data?.apply {
                        exclusiveBigList.addAll(this.records)

                        if (nowChooseTabIndex.value == 1) {
                            if (this.hasNextPage) {
                                nowChooseIndex += 1
                            }
                            hasMoreData.value = this.hasNextPage
                        }
                    }
                }
            }
        }
    }


    /**
     * 请求独家专享小图
     */
    val smallCardTag: MediatorLiveData<Unit> = MediatorLiveData<Unit>().apply {
        addSource(
            doGetExclusiveSpecialSListOfLiveData
        ) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    Log.d("ss", "smallCardTag=" + response.response.toString())
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        if (!hasRequestSmallData.value) {
                            hasRequestSmallData.value = true
                        }

                        exclusiveSmallList.addAll(this.records)
                        inExclusiveSpecialLoadMore.value = false
                        inExclusiveSpecialRefreshing.value = false
                        if (this.hasNextPage) {
                            nowChooseIndex += 1
                        }
                        hasMoreData.value = this.hasNextPage
                    }
                }
            }
        }
    }


    fun requestData(nowChooseTabIndex: Int) {
        when (nowChooseTabIndex) {
            //全部显示
            0 -> {
                doGetExclusiveSpecialSListForCompose(
                    PagerEntityExclusiveRequest(
                        pageNum = nowChooseIndex,
                        categoryFullCode = null
                    )
                )

                //顶部只显示一次，不触发加载更多逻辑
                if (nowChooseIndex == 1) {
                    doGetExclusiveSpecialBListForCompose(
                        PagerEntityRequest(1)
                    )
                }
            }
            //编辑推荐
            1 -> {
                doGetExclusiveSpecialBListForCompose(PagerEntityRequest(nowChooseIndex))
            }
            //小列表展示
            else -> {
                doGetExclusiveSpecialSListForCompose(
                    PagerEntityExclusiveRequest(
                        pageNum = nowChooseIndex,
                        categoryFullCode = topTitleCodeList[nowChooseTabIndex]
                    )
                )
            }
        }
    }
}