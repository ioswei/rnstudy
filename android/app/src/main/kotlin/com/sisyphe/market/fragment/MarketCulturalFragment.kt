package com.sisyphe.market.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ChildrenHallViewModel
import com.sisyphe.framework.BasePagerAdapter

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.CommonTabAdapter
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.framework.widget.GeneralSearchBarView
import com.sisyphe.gaea.pojo.response.MoreRecommendQueryTabResponse
import com.sisyphe.mobile.databinding.LibMarketFragmentCulturalMuseumBinding
import com.sisyphe.market.event.AppbarOffsetEvent
import com.sisyphe.market.event.CulturalMuseumRecommendBackTopEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import kotlin.math.abs

/**
 * 商城文创馆首页(Fragment碎片)
 */
@Route(path = Router.FragmentScope.marketCulturalFragment)
@AndroidEntryPoint
class MarketCulturalFragment : Fragment() {

    lateinit var binding: LibMarketFragmentCulturalMuseumBinding

    private val childrenHallViewModel: ChildrenHallViewModel by viewModels()

    private val categoryList = ArrayList<MoreRecommendQueryTabResponse.DataBean>()
    private val mFragments = mutableListOf<Fragment>()

    private val recommendAdapter by lazy { BasePagerAdapter(childFragmentManager, mFragments) }

    /**
     * 推荐标题可见
     */
    private var recommendTitleVisible = true

    /**
     * 用于懒加载
     */
    @Volatile
    private var onVisible = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = LibMarketFragmentCulturalMuseumBinding.inflate(layoutInflater)

        //用于懒加载
        onVisible = true
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().setStatusBarColor(android.R.color.transparent)
        requireActivity().statusBarLightModeFullScreen()
        ARouter.getInstance().inject(this)

        binding.libMarketFragmentCulturalMuseumAppBar.addOnOffsetChangedListener { _, verticalOffset ->
            val maxScale = 40f
            val maxAllowHeight =
                binding.libMarketFragmentCulturalMuseumSearchView.getSearchHeight() / 2
            val offset = abs(verticalOffset)
            val percentage = if (maxAllowHeight == 0) {
                0f
            } else if (offset > maxAllowHeight) {
                1f
            } else {
                offset.toFloat() / maxAllowHeight.toFloat()
            }
            EventBus.getDefault().post(AppbarOffsetEvent(verticalOffset))

            val dealValue = 1f - percentage
            val paddingValue = maxScale - maxScale * dealValue
            binding.libMarketFragmentCulturalMuseumSearchView.apply {
                setSearchAlpha(dealValue)
                setPadding(paddingValue.roundPx(), 0, paddingValue.roundPx(), 0)
            }
        }
        binding.libMarketFragmentCulturalMuseumSearchView.apply {
            setSearchBar(
                pageType = GeneralSearchBarView.PageType.Culture,
                activity = activity,
                isPreClick = true
            )
            setShopCartVisibility(View.GONE)
        }

        initView()
        setRefreshListener()
    }

    override fun onResume() {
        super.onResume()
        //用于懒加载
        if (onVisible) {
            initData()
            onVisible = false
        }
    }

    private fun initView() {
        binding.libMarketFragmentCulturalMuseumAppBar.apply {
            addOnOffsetChangedListener { appBarLayout, verticalOffset ->
                /* 判断更多推荐标题是否可见 */
                if (!recommendTitleVisible && abs(verticalOffset) != appBarLayout.totalScrollRange) {
                    recommendTitleVisible = true
                    EventBus.getDefault().post(
                        CulturalMuseumRecommendBackTopEvent(isNeedScrollTop = true)
                    )
                    binding.libMarketFragmentCulturalMuseumRecommendIndicatorDivide.apply {
                        visibility = View.INVISIBLE
                    }
                } else if (recommendTitleVisible && abs(verticalOffset) == appBarLayout.totalScrollRange) {
                    recommendTitleVisible = false
                    binding.libMarketFragmentCulturalMuseumRecommendIndicatorDivide.apply {
                        visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun initData() {
        binding.libMarketFragmentCulturalMuseumKingDistrictView.refresh()
        binding.libMarketFragmentCulturalMuseumBannerAdvView.refresh()
        binding.libMarketFragmentCulturalMuseumMarketingView.refresh()
        binding.libMarketFragmentCulturalMuseumImportantView.refresh()

        getRecommendData()
    }

    private fun setRefreshListener() {
        binding.libMarketFragmentCulturalMuseumRefreshLayout.apply {
            setEnableHeaderTranslationContent(false)
            setEnableLoadMore(false)
            setOnRefreshListener {
                getRecommendData()

                //用于判断是否请求完成
                var resultCount = 0
                val totalCount = 1
                binding.libMarketFragmentCulturalMuseumBannerAdvView.refresh {
                    ++resultCount
                    refreshFinish(resultCount, totalCount)
                }
            }
        }
    }

    private fun refreshFinish(resultCount: Int, totalCount: Int) {
        if (resultCount == totalCount) {
            binding.libMarketFragmentCulturalMuseumRefreshLayout.finishRefresh()
            //由于接口请求过多导致动画卡顿，所以后置较高并非得接口
            binding.libMarketFragmentCulturalMuseumMarketingView.refresh()
            binding.libMarketFragmentCulturalMuseumImportantView.refresh()
        }
    }

    /**
     * 获取更多推介分类
     */
    private fun getRecommendData() {
        childrenHallViewModel.moreRecommendQueryTab().observe(viewLifecycleOwner) {
            it.response?.let { response ->
                categoryList.apply {
                    clear()
                    addAll(response.data)
                    initRecommendIndicator()
                }
            } ?: it.errorResponse?.let { errorResponse ->
                activity?.toast(errorResponse.errorMessage)
            }
        }
    }

    /**
     * 初始化更多推荐tab
     */
    private fun initRecommendIndicator() {
        binding.libMarketFragmentCulturalMuseumRecommendPager.adapter = recommendAdapter
        mFragments.clear()
        categoryList.forEach { category ->
            mFragments.add(
                ARouter.getInstance()
                    .build(Router.FragmentScope.culturalMuseumRecommendFragment)
                    .withParcelable(CommonConstant.BundleKey.CATEGORY_INFO, category)
                    .navigation() as Fragment
            )
        }
        recommendAdapter.notifyDataSetChanged()
        val titleList = mutableListOf<String>()
        categoryList.forEach {
            titleList.add(it.tabName)
        }
        initMagicIndicator(
            context = context,
            indicator = binding.libMarketFragmentCulturalMuseumRecommendIndicator,
            titleList = titleList,
            viewPager = binding.libMarketFragmentCulturalMuseumRecommendPager,
            indicatorStyle = CommonTabAdapter.INDICATOR_STYLE_NINE
        )
    }

}