package com.sisyphe.mobile.viewModel

import android.app.Application
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.NdexGroupViewModel
import com.poseidon.Poseidon
import com.sisyphe.gaea.pojo.response.BannerInfo
import com.sisyphe.gaea.pojo.response.CategoryEntity
import com.sisyphe.gaea.pojo.response.IndexModulePagerEntityRequest
import com.sisyphe.gaea.pojo.response.IndexPagerEntityResponse.IndexPagerEntity
import com.sisyphe.gaea.pojo.response.KingKongInfo
import com.sisyphe.gaea.pojo.response.NewArrivalBookModuleEntity
import com.sisyphe.gaea.pojo.response.RecommendCategoryModuleEntity
import com.sisyphe.gaea.pojo.response.SpecialLargeModuleEntity
import com.sisyphe.gaea.pojo.response.SpecialShortModuleEntity
import com.sisyphe.mobile.components.BooksCategoryComponentBean
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.slice

/**
 * [com.sisyphe.gaea.api.IndexGroupApi]
 */
open class IndexViewModel(application: Application) : NdexGroupViewModel(application) {

    var recyclerViewScrollState by mutableIntStateOf(-10)

    //显示引导UI
    var isGuideShow by mutableStateOf(false)

    //用于计时和item滑出界面被回收的显示状态记录
    var allowGuideRecoveryShow = false
    var currentItemType = ""
    private var mHandler: Handler? = null
    private var taskRunnable: Runnable? = null

    //计时启处理(启动时，先取消上一次的任务)
    fun tickHideGuide() {
        if (mHandler == null) {
            mHandler = Looper.myLooper()?.let { Handler(it) }
        }
        taskRunnable?.let { mHandler?.removeCallbacks(it) }
        taskRunnable = Runnable {
            Poseidon.putBoolean(CommonConstant.SpKey.GUIDE_SIMILARITY_OVER_SHOW, true)
            isGuideShow = false
            allowGuideRecoveryShow = false
            //可以不重置
            currentItemType = ""
        }
        mHandler?.postDelayed(taskRunnable!!, 5 * 1000)
    }

    init {
        observeCategoryProductList()
    }

    /* Banner */
    var bannerEntityList = MutableLiveData<ArrayList<BannerInfo.BannerEntity>>()

    fun appendBannerEntityList(dataList: List<BannerInfo.BannerEntity>) {
        val currentList = bannerEntityList.value ?: arrayListOf()
        currentList.clear()
        if (dataList.isNotEmpty()) {
            currentList.addAll(dataList)
        }
        bannerEntityList.value = currentList
    }

    val bannerIndicator = MutableLiveData<Int>()

    fun updateBannerIndicator(index: Int) {
        bannerIndicator.value = index
    }

    val bannerAutoPlay = MutableLiveData<Boolean>()

    fun setBannerAutoPlay(isAutoPlay: Boolean) {
        bannerAutoPlay.value = isAutoPlay
    }

    /* 金刚区 */

    val kingKongEntityList = MutableLiveData<ArrayList<KingKongInfo.KingKongEntity>>()

    fun appendKingKongEntityList(dataList: List<KingKongInfo.KingKongEntity>) {
        val currentList = kingKongEntityList.value ?: arrayListOf()
        currentList.clear()
        if (dataList.isNotEmpty()) {
            currentList.addAll(dataList)
        }
        kingKongEntityList.value = currentList
    }

    /* 大图商品列表 */
    val specialLargeType = MutableLiveData("")

    fun updateSpecialLargeType(specialLargeType: String) {
        this.specialLargeType.value = specialLargeType
    }

    val specialLargeIndex = MutableLiveData(HashMap<String, Int>())

    fun updateSpecialLargeIndex(index: Int, cardType: String) {
        this.specialLargeIndex.value?.put(cardType, index)
    }

    val specialLargeTitle = MutableLiveData<String>()

    fun updateSpecialLargeTitle(specialLargeTitle: String) {
        this.specialLargeTitle.value = specialLargeTitle
    }

    val specialLargeEntityList = MutableLiveData<HashMap<String, MutableList<SpecialLargeModuleEntity.SpecialLargeEntity>>>(
        hashMapOf(
            "HIGH_POPULARITY_BIG_CARD" to mutableListOf(),
            "EXCLUSIVE_BIG_CARD" to mutableListOf(),
            "EXQUISITE_BIG_CARD" to mutableListOf(),
            "SOON_UP_BIG_CARD" to mutableListOf(),
        )
    )

    fun appendSpecialLargeEntityList(cardType: String, specialLargeEntityList: List<SpecialLargeModuleEntity.SpecialLargeEntity>) {
        val currentMap = hashMapOf<String, MutableList<SpecialLargeModuleEntity.SpecialLargeEntity>>(
            "HIGH_POPULARITY_BIG_CARD" to mutableListOf(),
            "EXCLUSIVE_BIG_CARD" to mutableListOf(),
            "EXQUISITE_BIG_CARD" to mutableListOf(),
            "SOON_UP_BIG_CARD" to mutableListOf(),
        )
        this.specialLargeEntityList.value?.forEach { (cardType, specialEntityList) ->
            currentMap[cardType] = specialEntityList
        }

        val current = arrayListOf<SpecialLargeModuleEntity.SpecialLargeEntity>()
        specialLargeEntityList.forEach {
            current.add(it)
        }

        currentMap[cardType] = current

        this.specialLargeEntityList.value = currentMap
    }

    /* 小图商品列表 */

    /* 小图商品列表请求标记位 */

    val specialShortType = MutableLiveData("")

    fun updateSpecialShortType(specialShortType: String) {
        this.specialShortType.value = specialShortType
    }

    var specialShortRequestFlagBit = MutableLiveData(false)
        private set

    private fun updateSpecialShortRequestFlagBit(inRequesting: Boolean) {
        this.specialShortRequestFlagBit.value = inRequesting
    }

    val specialShortIndex = MutableLiveData<Int>()

    fun updateSpecialShortIndex(index: Int) {
        this.specialShortIndex.value = index
    }

    private val specialShortEntityListHasNextPage = MutableLiveData(false)

    private var cardType = ""

    val specialShortEntityList = MediatorLiveData<ArrayList<SpecialShortModuleEntity.SpecialShortEntity>>().apply {
        addSource(doGetSpecialShortOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.let { specialShortModuleEntity ->
                        this@IndexViewModel.specialShortEntityListHasNextPage.value = specialShortModuleEntity.hasNextPage

                        val currentList = arrayListOf<SpecialShortModuleEntity.SpecialShortEntity>()
                        currentList.addAll(this.value ?: arrayListOf())

                        if (specialShortModuleEntity.records.isNotEmpty()) {
                            currentList.addAll(specialShortModuleEntity.records)
                        }
                        this.value = currentList
                    }
                }

                is RemoteWrapResponse.Error -> {}
            }

            updateSpecialShortRequestFlagBit(false)
        }
    }

    fun appendSpecialShortEntityList(hasNextPage: Boolean, specialShortEntityList: List<SpecialShortModuleEntity.SpecialShortEntity>, cardType: String) {
        this.specialShortEntityListHasNextPage.value = hasNextPage
        this.cardType = cardType

        val current = arrayListOf<SpecialShortModuleEntity.SpecialShortEntity>()
        current.clear()
        if (specialShortEntityList.isNotEmpty()) {
            current.addAll(specialShortEntityList)
        }
        this.specialShortEntityList.value = current
    }

    private var specialShortEntityListPageNum = MutableLiveData(2)

    private fun updateSpecialShortEntityListPageNum(pageNum: Int) {
        this.specialShortEntityListPageNum.value = pageNum
    }

    /**
     * 请求小图商品列表下一页数据
     */
    fun requestNextPageSpecialShortEntityList() {
        if (true == specialShortEntityListHasNextPage.value) {
            updateSpecialShortRequestFlagBit(true)

            val currentPage = specialShortEntityListPageNum.value ?: 2

            doGetSpecialShortForCompose(
                IndexModulePagerEntityRequest(
                    cardType = cardType,
                    pageNum = currentPage
                )
            )

            updateSpecialShortEntityListPageNum(currentPage + 1)
        }
    }

    /* 插屏广告 */

    val insertBannerEntityList = MediatorLiveData<HashMap<String, MutableList<BannerInfo.BannerEntity>>>(
        hashMapOf(
            "HIGH_POPULARITY_BANNER" to mutableListOf(),
            "EXCLUSIVE_BANNER" to mutableListOf(),
            "EXQUISITE_BANNER" to mutableListOf(),
            "SELL_WELL_RECOMMEND_BANNER" to mutableListOf(),
            "SOON_UP_BANNER" to mutableListOf(),
        )
    )

    fun updateInsertBannerEntity(cardType: String, insertBannerEntityList: List<BannerInfo.BannerEntity>) {
        val currentMap = hashMapOf<String, MutableList<BannerInfo.BannerEntity>>(
            "HIGH_POPULARITY_BANNER" to mutableListOf(),
            "EXCLUSIVE_BANNER" to mutableListOf(),
            "EXQUISITE_BANNER" to mutableListOf(),
            "SELL_WELL_RECOMMEND_BANNER" to mutableListOf(),
            "SOON_UP_BANNER" to mutableListOf(),
        )
        this.insertBannerEntityList.value?.forEach { (cardType, bannerEntityList) ->
            currentMap[cardType] = bannerEntityList
        }

        val current = arrayListOf<BannerInfo.BannerEntity>()
        insertBannerEntityList.forEach {
            current.add(it)
        }

        currentMap[cardType] = current

        this.insertBannerEntityList.value = currentMap
    }

    val newArrivalBookTitle = MutableLiveData<String>()

    val newArrivalBookCardType = MutableLiveData<String>()

    val newArrivalBookList = MutableLiveData<ArrayList<NewArrivalBookModuleEntity.NewArrivalBookEntity>>()

    val newArrivalBookIndex = MutableLiveData(HashMap<String, Int>())

    fun updateNewArrivalBookIndex(index: Int, cardType: String) {
        this.newArrivalBookIndex.value?.put(cardType, index)
    }

    fun updateNewArrivalBookTitle(title: String) {
        this.newArrivalBookTitle.value = title
    }

    fun updateNewArrivalBookCardType(cardType: String) {
        this.newArrivalBookCardType.value = cardType
    }

    fun appendNewArrivalBookList(cardType: String, newArrivalBookList: List<NewArrivalBookModuleEntity.NewArrivalBookEntity>) {
        val current = this.newArrivalBookList.value ?: arrayListOf()
        current.clear()
        if (newArrivalBookList.isNotEmpty()) {
            current.addAll(newArrivalBookList)
        }
        this.newArrivalBookList.value = current
    }

    /* 分类图书 */

    val booksCategoryComponentList = mutableListOf<BooksCategoryComponentBean>()

    fun appendCategoryComponent(booksCategoryComponentBean: BooksCategoryComponentBean) {
        booksCategoryComponentList.add(booksCategoryComponentBean)
    }

    fun clearCategoryComponent() {
        booksCategoryComponentList.clear()
    }

    /*  畅销推荐*/

    val bestSellingType = MutableLiveData("")

    fun updateBestSellingType(bestSellingType: String) {
        this.bestSellingType.value = bestSellingType
    }

    val categoryList = MutableLiveData<ArrayList<CategoryEntity>>()

    fun appendCategoryList(categoryList: List<CategoryEntity>) {
        val current = arrayListOf<CategoryEntity>()
        current.addAll(categoryList)
        this.categoryList.value = current
    }

    val categoryCardType = MutableLiveData<String>()

    fun appendCategoryCardType(date: String) {
        this.categoryCardType.value = date
    }

    val categoryBestsellingTitle = MutableLiveData<String>()

    fun appendCategoryBestsellingTitle(date: String) {
        this.categoryBestsellingTitle.value = date
    }

    val categoryProductList = MutableLiveData<ArrayList<RecommendCategoryModuleEntity.RecommendCategoryPageEntity>>()

    fun appendCategoryProductList(categoryProductList: List<RecommendCategoryModuleEntity.RecommendCategoryPageEntity>) {
        val current = arrayListOf<RecommendCategoryModuleEntity.RecommendCategoryPageEntity>()
        current.addAll(categoryProductList)
        this.categoryProductList.value = current
    }

    /**
     * 请求畅销推荐回调
     */
    private fun observeCategoryProductList() {
        doGetRecommendBookOfLiveData.observeForever {
            it.response?.let { response ->
                appendCategoryProductList(response.data.records)
            } ?: it.errorResponse?.let {}
        }
    }

    //新书畅销标题选中位置
    private val categoryBestSellingChooseTitlePosition = mutableIntStateOf(0)

    fun updateCategoryBestSellingPosition(index: Int) {
        categoryBestSellingChooseTitlePosition.value = index
    }

    fun getCategoryBestSellingPosition(): MutableIntState {
        return categoryBestSellingChooseTitlePosition
    }

    private val categoryBestSellingChooseItemPosition = mutableIntStateOf(0)

    fun updateCategoryBestSellingItemPosition(index: Int) {
        categoryBestSellingChooseItemPosition.value = index
    }

    fun getCategoryBestSellingItemPosition(): MutableIntState {
        return categoryBestSellingChooseItemPosition
    }

    /**
     * 小图商品type
     */
    val shortBookModuleType = mutableStateOf("")

    fun updateShortBookModuleType(type: String) {
        this.shortBookModuleType.value = type
    }

    /**
     * 小图商品标题
     */
    val shortBookModuleTitle = mutableStateOf("")

    fun updateShortBookModuleTitle(title: String) {
        this.shortBookModuleTitle.value = title
    }

    /**
     * 小图商品列表
     */
    val shortBookModuleList = mutableStateListOf<MutableList<SpecialShortModuleEntity.SpecialShortEntity>>()

    fun updateShortBookModuleList(shortBookModuleList: List<SpecialShortModuleEntity.SpecialShortEntity>) {
        this.shortBookModuleList.clear()
        this.shortBookModuleList.addAll(shortBookModuleList.toMutableList().slice(6))
    }

    /**
     * 超高人气列表
     */
    val highPopularList = mutableStateListOf<IndexPagerEntity>()

    val highPopularListTag = MediatorLiveData<Unit>().apply {
        addSource(doGetHighPopularListOfLiveData) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        if (1 == highPopularPageNum) {
                            highPopularList.clear()
                        }

                        highPopularList.addAll(this.records)

                        if (this.hasNextPage) {
                            highPopularPageNum += 1
                        }

                        isHighPopularListCanLoadMore.value = this.hasNextPage
                    }
                }
            }

            isHighPopularListRefreshing.value = false
            isHighPopularListLoading.value = false
        }
    }

    var highPopularPageNum = 1

    fun resetHighPopularPageNum() {
        highPopularPageNum = 1
    }

    var isHighPopularListRefreshing = mutableStateOf(false)
    var isHighPopularListLoading = mutableStateOf(false)
    var isHighPopularListCanLoadMore = mutableStateOf(true)
}