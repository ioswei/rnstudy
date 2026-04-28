package com.sisyphe.user.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.sisyphe.framework.Cache
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.event.MyFavoritesListPageChangeEvent
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.SwipeItemLayout
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.event.FavoritesEvent
import com.sisyphe.gaea.event.FavoritesType
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.request.ShopAroundDetailCollectRequest
import com.sisyphe.gaea.pojo.user.request.FavoriteGoodsListRequest
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.activity.shop_around.viewmodel.ShopAroundDetailViewModel
import com.sisyphe.mobile.databinding.LibUserFragmentMyProductListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.user.fragment.adapter.DeleteListener
import com.sisyphe.user.fragment.adapter.MyProductListAdapter
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.FragmentScope.myProductListFragment, name = "我的商品收藏")
@AndroidEntryPoint
class MyFavoritesProductListFragment : Fragment() {

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE)
    @JvmField
    var userCode: String? = null

    private val productViewModel: ProductViewModel by viewModels()
    private val shopAroundDetailViewModel: ShopAroundDetailViewModel by viewModels()

    private val myProductListAdapter by lazy {
        MyProductListAdapter(requireContext(), "我的收藏页") { position, item ->
            jumpGoodsDetails(
                spuCode = item.spuCode,
                skuCode = item.displaySkuCode,
                sourceFrom = "我的收藏页",
            )
        }
    }

    private var binding: LibUserFragmentMyProductListBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibUserFragmentMyProductListBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        binding?.libUserFragmentMyProductListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = myProductListAdapter
        }
        if (userCode == null || userCode == Cache.userInfo?.userCode) {
            binding?.libUserFragmentMyProductListRecyclerView?.addOnItemTouchListener(
                SwipeItemLayout.OnSwipeItemTouchListener(context)
            )
        }
        myProductListAdapter.setOnItemDeleteListener(object : DeleteListener<GoodsEntity> {
            override fun delete(result: GoodsEntity) {
                result.spuCode.let { spuCode ->

                    if (result.stationCode.isNotBlank()) {
                        shopAroundDetailViewModel.getCancelCollectFromStore(
                            ShopAroundDetailCollectRequest(
                                stationCode = result.stationCode,
                                spuCode = spuCode
                            )
                        )
                            .observe(viewLifecycleOwner) { wrapResponse ->
                                val response = wrapResponse.response
                                if (null != response) {
                                    cancelFavoriteGoodsSuccess()
                                } else {
                                    activity?.toast(
                                        wrapResponse.errorResponse?.errorMessage
                                            ?: ErrorType.OTHER.errorMessage
                                    )
                                }
                            }
                    } else {
                        productViewModel.doCancelCollect(spuCode)
                            .observe(viewLifecycleOwner) { wrapResponse ->
                                val response = wrapResponse.response
                                if (null != response) {
                                    cancelFavoriteGoodsSuccess()
                                } else {
                                    activity?.toast(
                                        wrapResponse.errorResponse?.errorMessage
                                            ?: ErrorType.OTHER.errorMessage
                                    )
                                }
                            }
                    }


                }
            }
        })
        myProductListAdapter.setOnAddCartClickListener(object :
            MyProductListAdapter.ItemClickListener {
            override fun onAddCart(spuType: Int, spuCode: String) {
                GaugeSelectorDialog().open(
                    childFragmentManager,
                    spuCode = spuCode,
                    usageChannel = "CART",
                    onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                        override fun onAddShoppingCartListener(
                            isSuccess: Boolean,
                            count: Int
                        ) {
                            if (isSuccess) {
                                context?.toast("已加入购物车")
                            } else {
                                context?.toast("加入购物车失败")
                            }
                        }
                    }
                )
            }
        })
        if (userCode == null || userCode == Cache.userInfo?.userCode) {
            // 主人态
            myProductListAdapter.setIsCustomer(false)
        } else {
            myProductListAdapter.setIsCustomer(true)
        }

        binding?.smartRefresh?.setEnableRefresh(true)
        binding?.smartRefresh?.setOnRefreshListener { requestRefresh() }
        binding?.smartRefresh?.setOnLoadMoreListener {
            pageNum++
            loadData()
        }

        initFailed()
        onFailed(FailedView.FAILED_DEFAULT)

        loadData()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: FavoritesEvent) {
        if (FavoritesType.GOODS == event.type) {
            myProductListAdapter.arrayList.filter { entity -> entity.spuCode == event.id }.let {
                if (it.isNotEmpty()) {
                    it[0].isFavorites = !event.isCancel
                }
            }
            myProductListAdapter.notifyDataSetChanged()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: LoginResultEvent) {
        //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
        val resultCode = event.resultCode
        if (resultCode == 0) {
            requestRefresh()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: MyFavoritesListPageChangeEvent) {
        myProductListAdapter.pageChangeListener()
    }

    override fun onDestroy() {
        binding = null
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }

    var pageNum = 1

    private fun loadData() {
        if (context != null) {
            val request = FavoriteGoodsListRequest()
            val mUserCode = if (userCode == Cache.userInfo?.userCode) {
                null
            } else {
                userCode
            }
            request.pageNum = pageNum
            request.pageSize = 20
            request.userCode = mUserCode
            productViewModel.getFavoriteGoodsList(request).observe(viewLifecycleOwner) {
                val response = it.response
                if (null != response) {
                    getFavoriteGoodsListSuccess(response)
                } else {
                    getFavoriteGoodsListFailure(
                        it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage
                    )
                }
            }
        }
    }

    private fun getFavoriteGoodsListSuccess(response: MarketProductResponse) {
        val dataEntity = response.data
        if (binding?.smartRefresh != null) {
            if (dataEntity.hasNextPage) {
                binding?.smartRefresh?.setEnableLoadMore(true)
            } else {
                binding?.smartRefresh?.setEnableLoadMore(false)
            }
        }
        if (pageNum == 1) {
            if (binding?.smartRefresh != null) {
                binding?.smartRefresh?.finishRefresh()
            }
            myProductListAdapter.setData(dataEntity.records)
        } else {
            if (binding?.smartRefresh != null) {
                binding?.smartRefresh?.finishLoadMore()
            }
            if (dataEntity.records.size > 0) {
                myProductListAdapter.addData(dataEntity.records)
            }
        }
        onFailed(FailedView.FAILED_DEFAULT)
    }

    private fun getFavoriteGoodsListFailure(errorMsg: String) {
        if (errorMsg == "${ErrorType.NO_PERMISSION.code}") {
            onFailed(FailedView.V2_PRIVATE_DATA)
        } else {
            onFailed(FailedView.V2_FAILED_FAIL)
        }
        binding?.smartRefresh?.apply {
            finishLoadMore()
            finishRefresh()
        }
    }

    private fun cancelFavoriteGoodsSuccess() {
        Toast.makeText(context, "取消收藏成功", Toast.LENGTH_SHORT).show()
        requestRefresh()
    }

    private fun requestRefresh() {
        if (!context.networkAvailable()) {//没有网络
            binding?.smartRefresh?.finishRefresh()
            onFailed(FailedView.FAILED_DEFAULT)
            context?.toast("网络不可用，请稍后再试")
        } else {//有网
            pageNum = 1
            loadData()
        }
    }

    private fun initFailed() {
        binding?.libUserFragmentMyProductListFaile?.setRefreshShow(true)

        binding?.libUserFragmentMyProductListFaile?.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.smartRefresh?.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (isAdded) {
            if (requireActivity().networkAvailable()) {
                if (myProductListAdapter.itemCount == 0) {
                    when (failType) {
                        FailedView.V2_FAILED_FAIL -> {
                            binding?.libUserFragmentMyProductListFaile?.setFailedType(FailedView.V2_FAILED_FAIL)
                        }

                        FailedView.V2_PRIVATE_DATA -> {
                            binding?.libUserFragmentMyProductListFaile?.setFailedType(FailedView.V2_PRIVATE_DATA)
                        }

                        else -> {
                            binding?.libUserFragmentMyProductListFaile?.setFailedType(FailedView.V2_NO_DATA)
                        }
                    }

                    binding?.libUserFragmentMyProductListRecyclerView?.visibility = View.GONE
                } else {
                    binding?.libUserFragmentMyProductListFaile?.setFailedType(FailedView.FAILED_NORMAL)

                    binding?.libUserFragmentMyProductListRecyclerView?.visibility = View.VISIBLE
                }
            } else {
                if (myProductListAdapter.itemCount == 0) {
                    binding?.libUserFragmentMyProductListFaile?.setFailedType(FailedView.V2_NET_FAIL)

                    binding?.libUserFragmentMyProductListRecyclerView?.visibility = View.GONE
                }
                context?.toast("网络不可用，请稍后再试")
            }
        }
    }
}