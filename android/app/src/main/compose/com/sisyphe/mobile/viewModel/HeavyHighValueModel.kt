package com.sisyphe.mobile.viewModel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.MediatorLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.HeavyDetailViewModel
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.pojo.response.HeavyHighValueResponse
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


/**
 * 高值珍藏
 * viewmodel
 */
open class HeavyHighValueModel(application: Application) : HeavyDetailViewModel(application) {

    /**
     * 当前是否是最热
     */
    var isBestHot = mutableStateOf(false)

    /**
     * 当前是否是小图模式
     */
    var isChooseSmallImage = mutableStateOf(true)

    /**
     * 是否显示置顶按钮
     */
    var isShowBackTopBottom = mutableStateOf(false)

    /**
     * 当前是正在刷新
     */
    var inRefreshing = mutableStateOf(false)

    /**
     * 当前正在上拉加载更多
     */
    var inLoadMore = mutableStateOf(false)

    /**
     * 上拉下载下拉刷新
     * 当前加载位置
     */
    var nowChoosePageIndex = mutableIntStateOf(1)

    /**
     * 是否初始化过数据
     */
    var hasInitData = false

    /**
     * 真实点选中位置
     */
    var nowChooseRealTimeIndexPosition = mutableIntStateOf(0)

    /**
     * 能够执行顶部动画
     */
    var canAnimExecuteSubTitle = mutableStateOf(true)

    /**
     * 列表数据
     */
    var detailPageEntityList = SnapshotStateList<HeavyHighValueResponse.HeavyHighValueEntity>()

    fun clearAllDataList() {
        detailPageEntityList.clear()
    }

    /**
     * 当前卡片item位置
     */
    var nowChooseIndexPosition: Int = 0

    /**
     * 滑动位置监
     */
    val isScrollToPosition = mutableStateOf(false)

    fun updateChooseIndexPosition(position: Int) {
        nowChooseIndexPosition = position
        isScrollToPosition.value = true
    }

    /**
     * 请求的数据大小
     */
    val pageSize = 10

    private val hasGetData = mutableStateOf(false)

    var hasMoreData = mutableStateOf(true)

    val tag = MediatorLiveData<Unit>().apply {


        addSource(doGetHighValueDetailPageOfLiveData) { response ->

            if (inRefreshing.value) {
                inRefreshing.value = false
            }

            if (inLoadMore.value) {
                inLoadMore.value = false
            }


            when (response) {
                is RemoteWrapResponse.Error -> {
                    Log.d(
                        "doGetHeavyDetailPageOfLiveData",
                        response.errorResponse?.errorMessage + ""
                    )
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let {
                        if (hasInitData) {
                            //组装数据
                            appendDetailPageList(it.records)
                        } else {

                            if (!hasGetData.value) {
                                hasGetData.value = true
                            }

                            hasInitData = true
//                            hasMoreData.value = it.hasNextPage
                            updateDetailPageList(it.records)
                        }
                    }
                }
            }
        }
    }

    /**
     * 首次更新数据
     * 主要来自顶部按钮点击，日历点击，页面刷新等
     */
    private fun updateDetailPageList(categoryList: List<HeavyHighValueResponse.HeavyHighValueEntity>) {
        this.detailPageEntityList.clear()

        //数据小于pageSize，表示没有更多数据了
        if (categoryList.size < pageSize) {
            hasMoreData.value = false
        }

        categoryList.toMutableList().forEach {
            detailPageEntityList.add(it)
        }
        updateChooseIndexPosition(0)
    }

    /**
     * 叠加数据
     *
     * 需求要求向上滑动展示之后的数据
     * 想下滑动展示以前的数据
     */
    private fun appendDetailPageList(categoryList: List<HeavyHighValueResponse.HeavyHighValueEntity>) {
        if (categoryList.size < pageSize) {
            hasMoreData.value = false
        }

        categoryList.forEach { entity ->
            this.detailPageEntityList.add(entity)
        }
    }

    fun intoHighValueDetail(
        heavyProductEntity: HeavyHighValueResponse.HeavyHighValueEntity,
        index: Int
    ) {

        val sourceFromComponent: String
        val component = if (isChooseSmallImage.value) {
            sourceFromComponent = "聚合页高值珍藏_小图模式列表"
            "聚合页高值珍藏_小图模式列表"
        } else {
            sourceFromComponent = "聚合页高值珍藏_大图模式列表"
            "聚合页高值珍藏_大图模式列表"
        }

        val isHot = if (isBestHot.value) {
            "最热"
        } else {
            "最新"
        }

        clickTrack {
            buildJsonObject {
                put("Page", "聚合页高值珍藏")
                put("Component", component)
                put("SortNo", "${index + 1}")
                put("EntityType", "商品SPU")
                put("EntityName", heavyProductEntity.spuName)
                put("EntityCode", heavyProductEntity.spuCode)
                put("JumpType", "商品SPU")
                put("JumpName", heavyProductEntity.spuName)
                put("JumpCode", heavyProductEntity.spuCode)
                put("CustomData", isHot)
            }
        }

        jumpGoodsDetails(
            spuCode = heavyProductEntity.spuCode,
            sourceFrom = "聚合页高值珍藏",
            sourceFromComponent = sourceFromComponent
        )

    }

}

