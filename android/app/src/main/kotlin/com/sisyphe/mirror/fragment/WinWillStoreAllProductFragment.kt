package com.sisyphe.mirror.fragment

import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.NdoorViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.ListFilterView
import com.sisyphe.framework.view.SearchTitleXView
import com.sisyphe.gaea.pojo.mirror.request.MirrorAllProductRequest
import com.sisyphe.gaea.pojo.mirror.response.MirrorProductsResponse
import com.sisyphe.mirror.adapter.GoodsListAdapter
import com.sisyphe.mirror.event.WinWillShoppingCartEvent
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.databinding.LibMirrorFragmentWinWillStoreAllProductBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@Route(path = Router.FragmentScope.winWillStoreAllProductFragment, name = "问闻书店-全部商品")
@AndroidEntryPoint
class WinWillStoreAllProductFragment : Fragment() {

    private var binding: LibMirrorFragmentWinWillStoreAllProductBinding? = null

    @Inject
    lateinit var viewModel: MirrorDetailViewModel

    private val inDoorViewModel: NdoorViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val mirrorViewModel: MirrorViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    @JvmField
    var storeCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_TYPE)
    @JvmField
    var storeCurrentType: Int = 0

    @Inject
    lateinit var mAdapter: GoodsListAdapter

    private var pageIndex = 1

    // 搜索筛选 0默认 1价格升序 2价格降序 3销量
    private var filterType = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMirrorFragmentWinWillStoreAllProductBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)

        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        getCartNum()
    }

    private fun getCartNum(isShowAnimal: Boolean? = false) {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        // 判断是否登录
        if (token.isNotEmpty()) {
            shoppingCartViewModel.getShoppingCartNumber().observe(viewLifecycleOwner) {
                it?.response?.let { response ->
                    binding?.libMirrorFragmentWinWillStoreTitle?.setRightNum(response.data, isShowAnimal)
                } ?: it.errorResponse?.let {
                    binding?.libMirrorFragmentWinWillStoreTitle?.setRightNum(0)
                }
            }
        }
    }

    //请求区位、道具坐标信息
    private fun requestMarkPointData() {
        storeCurrentCode?.let { stationCode ->
            inDoorViewModel.getIndoorZoneProp(stationCode).observe(viewLifecycleOwner) { indoorResponse ->
                var isNoData = true
                if (indoorResponse.response != null) {
                    val indoorBeans = indoorResponse?.response?.data
                    if (indoorBeans != null && indoorBeans.size > 0) {
                        isNoData = false
                    }
                }

                // 设置有无地图数据
                mAdapter.setExistMap(!isNoData)
            }
        }
    }

    private fun initView() {
        val filterList = mutableListOf(
            ListFilterView.FilterEntity(name = "默认", isSelect = true),
            ListFilterView.FilterEntity(name = "价格", drawableStyle = 2),
            ListFilterView.FilterEntity(name = "销量")
        )
        binding?.libMirrorFragmentWinWillStoreAllProductFilter?.apply {
            refresh(filterList, 1)
            // index筛选器字段顺序，由传入的字段集合觉得；isAscend 是否为升序
            setBackBlock { index, isAscend ->
                filterType = when (index) {
                    1 -> {
                        if (isAscend == true) {
                            2
                        } else {
                            1
                        }
                    }

                    2 -> {
                        3
                    }

                    else -> {
                        0
                    }
                }
                getGoodsList(true)
            }
        }

        mAdapter.apply {
            this.setStoreType(storeCurrentType)
            setClickBlock { clickType, _, _ ->
                when (clickType) {
                    GoodsListAdapter.CLICK_ADD_CART_SUCCESS -> {
                        EventBus.getDefault().post(WinWillShoppingCartEvent(true))
                        getCartNum(true)
                    }
                }
            }
            fragmentManager = childFragmentManager
            productViewModel = this@WinWillStoreAllProductFragment.productViewModel
            shoppingCartViewModel = this@WinWillStoreAllProductFragment.shoppingCartViewModel
            sourceName = "镜像店全部商品页"
        }
        mAdapter.storeCurrentCode = storeCurrentCode
        mAdapter.productViewModel = productViewModel
        mAdapter.shoppingCartViewModel = shoppingCartViewModel
        mAdapter.mirrorViewModel = mirrorViewModel
        binding?.libMirrorFragmentWinWillStoreAllProductRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, itemPosition: Int, parent: RecyclerView) {
                }
            })
            adapter = mAdapter
        }

        binding?.libMirrorFragmentWinWillStoreAllProductRefreshView?.apply {
            setEnableLoadMore(false)
            setOnRefreshListener { getGoodsList(true) }
            setOnLoadMoreListener { getGoodsList() }
        }

        binding?.libMirrorFragmentWinWillStoreTitle?.apply {
            setStateBarVisible(View.VISIBLE)
            if (storeCurrentType == MirrorEnum.StoreTypeEnum.TRAVEL.type) {
                setThemeStyle(styleType = SearchTitleXView.IconColor.White1)
            } else {
                setThemeStyle(styleType = SearchTitleXView.IconColor.WinWill)
            }
            isOnlyShow(true)
            setHintStr("搜索店内商品")
            setRightIcon(true)
            setClickBlock { clickType, _ ->
                when (clickType) {
                    SearchTitleXView.CLICK_BACK -> {
                        activity?.finish()
                    }

                    SearchTitleXView.CLICK_CONTENT -> {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.mirrorSearchGoods)
                            .withInt(CommonConstant.BundleKey.SOURCE_FROM, storeCurrentType)//2023-01-11解决旅行店跳转bug MirrorEnum.StoreTypeEnum.WINWILL.type
                            .withString(
                                CommonConstant.BundleKey.STORE_CURRENT_CODE,
                                storeCurrentCode
                            )
                            .navigation()
                    }

                    SearchTitleXView.CLICK_RIGHT -> {
                        ARouter.getInstance().build(Router.ActivityScope.shoppingCart)
                            .navigation()
                    }
                }
            }
        }

        initFailed()
    }

    private fun initData() {
        getGoodsList(true)
        requestMarkPointData()
    }

    private var goodsListObserver: Observer<RemoteWrapResponse<MirrorProductsResponse>>? = null
    private var goodsListLiveData: MutableLiveData<RemoteWrapResponse<MirrorProductsResponse>>? = null

    /**
     * 获取商品列表
     */
    private fun getGoodsList(isFirst: Boolean = false) {
        if (isFirst) {
            pageIndex = 1
            mAdapter.addData(mutableListOf())
            binding?.libMirrorFragmentWinWillStoreAllProductRefreshView?.setEnableLoadMore(false)
        } else {
            pageIndex += 1
        }
        val sortList = arrayListOf<String>()
        var direction: SortDirection = SortDirection.ASC
        when (filterType) {
            0 -> {
                sortList.add(SortEntity.SOLD_OUT.desc)
                sortList.add(SortEntity.SALE_AMOUNT_30_D.desc)
                direction = SortDirection.DESC
            }

            1 -> {
                sortList.add(SortEntity.PRICE.desc)
                direction = SortDirection.DESC
            }

            2 -> {
                sortList.add(SortEntity.PRICE.desc)
                direction = SortDirection.ASC
            }

            3 -> {
                sortList.add(SortEntity.SOLD_VOLUME.desc)
                direction = SortDirection.DESC
            }
        }
        val requestEntity = MirrorAllProductRequest(
            pageNum = pageIndex,
            pageSize = 10,
            stationCode = storeCurrentCode ?: "",
            orderField = sortList,
            orderDirection = direction.desc
        )
        goodsListObserver?.let { goodsListLiveData?.removeObserver(it) }

        goodsListLiveData = viewModel.getMirrorAllGoods(requestEntity)
        goodsListObserver = getGoodListObserve()

        goodsListObserver?.let { goodsListLiveData?.observe(this.viewLifecycleOwner, it) }
    }

    private fun getGoodListObserve(): Observer<RemoteWrapResponse<MirrorProductsResponse>> {
        return Observer<RemoteWrapResponse<MirrorProductsResponse>> {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    mAdapter.insertData(response.data.records)
                    binding?.libMirrorFragmentWinWillStoreAllProductRecyclerView?.scrollToPosition(0)
                } else {
                    mAdapter.addData(response.data.records)
                }
                binding?.libMirrorFragmentWinWillStoreAllProductRefreshView?.setEnableLoadMore(response.data.hasNextPage)
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { response ->
                onFailed(FailedView.V2_FAILED_FAIL)
                context?.toast(response.errorMessage)
            }
            binding?.libMirrorFragmentWinWillStoreAllProductRefreshView?.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun initFailed() {
        binding?.libMirrorFragmentWinWillStoreAllProductEmptyView?.setRefreshShow(true)
        binding?.libMirrorFragmentWinWillStoreAllProductEmptyView?.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding?.libMirrorFragmentWinWillStoreAllProductEmptyView?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.libMirrorFragmentWinWillStoreAllProductRefreshView?.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (isAdded) {
            if (requireActivity().networkAvailable()) {
                if (mAdapter.itemCount == 0) {
                    if (failType == FailedView.V2_FAILED_FAIL) {
                        binding?.libMirrorFragmentWinWillStoreAllProductEmptyView?.setFailedType(FailedView.V2_FAILED_FAIL)
                    } else {
                        binding?.libMirrorFragmentWinWillStoreAllProductEmptyView?.setFailedType(FailedView.V2_NO_DATA)
                    }
                } else {
                    binding?.libMirrorFragmentWinWillStoreAllProductEmptyView?.setFailedType(FailedView.FAILED_NORMAL)
                }
            } else {
                if (mAdapter.itemCount == 0) {
                    binding?.libMirrorFragmentWinWillStoreAllProductEmptyView?.setFailedType(FailedView.V2_NET_FAIL)
                }
                context?.toast("网络不可用，请稍后再试")
            }
        }
    }
}