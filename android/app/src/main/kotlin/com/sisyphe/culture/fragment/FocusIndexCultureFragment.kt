package com.sisyphe.culture.fragment

import android.graphics.Color
import android.graphics.Rect
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.viewModel.CultureViewModel
import com.gaea.viewModel.SearchViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.mobile.R
import com.sisyphe.culture.adapter.FocusIndexCultureAdapter
import com.sisyphe.mobile.databinding.LibCultureFragmentFocusIndexCultureBinding
import com.sisyphe.framework.BaseBindingFragment
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.FeedTopEvent
import com.sisyphe.framework.event.SelectCityEvent
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.pojo.request.CityCultureActivityListRequest
import com.sisyphe.gaea.pojo.request.SearchShadingRequest
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.gaea.pojo.response.FontColor

import com.sisyphe.framework.networkAvailable
import com.sisyphe.scan.dialog.ScanISBNBottomSheetDialog
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject


@Route(path = Router.FragmentScope.focusIndexCultureFragment, name = "聚焦首页-文化活动")
@AndroidEntryPoint
class FocusIndexCultureFragment : BaseBindingFragment<LibCultureFragmentFocusIndexCultureBinding>() {

    private val cultureViewModel: CultureViewModel by viewModels()

    @Inject
    lateinit var focusIndexCultureAdapter: FocusIndexCultureAdapter

    private val searchNewViewModel: SearchViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private var pageIndex: Int = 0

    private var cityEntity = CityListResponse.CityBean(
        cityAddressName = "全国"
    )

    private var skeleton: ViewSkeletonScreen? = null

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    override fun initView() {
        if (!EventBus.getDefault().isRegistered(this)) EventBus.getDefault().register(this)
        if (focusIndexCultureAdapter.itemCount == 0) {
            skeleton = SkeletonUtil.show(mViewBinding.libCultureFragmentFocusIndexCultureRefresh, R.layout.lib_skeleton_fragment_focus_index_culture)
        }
        mViewBinding.libCultureFragmentFocusIndexCultureRefresh.apply {
            setOnRefreshListener {
                getData(true)
            }
            setOnLoadMoreListener {
                getData()
            }
        }
        mViewBinding.libCultureFragmentFocusIndexCultureSearchScan.setRepeatClickListener {
            ScanISBNBottomSheetDialog().showNow(childFragmentManager, "ScanISBNBottomSheetDialog")
        }
        mViewBinding.libCultureFragmentFocusIndexCultureCart.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.shoppingCart)
                .navigation()
        }
        mViewBinding.libCultureFragmentFocusIndexCultureRecyclerView.apply {
            layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL).apply {
                gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_NONE
            }
            adapter = focusIndexCultureAdapter
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    if (parent.getChildAdapterPosition(view) != 0) {
                        val layoutParams = view.layoutParams as StaggeredGridLayoutManager.LayoutParams
                        val spanIndex = layoutParams.spanIndex
                        /*if (spanIndex == 0) {
                            // left
                            outRect.left = 0
                            outRect.right = 6f.roundPx()
                        } else {
                            outRect.right = 13f.roundPx()
                            outRect.left = 0
                        }*/
                        //outRect.bottom = 11f.roundPx()
                    } else {
                        outRect.right = 7f.roundPx()
                    }
                }
            })
        }
        initFailed()
    }

    override fun onVisibleChange(isVisible: Boolean) {
        if (isVisible) {
            requestShoppingCartCount()
        }
    }

    override fun loadDataLazy() {
        mViewBinding.libCultureFragmentFocusIndexCultureFailed.setThemeColor(-1)
        focusIndexCultureAdapter.insertHeadData(mutableListOf(cityEntity))
        getData(true)

        searchNewViewModel.getShadingByChannel(SearchShadingRequest(searchShadingChannel = "2"))
            .observe(viewLifecycleOwner) {
                val shadingList = mutableListOf<String>()
                it.cacheResponse?.data.let { list ->
                    list?.forEach { shading ->
                        shadingList.add(shading.shadingKey)
                    }
                }
                if (shadingList.isEmpty()) shadingList.add("搜索")
                mViewBinding.libCultureFragmentFocusIndexCultureMarquee.startWithList(shadingList)
                mViewBinding.libCultureFragmentFocusIndexCultureMarquee.setOnItemClickListener { position, _ ->
                    ARouter.getInstance().build(Router.ActivityScope.searchNewActivity).withString(
                        CommonConstant.BundleKey.SEARCH_SHADING, shadingList[position]
                    ).withString(CommonConstant.BundleKey.SOURCE_FROM, "文化活动").navigation()
                }
            }

        when (Poseidon.getInt(CommonConstant.Config.FONT_COLOR, 0)) {
            FontColor.WHITE.code -> {
                mViewBinding.libCultureFragmentFocusIndexCultureIndexSelectedSearchBg.alpha = 0.3f
                mViewBinding.libCultureFragmentFocusIndexCultureMarquee.setTextColor(Color.parseColor("#ffffff"))
                mViewBinding.libCultureFragmentFocusIndexCultureSearchIcon.setColorFilter(Color.parseColor("#dfe2ed"))
                mViewBinding.libCultureFragmentFocusIndexCultureSearchScan.setColorFilter(Color.parseColor("#ffffff"))
                mViewBinding.libCultureFragmentFocusIndexCultureCart.setColorFilter(Color.parseColor("#ffffff"))
            }

            else -> {
                mViewBinding.libCultureFragmentFocusIndexCultureIndexSelectedSearchBg.alpha = 0.5f
                mViewBinding.libCultureFragmentFocusIndexCultureMarquee.setTextColor(Color.parseColor("#7a7a7a"))
                mViewBinding.libCultureFragmentFocusIndexCultureSearchIcon.setColorFilter(Color.parseColor("#939393"))
                mViewBinding.libCultureFragmentFocusIndexCultureSearchScan.setColorFilter(Color.parseColor("#939393"))
                mViewBinding.libCultureFragmentFocusIndexCultureCart.setColorFilter(Color.parseColor("#000000"))
            }
        }
    }

    private fun getData(isFirstPage: Boolean = false) {
        if (isFirstPage) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        cultureViewModel.getCityCultureActivityList(
            CityCultureActivityListRequest(
                cityName = if (cityEntity.cityAddressName == "全国") {
                    ""
                } else {
                    cityEntity.cityAddressName.replace("市", "")
                },
                pageNum = pageIndex,
                pageSize = 20,
            )
        ).observe(this.viewLifecycleOwner) {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    focusIndexCultureAdapter.insertData(response.data.records)
                    skeleton?.hide()
                    skeleton = null
                } else {
                    focusIndexCultureAdapter.updateData(response.data.records)
                }
                onFailed(FailedView.FAILED_NORMAL)
                if (response.data.hasNextPage) {
                    mViewBinding.libCultureFragmentFocusIndexCultureRefresh.setEnableLoadMore(true)
                } else {
                    mViewBinding.libCultureFragmentFocusIndexCultureRefresh.setEnableLoadMore(false)
                }
            } ?: it.errorResponse?.let {
                onFailed(FailedView.FAILED_FAIL)
                skeleton?.hide()
                skeleton = null
            }
            mViewBinding.libCultureFragmentFocusIndexCultureRefresh.apply {
                finishLoadMore()
                finishRefresh()
            }
        }
    }

    /**
     * 获取购物车商品数量
     */
    private fun requestShoppingCartCount() {
        // 获取购物车数量，因为购物车数量需要在界面现实是刷新，所以写在这里
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {
            shoppingCartViewModel.getShoppingCartNumber().observe(viewLifecycleOwner) { wrapResponse ->
                val response = wrapResponse.response
                if (null != response) {
                    mViewBinding.libCultureFragmentFocusIndexCultureCartNum.setBadgeText(response.data)
                } else {
                    mViewBinding.libCultureFragmentFocusIndexCultureCartNum.setBadgeText(0)
                }
            }
        } else {
            mViewBinding.libCultureFragmentFocusIndexCultureCartNum.setBadgeText(0)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun eventCallBack(event: Any) {
        when (event) {
            // 底部导航栏切换
            is FeedTopEvent -> {
                if (event.index == 0 && !isHidden) {
                    mViewBinding.libCultureFragmentFocusIndexCultureRecyclerView.scrollToPosition(0)
                }
            }

            is SelectCityEvent -> {
                if (event.comeFromInfo == Router.FragmentScope.focusIndexCultureFragment) {
                    mViewBinding.libCultureFragmentFocusIndexCultureFailed.setFailedType(FailedView.FAILED_NORMAL)
                    cityEntity.cityAddressName = event.cityName
                    cityEntity.provinceAddressName = event.provinceName
                    focusIndexCultureAdapter.insertHeadData(mutableListOf(cityEntity))
                    getData(true)
                }
            }
        }
    }

    private fun initFailed() {
        mViewBinding.libCultureFragmentFocusIndexCultureFailed.apply {
            setFailedDataTips("当前暂无文化活动")
            setViewBackGround(Color.parseColor("#00000000"))
            setRefreshShow(true)
            setRefreshShowNoData(true, "查看全国")
            setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
                override fun onRefresh() {
                    if (nowFailedType == FailedView.V2_NO_DATA) {
                        setFailedType(FailedView.FAILED_NORMAL)
                        cityEntity = CityListResponse.CityBean(
                            cityAddressName = "全国"
                        )
                        loadDataLazy()
                    } else {
                        setFailedType(FailedView.FAILED_NORMAL)
                        mViewBinding.libCultureFragmentFocusIndexCultureRefresh.autoRefresh()
                    }
                }
            })
        }
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            /*有网络*/
            if ((mViewBinding.libCultureFragmentFocusIndexCultureRecyclerView.adapter?.itemCount
                    ?: 0) <= 1
            ) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    mViewBinding.libCultureFragmentFocusIndexCultureFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    mViewBinding.libCultureFragmentFocusIndexCultureFailed.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                mViewBinding.libCultureFragmentFocusIndexCultureFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if ((mViewBinding.libCultureFragmentFocusIndexCultureRecyclerView.adapter?.itemCount
                    ?: 0) <= 1
            ) {
                mViewBinding.libCultureFragmentFocusIndexCultureFailed.setFailedType(FailedView.V2_NET_FAIL)
            }
            activity?.toast("网络不可用，请稍后再试")
        }
    }
}