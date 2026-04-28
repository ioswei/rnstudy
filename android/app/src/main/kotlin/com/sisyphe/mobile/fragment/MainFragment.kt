package com.sisyphe.mobile.fragment

import BookFlippingHeaderView
import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastAny
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.lego.basic.LegoText
import com.lego.design.lego_design_color_text_icon_black_3
import com.lego.design.lego_design_color_text_icon_black_5
import com.lego.design.lego_design_label_02_400
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.scwang.smart.refresh.layout.api.RefreshFooter
import com.scwang.smart.refresh.layout.simple.SimpleMultiListener
import com.sisyphe.framework.event.EntranceCalendarEvent
import com.sisyphe.framework.event.IndexNavigationBarSwitchEvent
import com.sisyphe.framework.event.UnicornNavigatorItemClickSelfEvent
import com.sisyphe.framework.widget.GeneralSearchBarView
import com.sisyphe.gaea.pojo.response.BannerInfo
import com.sisyphe.gaea.pojo.response.CategoryModuleEntity
import com.sisyphe.gaea.pojo.response.HeavyInfo
import com.sisyphe.gaea.pojo.response.InsertBannerEntity
import com.sisyphe.gaea.pojo.response.KingKongInfo
import com.sisyphe.gaea.pojo.response.NewArrivalBookModuleEntity
import com.sisyphe.gaea.pojo.response.RecommendCategoryModuleEntity
import com.sisyphe.gaea.pojo.response.ShortModuleEntity
import com.sisyphe.gaea.pojo.response.SpecialLargeModuleEntity
import com.sisyphe.gaea.pojo.response.SpecialShortModuleEntity
import com.sisyphe.mobile.components.HeavyViewModel
import com.sisyphe.mobile.databinding.FragmentMainBinding
import com.sisyphe.mobile.fragment.adapter.MainAdapter
import com.sisyphe.mobile.fragment.adapter.MainAdapterEntity
import com.sisyphe.mobile.fragment.adapter.MainAdapterItemType
import com.sisyphe.mobile.fragment.view.MainFragmentLoadMoreView
import com.sisyphe.mobile.viewModel.IndexViewModel
import com.sisyphe.framework.trackLambda
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.grayscaleFilter
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.decodeFromJsonElement
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

@Route(path = Router.FragmentScope.MAIN_FRAGMENT, name = "首页")
@AndroidEntryPoint
class MainFragment : Fragment() {

    private var binding: FragmentMainBinding? = null

    @Inject
    lateinit var mainAdapter: MainAdapter

    private val indexViewModel: IndexViewModel by viewModels()

    private val heavyViewModel: HeavyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initSkeleton()

        binding?.fragmentMainRetryView?.apply {
            setContent {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(
                        onClick = {
                            requestIndexLayoutStruct {

                            }
                        },
                        interactionSource = remember { MutableInteractionSource() },
                        modifier = Modifier
                            .width(80.dp)
                            .height(40.dp)
                            .border(
                                width = 1.dp,
                                color = lego_design_color_text_icon_black_5,
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        LegoText(
                            text = "重试",
                            attribute = lego_design_label_02_400,
                            color = lego_design_color_text_icon_black_3
                        )
                    }
                }
            }
        }

        binding?.fragmentMainSearchBar?.apply {
            setSearchBar(pageType = GeneralSearchBarView.PageType.Home, activity = requireActivity(), isPreClick = true)
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setPadding(0, statusBarHeight(), 0, 0)
            }
            setSearchEditorBackgroundResource(com.sisyphe.framework.R.drawable.lib_framework_shape_corner_dark_gray)
        }

        binding?.fragmentMainRefreshView?.apply {
            setRefreshHeader(BookFlippingHeaderView(context = requireContext(), theme = BookFlippingHeaderView.Theme.BLACK))

            setEnableAutoLoadMore(false)
            setRefreshFooter(MainFragmentLoadMoreView(context = requireContext()))

            setOnRefreshListener {
                heavyViewModel.updateHighlight(0)

                requestIndexLayoutStruct {
                    binding?.fragmentMainRefreshView?.finishRefresh()
                    binding?.fragmentMainRecyclerView?.scrollBy(0, 1)
                }
            }

            setOnMultiListener(
                object : SimpleMultiListener() {

                    override fun onFooterMoving(footer: RefreshFooter?, isDragging: Boolean, percent: Float, offset: Int, footerHeight: Int, maxDragHeight: Int) {
                        super.onFooterMoving(footer, isDragging, percent, offset, footerHeight, maxDragHeight)
                        if (!isDragging && .2f < percent) {
                            binding?.fragmentMainRefreshView?.finishLoadMore()
                            binding?.fragmentMainRecyclerView?.smoothScrollToPosition(0)
                        }
                    }
                }
            )
        }

        binding?.fragmentMainRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mainAdapter.apply {
                setIndexViewModel(indexViewModel)
                setHeavyViewModel(heavyViewModel)
                setViewModelStoreOwner(this@MainFragment)
            }

            addItemDecoration(object : ItemDecoration() {

                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    when (parent.getChildAdapterPosition(view)) {

                        mainAdapter.arrayList.lastIndex -> {
                            outRect.bottom = 32.roundPx()
                        }

                        else -> {
                        }
                    }
                }
            })

            addOnScrollListener(
                object : OnScrollListener() {

                    override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                        super.onScrollStateChanged(recyclerView, newState)
                        //是否禁用找相似引导提示
                        val isGuideEnable = Poseidon.getBoolean(CommonConstant.SpKey.GUIDE_SIMILARITY_ENABLE, true)
                        if (isGuideEnable) {
                            //出现引导找相似提示，5s后消失,下一次出现，重新启动App在重复上述逻辑
                            val isGuideShow = Poseidon.getBoolean(CommonConstant.SpKey.GUIDE_SIMILARITY_OVER_SHOW, false)
                            if (!isGuideShow) {
                                indexViewModel.recyclerViewScrollState = newState
                            }
                        }
                    }

                    override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                        super.onScrolled(recyclerView, dx, dy)
                        calculateBannerViewIfInViewPort(recyclerView)
                    }
                }
            )
        }

        requestIndexLayoutStruct {
            binding?.fragmentMainRefreshView?.finishRefresh()
            hideSkeleton()

            lifecycleScope.launch {
                delay(1000)
                withContext(Dispatchers.Main) {
                    binding?.fragmentMainRecyclerView?.apply {
                        calculateBannerViewIfInViewPort(this)
                    }
                }
            }
        }
    }

    /**
     * 千淘万漉虽辛苦，吹尽狂沙始到金； 此处实时计算 BannerView 所在的 position 是否在第一条可见和最后一条可见范围内
     * 如果在，则表示 BannerView 在视口中；可以将边界值改成完全可见，则可满足 BannerView 完全可见时才能播放的需求
     */
    private fun calculateBannerViewIfInViewPort(recyclerView: RecyclerView) {
        (recyclerView.layoutManager as LinearLayoutManager?)?.apply {
            val firstPosition = this.findFirstCompletelyVisibleItemPosition()
            val lastPosition = this.findLastCompletelyVisibleItemPosition()
            if (firstPosition > lastPosition) return

            val bannerPosition = mainAdapter.arrayList.indexOfFirst { MainAdapterItemType.BANNER_AREA == it.mainAdapterItemType }
            findViewByPosition(bannerPosition)?.apply {
                val viewHolder = binding?.fragmentMainRecyclerView?.getChildViewHolder(this)
                if (viewHolder is MainAdapter.BannerHolder) {
                    if (bannerPosition in firstPosition..lastPosition) {
                        viewHolder.view.setBannerAutoPlay(true)
                    } else {
                        viewHolder.view.setBannerAutoPlay(false)
                    }
                }
            }
        }
    }

    private fun setBannerViewAutoPlayStart(recyclerView: RecyclerView) {
        (recyclerView.layoutManager as LinearLayoutManager?)?.apply {
            val firstPosition = this.findFirstCompletelyVisibleItemPosition()
            val lastPosition = this.findLastCompletelyVisibleItemPosition()
            if (firstPosition > lastPosition) return

            val bannerPosition = mainAdapter.arrayList.indexOfFirst { MainAdapterItemType.BANNER_AREA == it.mainAdapterItemType }
            findViewByPosition(bannerPosition)?.apply {
                val viewHolder = binding?.fragmentMainRecyclerView?.getChildViewHolder(this)
                if (viewHolder is MainAdapter.BannerHolder) {
                    if (bannerPosition in firstPosition..lastPosition) {
                        viewHolder.view.setBannerAutoPlay(true)
                    } else {
                        viewHolder.view.setBannerAutoPlay(false)
                    }
                }
            }
        }
    }

    private fun setBannerViewAutoPlayStop(recyclerView: RecyclerView) {
        (recyclerView.layoutManager as LinearLayoutManager?)?.apply {
            val firstPosition = this.findFirstCompletelyVisibleItemPosition()
            val lastPosition = this.findLastCompletelyVisibleItemPosition()
            if (firstPosition > lastPosition) return

            val bannerPosition = mainAdapter.arrayList.indexOfFirst { MainAdapterItemType.BANNER_AREA == it.mainAdapterItemType }
            findViewByPosition(bannerPosition)?.apply {
                val viewHolder = binding?.fragmentMainRecyclerView?.getChildViewHolder(this)
                if (viewHolder is MainAdapter.BannerHolder) {
                    viewHolder.view.setBannerAutoPlay(false)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (Poseidon.getBoolean(CommonConstant.SpKey.SYSTEM_IS_GRAY_STYLE)) {
            binding?.root?.grayscaleFilter()
        }
    }

    private fun initSkeleton() {
        binding?.fragmentMainSkeletonViewTopSafetyArea?.layoutParams = ConstraintLayout.LayoutParams(0, statusBarHeight()).apply {
            startToStart = ConstraintLayout.LayoutParams.PARENT_ID
            topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
        }
    }

    private fun hideSkeleton() {
        binding?.fragmentMainSkeletonView?.visibility = View.GONE
    }

    override fun onResume() {
        super.onResume()
        trackLambda("MainPageView")
    }

    override fun onDestroy() {
        binding = null
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any?) {
        when (any) {
            is EntranceCalendarEvent -> {
                binding?.fragmentMainSearchBar?.showCalendarNotify(false)
            }

            is UnicornNavigatorItemClickSelfEvent -> {
                if (0 == any.currentTabIndex) {
                    binding?.fragmentMainRecyclerView?.smoothScrollToPosition(0)
                }
            }

            is IndexNavigationBarSwitchEvent -> {
                if (0 == any.currentPosition) {
                    binding?.fragmentMainRecyclerView?.apply {
                        setBannerViewAutoPlayStart(this)
                    }
                } else {
                    binding?.fragmentMainRecyclerView?.apply {
                        setBannerViewAutoPlayStop(this)
                    }
                }
            }
        }
    }

    /**
     * 请求首页结构数据
     */
    private fun requestIndexLayoutStruct(block: () -> Unit = {}) {
        indexViewModel.doGetCalendarNotice().observe(viewLifecycleOwner) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}

                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        val lastCancelTime = Poseidon.getLong(CommonConstant.SpKey.CALENDAR_NOTICE_CANCEL_TIME, 0L)
                        val shouldShow = if (0L == lastCancelTime) {
                            this
                        } else {
                            if (SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(lastCancelTime) == SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(System.currentTimeMillis())) {
                                false
                            } else {
                                this and true
                            }
                        }

                        binding?.fragmentMainSearchBar?.showCalendarNotify(shouldShow)
                    }
                }
            }
        }

        /* 请求首页框架 */
        indexViewModel.doGetIndexLayoutStruct().observe(viewLifecycleOwner) { indexLayoutResponse ->
            when (indexLayoutResponse) {
                is CacheWrapResponse.Error -> {
                    if (mainAdapter.arrayList.isNotEmpty()) {
                        binding?.fragmentMainRetryView?.visibility = View.GONE
                    } else {
                        binding?.fragmentMainRetryView?.visibility = View.VISIBLE
                    }
                }

                is CacheWrapResponse.Cache -> {
                    val arrayList = arrayListOf<MainAdapterEntity>()
                    val indexLayoutStructList = indexLayoutResponse.cacheResponse?.data ?: arrayListOf()

                    binding?.fragmentMainRetryView?.visibility = View.GONE

                    indexLayoutStructList.forEach { indexLayoutStruct ->
                        when (indexLayoutStruct.cardID) {
                            10001 -> {
                                indexLayoutStruct.info?.let {
                                    val bannerInfo = jsonInit().decodeFromJsonElement<BannerInfo>(it)

                                    arrayList.add(
                                        MainAdapterEntity(
                                            mainAdapterItemType = MainAdapterItemType.BANNER_AREA,
                                            bannerInfo = bannerInfo
                                        )
                                    )
                                }
                            }

                            10002 -> {
                                indexLayoutStruct.info?.let {
                                    arrayList.add(
                                        MainAdapterEntity(
                                            mainAdapterItemType = MainAdapterItemType.KING_KONG_AREA,
                                            kingKongInfo = jsonInit().decodeFromJsonElement<KingKongInfo>(it)
                                        )
                                    )
                                }
                            }

                            10003 -> {
                                indexLayoutStruct.info?.let {
                                    arrayList.add(
                                        MainAdapterEntity(
                                            mainAdapterItemType = MainAdapterItemType.HEAVY_AREA,
                                            heavyInfo = jsonInit().decodeFromJsonElement<HeavyInfo>(it).also { heavyInfo ->
                                                heavyInfo.heavyList.forEach { heavyProductListEntity ->
                                                    heavyProductListEntity.goods.forEach { heavyProductEntity ->
                                                        val cacheWant = Poseidon.getBoolean("${heavyProductEntity.releaseCalendarId}", heavyProductEntity.wanted)
                                                        heavyProductEntity.wanted = cacheWant
                                                    }
                                                }
                                            }
                                        )
                                    )
                                }
                            }

                            10004 -> {
                                indexLayoutStruct.info?.let {
                                    arrayList.add(
                                        MainAdapterEntity(
                                            mainAdapterItemType = MainAdapterItemType.SUPER_POPULARITY_LARGE_AREA,
                                            specialLargeEntity = jsonInit().decodeFromJsonElement<SpecialLargeModuleEntity>(it)
                                        )
                                    )
                                }
                            }

                            10005 -> {
                                indexLayoutStruct.info?.let {
                                    arrayList.add(
                                        MainAdapterEntity(
                                            mainAdapterItemType = MainAdapterItemType.SUPER_POPULARITY_SHORT_AREA,
                                            specialShortEntity = jsonInit().decodeFromJsonElement<SpecialShortModuleEntity>(it)
                                        )
                                    )
                                }
                            }

                            10006 -> {
                                indexLayoutStruct.info?.let {
                                    arrayList.add(
                                        MainAdapterEntity(
                                            mainAdapterItemType = MainAdapterItemType.INSERT_BANNER_ADV_AREA,
                                            insertBannerEntity = jsonInit().decodeFromJsonElement<InsertBannerEntity>(it)
                                        )
                                    )
                                }
                            }

                            10007 -> {
                                indexLayoutStruct.info?.let {
                                    arrayList.add(
                                        MainAdapterEntity(
                                            mainAdapterItemType = MainAdapterItemType.NEW_ARRIVAL_BOOK_AREA,
                                            newArrivalBookModuleEntity = jsonInit().decodeFromJsonElement<NewArrivalBookModuleEntity>(it)
                                        )
                                    )
                                }
                            }

                            10008 -> {
                                indexLayoutStruct.info?.let {
                                    arrayList.add(
                                        MainAdapterEntity(
                                            mainAdapterItemType = MainAdapterItemType.CATEGORY_BOOK_AREA,
                                            categoryModuleEntity = jsonInit().decodeFromJsonElement<CategoryModuleEntity>(it)
                                        )
                                    )
                                }
                            }

                            10009 -> {
                                indexViewModel.updateCategoryBestSellingItemPosition(0)
                                indexViewModel.updateCategoryBestSellingPosition(0)
                                indexLayoutStruct.info?.let {
                                    arrayList.add(
                                        MainAdapterEntity(
                                            mainAdapterItemType = MainAdapterItemType.BEST_SELLING_BOOKS_AREA,
                                            recommendCategoryModuleEntity = jsonInit().decodeFromJsonElement<RecommendCategoryModuleEntity>(it)
                                        )
                                    )
                                }
                            }

                            10010 -> {
                                indexLayoutStruct.info?.let {
                                    arrayList.add(
                                        MainAdapterEntity(
                                            mainAdapterItemType = MainAdapterItemType.SHORT_AREA,
                                            shortEntity = jsonInit().decodeFromJsonElement<ShortModuleEntity>(it)
                                        )
                                    )
                                }
                            }
                        }
                    }

                    indexViewModel.clearCategoryComponent()

                    /* 超高人气 */
                    if (arrayList.fastAny { "HIGH_POPULARITY_SMALL_CARD" == it.categoryModuleEntity?.cardType && it.categoryModuleEntity.categoryLabelList.isEmpty() }
                        && arrayList.fastAny { "HIGH_POPULARITY_BANNER" == it.insertBannerEntity?.cardType && it.insertBannerEntity.bannerList.isEmpty() }) {

                        arrayList.filter { "HIGH_POPULARITY_SMALL_CARD" == it.categoryModuleEntity?.cardType }.forEach {
                            it.categoryModuleEntity?.title = ""
                        }
                    }

                    /* 独家专享 */
                    if (arrayList.fastAny { "EXCLUSIVE_BIG_CARD" == it.specialLargeEntity?.cardType && it.specialLargeEntity.specialLargeEntityList.isEmpty() }
                        && arrayList.fastAny { "EXCLUSIVE_SMALL_CARD" == it.specialShortEntity?.cardType && it.specialShortEntity.specialShortEntityList.isEmpty() }
                        && arrayList.fastAny { "EXCLUSIVE_BANNER" == it.insertBannerEntity?.cardType && it.insertBannerEntity.bannerList.isEmpty() }) {

                        arrayList.filter { "EXCLUSIVE_BIG_CARD" == it.specialLargeEntity?.cardType }.forEach {
                            it.specialLargeEntity?.title = ""
                        }
                        arrayList.filter { "EXCLUSIVE_SMALL_CARD" == it.specialShortEntity?.cardType }.forEach {
                            it.specialShortEntity?.title = ""
                        }
                    }

                    /* 精选新书 */
                    if (arrayList.fastAny { "EXQUISITE_BIG_CARD" == it.newArrivalBookModuleEntity?.cardType && it.newArrivalBookModuleEntity.newArrivalBookEntity.isEmpty() }
                        && arrayList.fastAny { "EXQUISITE_SMALL_CARD" == it.categoryModuleEntity?.cardType && it.categoryModuleEntity.categoryFirstPageList.isEmpty() }
                        && arrayList.fastAny { "EXQUISITE_BANNER" == it.insertBannerEntity?.cardType && it.insertBannerEntity.bannerList.isEmpty() }) {

                        arrayList.filter { "EXQUISITE_BIG_CARD" == it.newArrivalBookModuleEntity?.cardType }.forEach {
                            it.newArrivalBookModuleEntity?.title = ""
                        }
                        arrayList.filter { "EXQUISITE_SMALL_CARD" == it.categoryModuleEntity?.cardType }.forEach {
                            it.categoryModuleEntity?.title = ""
                        }
                    }

                    /* 畅销推荐&分类畅销 */
                    if (arrayList.fastAny { "SELL_WELL_RECOMMEND" == it.recommendCategoryModuleEntity?.cardType && it.recommendCategoryModuleEntity.recommendFirstPageList.isEmpty() }
                        && arrayList.fastAny { "CATEGORY_SELL_WELL" == it.categoryModuleEntity?.cardType && it.categoryModuleEntity.categoryFirstPageList.isEmpty() }
                        && arrayList.fastAny { "SELL_WELL_RECOMMEND_BANNER" == it.insertBannerEntity?.cardType && it.insertBannerEntity.bannerList.isEmpty() }) {

                        arrayList.filter { "SELL_WELL_RECOMMEND" == it.recommendCategoryModuleEntity?.cardType }.forEach {
                            it.recommendCategoryModuleEntity?.recommendTitle = ""
                        }
                        arrayList.filter { "CATEGORY_SELL_WELL" == it.categoryModuleEntity?.cardType }.forEach {
                            it.categoryModuleEntity?.title = ""
                        }
                    }

                    /* 即将上架 */
                    if (arrayList.fastAny { "SOON_UP_BIG_CARD" == it.newArrivalBookModuleEntity?.cardType && it.newArrivalBookModuleEntity.newArrivalBookEntity.isEmpty() }
                        && arrayList.fastAny { "SOON_UP_SMALL_CARD" == it.categoryModuleEntity?.cardType && it.categoryModuleEntity.categoryFirstPageList.isEmpty() }
                        && arrayList.fastAny { "SOON_UP_BANNER" == it.insertBannerEntity?.cardType && it.insertBannerEntity.bannerList.isEmpty() }) {

                        arrayList.filter { "SOON_UP_BIG_CARD" == it.newArrivalBookModuleEntity?.cardType }.forEach {
                            it.newArrivalBookModuleEntity?.title = ""
                        }
                        arrayList.filter { "SOON_UP_SMALL_CARD" == it.categoryModuleEntity?.cardType }.forEach {
                            it.categoryModuleEntity?.title = ""
                        }
                    }

                    mainAdapter.insert(arrayList)
                }
            }

            block()
        }
    }
}