package com.sisyphe.indoormap.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.request.SearchBookAccurateRequest
import com.sisyphe.gaea.pojo.request.SearchBookRequest
import com.sisyphe.gaea.pojo.request.SearchUploadRequest
import com.sisyphe.indoormap.adapter.IndoorSearchResultAdapter
import com.sisyphe.mobile.databinding.LibIndoorLayoutSearchResultBinding
import com.sisyphe.indoormap.event.IndoorSearchHistoryUpdateEvent
import com.sisyphe.indoormap.view.observer.OnTextChangeListener
import com.sisyphe.search.storage.SearchStoreBookHistoryDB
import com.sisyphe.search.storage.SearchStoreBookHistoryEntity
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.timeStampToFormat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

/**
 * 门店找书搜索-搜索结果
 */
@AndroidEntryPoint
class IndoorSearchResultView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context), CoroutineScope by MainScope(), OnTextChangeListener {

    private val binding = LibIndoorLayoutSearchResultBinding.inflate(LayoutInflater.from(context), this, true)

    private var pageNum = 1

    @Inject
    lateinit var indoorSearchResultAdapter: IndoorSearchResultAdapter

    private var onItemClickListener: (GoodsEntity) -> Unit = {}

    private var onSlideListener: OnSlideListener? = null

    /**
     * 排序字段
     */
    private val orderField = arrayListOf<String>()

    private var orderDirection: String? = null

    private var keywords = ""

    private var stationCode: String? = null

    /**
     * 0 在屏幕外； 1 在屏幕内
     */
    private var searchResultViewState = 0

    private val searchHistoryDao by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            SearchStoreBookHistoryDB::class.java,
            SearchStoreBookHistoryDB.databaseName
        ).fallbackToDestructiveMigration()
            .build()
            .dao()
    }

    interface OnSlideListener {
        fun onSlideStateChange(slideType: SlideType)

        fun onSlide(slide: Float)
    }

    fun setOnItemClickListener(onItemClick: (GoodsEntity) -> Unit) {
        this.onItemClickListener = onItemClick
    }

    fun setOnSlideListener(onSlideListener: OnSlideListener) {
        this.onSlideListener = onSlideListener
    }

    enum class SlideType {
        PRE_SLIDE,
        SLIDE_IN,
        SLIDE_OUT
    }

    /**
     * 正在加载下一页
     */
    private var isLoadingNextPage = false

    init {
        visibility = View.GONE

        with(binding.libIndoorLayoutSearchResultRecyclerView) {
            layoutManager = LinearLayoutManager(context)
            adapter = indoorSearchResultAdapter.apply {
                setOnItemClickListener { onItemClickListener(it) }
            }

            layoutParams = (this.layoutParams as LayoutParams).apply {
                setMargins(0, 0, 0, statusBarHeight() + 50.roundPx())
            }

            addOnScrollListener(object : RecyclerView.OnScrollListener() {

                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager?
                    val lastVisibleItemPosition = layoutManager?.findLastVisibleItemPosition()
                    if (-1 != lastVisibleItemPosition) {
                        if ((recyclerView.adapter?.itemCount ?: 0) - 1 == lastVisibleItemPosition && !isLoadingNextPage) {
                            isLoadingNextPage = true
                            search(keywords = keywords, stationCode = stationCode)
                        }
                    }
                }
            })
        }

        with(binding.libIndoorLayoutSearchResultFilterView) {
            setOnFilterItemCheckListener {
                when (it) {
                    IndoorSearchFilterView.FilterState.DEFAULT -> {
                        orderDirection = null

                        orderField.clear()

                        pageNum = 1
                        mixSearch(keywords = keywords, stationCode = stationCode)
                    }

                    IndoorSearchFilterView.FilterState.SALE_VOLUME -> {
                        orderDirection = "DESC"

                        orderField.clear()
                        orderField.add("SOLD_VOLUME")

                        pageNum = 1
                        mixSearch(keywords = keywords, stationCode = stationCode)
                    }
                }
            }
        }
    }

    fun setStationCode(stationCode: String?) {
        this.stationCode = stationCode
    }

    fun refreshRequest(stationCode: String?) {
        this.stationCode = stationCode

        pageNum = 1
        mixSearch(keywords = this.keywords, stationCode = stationCode)
    }

    override fun onDetachedFromWindow() {
        cancel()
        super.onDetachedFromWindow()
    }

    private fun uploadHistoryList(keywords: String) {
        if (LoginJumpUtils.isLoginJump(context, false)) {
            val historyList = arrayListOf(
                SearchUploadRequest.DataBean(
                    searchKey = keywords,
                    searchTime = timeStampToFormat(System.currentTimeMillis()),
                    searchDiscoveryChannel = "3"
                )
            )
            searchViewModel.uploadSearch(SearchUploadRequest(searchHistory = historyList))
        }
    }

    private fun mixSearch(keywords: String, stationCode: String? = null) {
        if (keywords.isNotEmpty()) {
            launch(Dispatchers.IO) {
                searchHistoryDao.insertIfNoExist(SearchStoreBookHistoryEntity(keyword = keywords))
                uploadHistoryList(keywords)
                withContext(Dispatchers.Main) {
                    EventBus.getDefault().post(IndoorSearchHistoryUpdateEvent())
                }
            }
            val accurateDeferred = async {
                searchViewModel.searchAccurateGoodWithoutSchedule(
                    SearchBookAccurateRequest(
                        keywords = keywords,
                        pageSize = 50,
                        stationCode = stationCode
                    )
                )
            }
            val fuzzyDeferred = async {
                searchViewModel.searchGoodWithoutSchedule(
                    SearchBookRequest(
                        keywords = keywords,
                        pageNum = pageNum,
                        stationCode = stationCode,
                        orderField = orderField,
                        orderDirection = orderDirection
                    )
                )
            }

            activity.lifecycleScope.launch(Dispatchers.IO) {
                val accurateWrapResponse = accurateDeferred.await()
                val fuzzyWrapResponse = fuzzyDeferred.await()

                val accurateList = accurateWrapResponse.response?.data?.records ?: arrayListOf()
                val fuzzyList = fuzzyWrapResponse.response?.data?.records ?: arrayListOf()
                val mergedList = arrayListOf<GoodsEntity>()
                mergedList.addAll(accurateList)
                mergedList.addAll(fuzzyList)

                if (true == fuzzyWrapResponse.response?.data?.hasNextPage) {
                    isLoadingNextPage = false
                    pageNum++
                    mergedList.add(GoodsEntity(dataType = GoodsEntity.DataType.TYPE_FOOT))
                } else {
                    isLoadingNextPage = true
                }

                withContext(Dispatchers.Main) {
                    animateSlideIn()
                    if (mergedList.isNotEmpty()) {
                        binding.libIndoorLayoutSearchResultContentView.visibility = View.VISIBLE
                        binding.libIndoorLayoutSearchResultEmptyView.visibility = View.GONE
                    } else {
                        binding.libIndoorLayoutSearchResultContentView.visibility = View.GONE
                        binding.libIndoorLayoutSearchResultEmptyView.visibility = View.VISIBLE
                    }

                    indoorSearchResultAdapter.insert(mergedList.distinctBy { it.spuCode })
//                indoorSearchResultAdapter.append(fuzzyList)
                }
            }
        }
    }

    /**
     * 动画从右边滑入
     */
    private fun animateSlideIn() {
        if (0 == searchResultViewState) {
            visibility = View.VISIBLE
            searchResultViewState = 1
            onSlideListener?.onSlideStateChange(SlideType.SLIDE_IN)
        }
    }

    override fun setVisibility(visibility: Int) {
        super.setVisibility(visibility)
        if (View.GONE == visibility || View.INVISIBLE == visibility) {
            pageNum = 1
        }
    }

    private fun search(keywords: String, stationCode: String? = null) {
        searchViewModel.searchGood(
            SearchBookRequest(
                keywords = keywords,
                pageNum = pageNum,
                stationCode = stationCode,
                orderDirection = orderDirection,
                orderField = orderField,
            )
        ).observe(activity) { response ->
            response?.response?.let {
                isLoadingNextPage = if (it.data.hasNextPage) {
                    pageNum++
                    false
                } else {
                    true
                }

                indoorSearchResultAdapter.append(it.data.records, it.data.hasNextPage)
            }
        }
    }

    fun getOnTextChangeListener() = this

    override fun onTextChanged(onChangedText: CharSequence?) {
        if (null != onChangedText) {
            this.keywords = onChangedText.toString()
            pageNum = 1

            mixSearch(keywords = keywords, stationCode = stationCode)

            visibility = View.VISIBLE
        } else {
            visibility = View.GONE
        }
    }

    fun release() {
        indoorSearchResultAdapter.clear()
        visibility = View.GONE
    }
}