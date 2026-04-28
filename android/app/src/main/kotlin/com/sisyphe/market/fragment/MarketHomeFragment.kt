package com.sisyphe.market.fragment

import BookFlippingHeaderView
import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.ViewCompat.TYPE_TOUCH
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.MarketHomeViewModel
import com.gaea.viewModel.MessageViewModel
import com.google.android.material.appbar.AppBarLayout
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.LinearTopSmoothScroller
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.event.EntranceCalendarEvent
import com.sisyphe.framework.event.FeedTopEvent
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.GeneralSearchBarView
import com.sisyphe.gaea.pojo.request.AllMessageCountRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketFragmentMarketHomeBinding
import com.sisyphe.market.fragment.view.MarketHomeFooterView
import com.sisyphe.market.fragment.view.MarketHomeKingView
import com.sisyphe.market.fragment.view.adapter.MarketHomeCeilingAdapter

import com.sisyphe.framework.networkAvailable
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.framework.trackLambda
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject
import kotlin.math.abs


/**
 * 商城首页(Fragment碎片)
 */
@Route(path = Router.FragmentScope.marketIndexFragment)
@AndroidEntryPoint
class MarketHomeFragment : Fragment() {

    private lateinit var binding: LibMarketFragmentMarketHomeBinding

    private val messageViewModel: MessageViewModel by viewModels()

    private val marketHomeViewModel: MarketHomeViewModel by viewModels()

    /**
     * 分类楼层适配器
     */
    @Inject
    lateinit var mAdapter: MarketHomeCeilingAdapter

    /**
     * 吸顶后，分类楼层滚动指定处理（指定RecyclerView到Position指定位置）
     */
    private val linearScroller by lazy {
        LinearTopSmoothScroller(context)
    }

    //骨架屏
    private var skeleton: ViewSkeletonScreen? = null

    //是否已加载骨架屏
    private var isLoadSkeleton = false

    //当前顶部banner焦点图配置颜色，用于背景渐变色
    private var currentBannerConfigColor = "#FFFFFF"

    //用于懒加载
    @Volatile
    private var onVisible = false

    /**
     * 请求数据模块数量（一共9个模块：1.banner、2.金刚区、3.活动楼层、4.营销楼层、5.新人专区、6.西西弗榜单、7.大家都在看、8.热门策划、9.分类楼层）
     */
    private val refreshModelCount = 9

    //点击TableIndicator时，限制楼层列表滚动时联动
    private var isClickTableIndicator = false

    private var currentScrollPosition = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = LibMarketFragmentMarketHomeBinding.inflate(inflater)
        //用于懒加载
        onVisible = true
        return binding.root
    }

    /**
     * 请求未读消息数量
     */
    private fun requestMessageCount() {
        if (LoginJumpUtils.isLoginJump(requireActivity(), false)) {
            messageViewModel.getAllMessageCount(
                AllMessageCountRequest(
                    arrayListOf(1, 2, 5, 7, 8, 9, 10)
                )
            ).observe(viewLifecycleOwner) { response ->
                when (response) {
                    is RemoteWrapResponse.Error -> {
                        binding.libMarketHomeSearchBar.setMessageCount(0)
                    }

                    is RemoteWrapResponse.Success -> {
                        val messageCount = response.response?.data?.total ?: 0

                        binding.libMarketHomeSearchBar.setMessageCount(messageCount)
                    }
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //设置搜索栏在状态栏下方显示
        binding.libMarketHomeSearchBar.apply {
            setSearchBar(
                pageType = GeneralSearchBarView.PageType.Market,
                activity = activity,
                isPreClick = true
            )
            setBackgroundColor(Color.parseColor("#00000000"))
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                topMargin = statusBarHeight()
            }
            setMenuOnClickListener {
                ARouter.getInstance().build(Router.ActivityScope.messageNotify).navigation()
            }
        }

        binding.libMarketHomeContentBanner.setBlock { bean, startColor ->
            currentBannerConfigColor = bean.colorImg
            changeBackColor(
                Color.parseColor(startColor),
                Color.parseColor(currentBannerConfigColor)
            )
        }

        initView()

        initFailed()

        onFailed(FailedView.V2_DEFAULT_LOADING)

        requestMessageCount()
    }

    override fun onResume() {
        super.onResume()
        //用于懒加载
        if (onVisible) {
            dealStatistics()
            requestRefresh()
            onVisible = false
        } else {
            binding.libMarketHomeContentNewPeople.upData(block = { })
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) {
            //埋点处理
            dealStatistics()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is FeedTopEvent -> {
                if (event.index == 1) {
                    smoothScrollToTop()
                }
            }

            is EntranceCalendarEvent -> {
                requestMessageCount()
            }
        }
    }

    /**
     * 背景的动态切换
     */
    private fun changeBackColor(startColor: Int, endColor: Int) {
        val colorAnimation = ValueAnimator.ofObject(ArgbEvaluator(), startColor, endColor)
        colorAnimation.addUpdateListener { animator ->
            val animatedValue = animator.animatedValue as Int
            binding.libMarketHomeTopBackground.background = dynamicGradientDrawable(animatedValue)
        }
        colorAnimation.duration = 500
        colorAnimation.start()
    }

    /**
     * 页面曝光处理
     */
    private fun dealStatistics() {
        //埋点处理
        trackLambda("OnlineStorePageView")
    }

    private fun initView() {
        //处理骨架屏加载
        if (!isLoadSkeleton) {
            isLoadSkeleton = true
            skeleton = binding.libMarketHomeSkeleton.let {
                SkeletonUtil.show(it, R.layout.lib_skeleton_fragment_market_home)
            }
        }

        //金刚区前3个跳转监听设置
        binding.libMarketHomeContentKing.setBlock { _, jumpType, _ ->
            when (jumpType) {
                MarketHomeKingView.JumpType.Sell -> {
                    //营销楼层
                    scrollToViewTop(binding.libMarketHomeContentSell)
                }

                MarketHomeKingView.JumpType.NewPersonal -> {
                    //新人专区
                    scrollToViewTop(binding.libMarketHomeContentNewPeople)
                }

                MarketHomeKingView.JumpType.Charts -> {
                    //热门区（榜单）
                    scrollToViewTop(binding.libMarketHomeContentCharts)
                }

                MarketHomeKingView.JumpType.FloorCategory -> {
                    //分类楼层
                    scrollToViewTop(binding.libMarketHomeContentCategoryFloor)
                }

                else -> {}
            }
        }

        //处理顶部下拉刷新，禁用加载更多设置
        binding.libMarketHomeRefresh.setEnableLoadMore(false)
        //底部上拉回到顶部，禁用刷新设置
        binding.libMarketHomeLoadMore.setEnableRefresh(false)
        binding.libMarketHomeLoadMore.setEnableAutoLoadMore(false)
        binding.libMarketHomeLoadMore.setRefreshFooter(MarketHomeFooterView(requireContext()))
        binding.libMarketHomeRefresh.apply {
            setRefreshHeader(BookFlippingHeaderView(context = context, theme = BookFlippingHeaderView.Theme.WHITE))

            setOnRefreshListener {
                requestRefresh()
                requestMessageCount()
            }
        }

        //处理下拉回到收顶部
        binding.libMarketHomeLoadMore.apply {
            setOnLoadMoreListener {
                this.finishLoadMore()
                smoothScrollToTop()
            }
        }

        //绑定RecyclerView的Adapter
        binding.libMarketHomeContentCeilingRecyclerView.apply {
            //底部营销分类楼层（吸顶滚动列表）
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter

            setOnScrollChangeListener { _, _, _, _, _ ->
                val position =
                    (layoutManager as? LinearLayoutManager)?.findFirstVisibleItemPosition()
                if (!isClickTableIndicator) {
                    val item = position?.let { mAdapter.getItem(it) }
                    val floorId = item?.id ?: ""
                    binding.libMarketHomeCeilingTableIndicator.onScrollSelectItem(floorId = floorId)
                }
                if (isClickTableIndicator && position == currentScrollPosition) {
                    isClickTableIndicator = false
                }
            }
        }
        binding.libMarketHomeAppBar.apply {
            //监听处理Appbar吸顶或者展开
            addOnOffsetChangedListener(object :
                AppBarLayoutStateChangeListener() {
                override fun onStateChanged(appBarLayout: AppBarLayout, state: State) {
                    when (state) {
                        State.EXPANDED -> {
                            //展开
                            binding.libMarketHomeCeilingTableIndicator.dealCeilingColor(false)
                            //吸顶分类列表选中第一个处理
                            binding.libMarketHomeCeilingTableIndicator.onScrollSelectItem(
                                position = 0,
                                floorId = ""
                            )
                        }

                        State.COLLAPSED -> {
                            //吸顶
                            binding.libMarketHomeCeilingTableIndicator.dealCeilingColor(
                                true,
                                currentBannerConfigColor
                            )
                        }

                        State.INTERMEDIATE -> {
                            //中间状态
                            binding.libMarketHomeCeilingTableIndicator.dealCeilingColor(false)
                            if (binding.libMarketHomeCeilingTableIndicator.getCurrentPosition() == 0) {
                                binding.libMarketHomeContentCeilingRecyclerView.layoutManager?.startSmoothScroll(
                                    linearScroller.apply {
                                        targetPosition = 0
                                    })
                            }
                        }
                    }
                }


                override fun onScrollChanged(appBarLayout: AppBarLayout, verticalOffset: Int) {
                    val isGlobalVisible = binding.libMarketHomeContentBanner.getGlobalVisibleRect(Rect())
                    if (isGlobalVisible) {
                        binding.libMarketHomeContentBanner.setAutoPlay(true)
                    } else {
                        binding.libMarketHomeContentBanner.setAutoPlay(false)
                    }
                }

            })
        }
        binding.libMarketHomeCeilingTableIndicator.setBlock { _, bean ->
            //列表先吸顶
            scrollToTop()
            //分类列表置顶
            isClickTableIndicator = true

            binding.libMarketHomeContentCeilingRecyclerView.layoutManager?.startSmoothScroll(
                linearScroller.apply {
                    targetPosition = mAdapter.getItemPosition(bean)
                    currentScrollPosition = mAdapter.getItemPosition(bean)
                })
        }

        binding.libMarketHomeSearchBar.setMoreMenuIcon(R.drawable.lib_framework_svg_message_black)
    }

    /**
     * 直接回到页面顶部
     */
    private fun scrollToTop(isSoonCeiling: Boolean = true) {
        binding.libMarketHomeAppBar.apply {
            val behavior = (layoutParams as CoordinatorLayout.LayoutParams).behavior
            if (behavior is AppBarLayout.Behavior) {
                if (isSoonCeiling) {
                    //快速滑动实现吸顶效果
                    behavior.topAndBottomOffset =
                        -this.height + binding.libMarketHomeCeilingTableIndicator.height
                    binding.libMarketHomeCeilingTableIndicator.dealCeilingColor(
                        true,
                        currentBannerConfigColor
                    )
                } else {
                    //快速滑动到顶部
                    if (behavior.topAndBottomOffset != 0) {
                        behavior.topAndBottomOffset = 0
                    }
                }
            }
        }
    }

    /**
     * 平滑回到页面顶部
     */
    private fun smoothScrollToTop() {
        //回到顶部
        (binding.libMarketHomeContentCeilingRecyclerView.layoutManager as LinearLayoutManager)
            .startSmoothScroll(linearScroller.apply {
                targetPosition = 0
            })
        //解决折叠列表未回到顶部的问题
        binding.libMarketHomeContentCeilingRecyclerView.postDelayed({
            binding.libMarketHomeAppBar.apply {
                setExpanded(true)
            }
        }, 500)
    }

    /**
     * 滚动到指定View位置,请使用TYPE_TOUCH，勿使用TYPE_NON_TOUCH
     */
    private fun scrollToViewTop(targetView: View) {
        val location = IntArray(2)
        targetView.getLocationOnScreen(location)
        val scrollHeight = location[1] - statusBarHeight() - binding.libMarketHomeSearchBar.height
        val behavior =
            (binding.libMarketHomeAppBar.layoutParams as CoordinatorLayout.LayoutParams).behavior //as SmoothScrollAppBarLayoutBehavior
        behavior?.onNestedPreScroll(
            binding.libMarketHomeCoordinator,
            binding.libMarketHomeAppBar,
            targetView,
            0,
            scrollHeight,
            intArrayOf(0, 0),
            TYPE_TOUCH
        )
    }


    /**
     * 动态改变渐变Shape图片颜色
     */
    private fun dynamicGradientDrawable(startColor: Int): GradientDrawable {
        val colors = try {
            intArrayOf(startColor, startColor, Color.parseColor("#FFFFFF"))
        } catch (e: Exception) {
            intArrayOf(
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#FFFFFF")
            )
        }
        val drawable = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors)
        drawable.gradientType = GradientDrawable.LINEAR_GRADIENT

        return drawable
    }

    /************************************************* 网络刷新和处理请求失败 *******************************************************/
    private fun requestRefresh() {
        if (!context.networkAvailable()) {
            binding.libMarketHomeRefresh.finishRefresh()
            onFailed(FailedView.FAILED_DEFAULT)
            context?.toast("网络不可用，请稍后再试")
        } else {
            var count = 0
            //数据模块刷新
            binding.libMarketHomeContentBanner.upData(block = { isRefreshFinish(++count) })
            binding.libMarketHomeContentKing.upData(block = { isRefreshFinish(++count) })
            binding.libMarketHomeContentActModel.upData(block = { isRefreshFinish(++count) })
            binding.libMarketHomeContentSell.upData(block = { isRefreshFinish(++count) })
            binding.libMarketHomeContentNewPeople.upData(block = { isRefreshFinish(++count) })
            binding.libMarketHomeContentCharts.upData(block = { isRefreshFinish(++count) })
            binding.libMarketHomeContentHotWords.upData(block = { isRefreshFinish(++count) })
            binding.libMarketHomeContentHotPlan.upData(block = { isRefreshFinish(++count) })

            categoryFloor(block = { isRefreshFinish(++count) })
        }
    }

    private val trojan by lazy { Trojan.getFactory(MarketHomeFragment::class.java) }

    /**
     * 刷新完成
     */
    private fun isRefreshFinish(count: Int) {
        trojan.debug("count: $count")
        if (refreshModelCount == count) {
            //刷新完成并隐藏骨架屏
            binding.libMarketHomeRefresh.finishRefresh()
            hideSkeleton()
        }
    }

    /**
     * 初始化失败控件
     */
    private fun initFailed() {
        binding.libMarketHomeFailView.setRefreshShow(true)

        binding.libMarketHomeFailView.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestRefresh()
            }
        })
    }

    /**
     * 处理失败类型
     */
    private fun onFailed(failType: Int) {
        binding.libMarketHomeRefresh.finishRefresh()
        when (failType) {
            FailedView.V2_NET_FAIL -> {
                binding.libMarketHomeFailView.setFailedType(FailedView.V2_NET_FAIL)
            }

            FailedView.V2_NO_DATA -> {
                binding.libMarketHomeFailView.setFailedType(FailedView.V2_NO_DATA)
            }

            FailedView.V2_FAILED_FAIL -> {
                binding.libMarketHomeFailView.setFailedType(FailedView.V2_FAILED_FAIL)
                requireContext().toast("加载失败，请稍后重试")
            }

            else -> {
                /*有网络*/
                binding.libMarketHomeFailView.setFailedType(failType)
            }
        }
    }

    /**
     * 骨架屏隐藏
     */
    private fun hideSkeleton() {
        if (skeleton != null) {
            skeleton?.hide()
            skeleton = null
            binding.libMarketHomeSkeleton.visibility = View.GONE
        }
    }

    /**
     * 请求分类楼层数据（楼层分类、楼层广告、楼层商品）
     */
    private fun categoryFloor(block: (() -> Unit)? = null) {
        marketHomeViewModel.marketHomeCategoryFloorList().observe(viewLifecycleOwner) { response ->
            when (response) {
                is CacheWrapResponse.Cache -> {
                    val allCategoryList = response.cacheResponse?.data
                    val categoryList = allCategoryList?.filter { data ->
                        data.type == "STYLE_ONE" ||
                                data.type == "STYLE_TWO" ||
                                data.type == "STYLE_THREE" ||
                                data.type == "STYLE_FOUR"
                    }
                    if (categoryList?.isNotEmpty() == true) {
                        categoryList[0].isSelect = true
                    }

                    //处理分类
                    binding.libMarketHomeCeilingTableIndicator.setData(
                        categoryList?.toMutableList() ?: mutableListOf()
                    )
                    //处理楼层列表
                    mAdapter.setData(allCategoryList)
                    block?.invoke()
                }

                is CacheWrapResponse.Error -> {
                    block?.invoke()
                }
            }
        }
    }
}

/**
 * AppBarLayout监听，用于处理吸顶状态
 */
abstract class AppBarLayoutStateChangeListener : AppBarLayout.OnOffsetChangedListener {
    enum class State {
        EXPANDED,  //展开
        COLLAPSED,  //折叠
        INTERMEDIATE //中间状态
    }

    //AppBarLayout的当前状态
    private var mCurrentState = State.INTERMEDIATE

    //记录上一次滚动偏移量
    private var previousVerticalOffset = 0

    override fun onOffsetChanged(appBarLayout: AppBarLayout, verticalOffset: Int) {
        mCurrentState = if (verticalOffset == 0) {
            if (mCurrentState !== State.EXPANDED) {
                onStateChanged(appBarLayout, State.EXPANDED)
            }
            State.EXPANDED
        } else if (abs(verticalOffset) >= appBarLayout.totalScrollRange) {
            if (mCurrentState !== State.COLLAPSED) {
                onStateChanged(appBarLayout, State.COLLAPSED)
            }
            State.COLLAPSED
        } else {
            if (mCurrentState !== State.INTERMEDIATE) {
                onStateChanged(appBarLayout, State.INTERMEDIATE)
            }
            State.INTERMEDIATE
        }
        if (previousVerticalOffset != verticalOffset) {
            onScrollChanged(appBarLayout, verticalOffset)
        }
        previousVerticalOffset = verticalOffset
    }

    abstract fun onStateChanged(appBarLayout: AppBarLayout, state: State)
    abstract fun onScrollChanged(appBarLayout: AppBarLayout, verticalOffset: Int)

}