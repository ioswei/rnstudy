package com.sisyphe.market.viewModel

import android.app.Application
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.toColorInt
import androidx.lifecycle.MediatorLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ChildrenBookViewModel
import com.king.ultraswiperefresh.UltraSwipeHeaderState
import com.scwang.smart.refresh.layout.constant.RefreshState
import com.sisyphe.gaea.entity.childrens.ChildrenBookResponse
import com.sisyphe.gaea.entity.childrens.ChildrenProductListResponse
import com.sisyphe.gaea.pojo.response.ShadingKeyResponse

class ChildrenBookViewModel(application: Application) : ChildrenBookViewModel(application) {

    /**
     * 是否显示Toast
     */
    val isToastVisible = mutableStateOf(false)

    /**
     * 加入购物车是否成功
     */
    val isAddShoppingCartSuccess = mutableStateOf(true)

    /**
     * 是否显示骨架图
     */
    val isShowDefault = mutableStateOf(true)

    /**
     * 刷新状态
     */
    val inRefreshing = mutableStateOf(false)

    val refreshState = mutableStateOf(UltraSwipeHeaderState.PullDownToRefresh)

    /**
     * Banner 自动播放
     */
    val bannerAutoPlay = mutableStateOf(true)

    /**
     * 购物车数量
     */
    val shoppingCartNumber = mutableStateOf(0)

    /**
     * 推荐词
     */
    val recommendWordList = mutableStateListOf("搜少儿图书")

    /**
     * 当前推荐词
     */
    val currentRecommendWord = mutableStateOf("搜少儿图书")

    fun insertRecommendWordList(recommendWordList: List<ShadingKeyResponse.SearchShading>) {
        this.recommendWordList.clear()
        this.recommendWordList.addAll(recommendWordList.map { it.shadingKey })
    }

    val topConfigEntity = mutableStateOf<ChildrenBookResponse.ChildrenBookEntity.TopConfigEntity?>(null)

    val childrenBannerList = mutableStateListOf<ChildrenBookResponse.ChildrenBookEntity.ChildrenBannerEntity>()

    val bannerIndicator = mutableIntStateOf(0)

    val themeColor = mutableStateOf(Color.Transparent)

    val childrenTileList = mutableStateListOf<ChildrenBookResponse.ChildrenBookEntity.ChildrenTileEntity>()

    val childrenCategoryList = mutableStateListOf<ChildrenBookResponse.ChildrenBookEntity.ChildrenCategoryEntity>()

    fun updateBannerIndicator(bannerIndicator: Int) {
        this.bannerIndicator.value = bannerIndicator
    }

    val getChildrenBookIndexTag = MediatorLiveData<Unit>().apply {
        addSource(getChildrenBookIndexOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        topConfigEntity.value = this.topConfig
                        themeColor.value = Color(this.topConfig.backgroundColor.toColorInt())

                        childrenBannerList.clear()
                        childrenBannerList.addAll(this.bannerList)

                        childrenTileList.clear()
                        childrenTileList.addAll(this.styleConfigs)

                        /* 在每串二级类目的头部插入全部分类编码默认为-1 */
                        this.childV2CategoryList.map { categoryEntity ->
                            categoryEntity.childList.add(0, ChildrenBookResponse.ChildrenBookEntity.ChildrenCategoryEntity(categoryName = "全部", categoryCode = "-1"))
                        }

                        childrenCategoryList.clear()
                        childrenCategoryList.addAll(this.childV2CategoryList)

                        if (inRefreshing.value) {

                        }
                    }
                }
            }

            inRefreshing.value = false
            isShowDefault.value = false
        }
    }

    /**
     * 一级分类索引（同时也是 HorizontalPager 的索引）
     */
    val categorySelectIndex = mutableIntStateOf(0)

    fun updateCategorySelectIndex(categorySelectIndex: Int) {
        this.categorySelectIndex.value = categorySelectIndex
    }

    /**
     * HorizontalPager 索引
     */
    val horizontalPagerSelectIndex = mutableIntStateOf(0)

    fun updateHorizontalPagerSelectIndex(horizontalPagerSelectIndex: Int) {
        this.horizontalPagerSelectIndex.value = horizontalPagerSelectIndex
    }

    val offsetTop = mutableStateOf(0f)

    /**
     * 一级分类距离顶部初始高度
     */
    val initOffsetTop = mutableStateOf(0f)

    fun updateOffsetTop(offsetTop: Float) {
        this.offsetTop.value = offsetTop
        if (0 >= initOffsetTop.value) {
            initOffsetTop.value = offsetTop
        }
    }

    val actionBarAlpha = mutableStateOf(0f)
    val scrollOffset = mutableStateOf(0)
    val indicatorScrollOffset = mutableStateOf(0f)
    val indicatorScrollOffsetScale = mutableStateOf(0f)

    fun updateScrollOffset(scrollOffset: Int) {
        this.scrollOffset.value = scrollOffset
    }

    val isStick = mutableStateOf(false)

    fun stick(isStick: Boolean) {
        this.isStick.value = isStick
    }

    val isScrollToStick = mutableStateOf(false)
    val isScrollToTop = mutableStateOf(false)
}

class ChildrenBookFeedListViewModel(application: Application) : ChildrenBookViewModel(application) {

    val pagerLoadingState = mutableStateOf(FeedListPagerState.IDLE)

    /**
     * 一级分类编码
     */
    val categoryCode = mutableStateOf("")

    /**
     * 二级分类编码
     */
    val secondCategoryCode = mutableStateOf("-1")

    /**
     * 二级分类索引
     */
    val secondCategoryIndex = mutableStateOf(0)

    /**
     * 二级分类列表
     */
    val secondCategoryList = mutableStateListOf<ChildrenBookResponse.ChildrenBookEntity.ChildrenCategoryEntity>()

    fun insertSecondCategoryList(secondCategoryList: List<ChildrenBookResponse.ChildrenBookEntity.ChildrenCategoryEntity>) {
        this.secondCategoryList.clear()
        this.secondCategoryList.addAll(secondCategoryList)
    }

    /**
     * 商品列表
     */
    val childrenProductList = mutableStateListOf<ChildrenProductListResponse.ChildrenProductEntity>()

    /**
     * 分页页码
     */
    val pageNum = mutableStateOf(1)

    /**
     * 是否是最后一页
     */
    val isLastPage = mutableStateOf(false)

    /**
     * 是否在加载中
     */
    val inLoading = mutableStateOf(false)

    /**
     * 切换加载状态
     */
    fun toggleLoadingState(inLoading: Boolean) {
        this.inLoading.value = inLoading
    }

    val getChildrenBookProductListTag = MediatorLiveData<Unit>().apply {
        addSource(getChildrenBookProductListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    pagerLoadingState.value = FeedListPagerState.LOAD_FAILURE
                }

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        if (this.hasNextPage) {
                            pageNum.value += 1
                        }

                        isLastPage.value = !this.hasNextPage

                        if (1 == pageNum.value) {
                            childrenProductList.clear()
                        }
                        childrenProductList.addAll(this.records)
                    }

                    pagerLoadingState.value = FeedListPagerState.LOAD_SUCCESS
                }
            }
            toggleLoadingState(false)
        }
    }

}

enum class FeedListPagerState {
    /**
     * 还未加载过
     */
    IDLE,

    /**
     * 数据加载中
     */
    LOADING,

    /**
     * 数据加载成功
     */
    LOAD_SUCCESS,

    /**
     * 数据加载失败
     */
    LOAD_FAILURE
}