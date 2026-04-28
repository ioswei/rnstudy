package com.sisyphe.market.activity

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.gaea.viewModel.MarketHomeViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.pojo.market.request.PageMultiVersionBySpuRequest
import com.sisyphe.market.activity.adapter.OtherVersionBookListAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityOtherVersionBookListBinding

import com.sisyphe.framework.networkAvailable
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.otherVersionBookListActivity, name = "本书其他版本")
@AndroidEntryPoint
class OtherVersionBookListActivity : AppCompatActivity() {

    private var binding: LibMarketActivityOtherVersionBookListBinding? = null

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Autowired(name = CommonConstant.BundleKey.SPU_CODE)
    @JvmField
    var spuCode: String? = null

    private val productViewMode: ProductViewModel by viewModels()
    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()
    private val marketHomeViewModel: MarketHomeViewModel by viewModels()

    private var mAdapter: OtherVersionBookListAdapter? = null

    private var pageIndex = 1
    private var pageSize = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityOtherVersionBookListBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        ARouter.getInstance().inject(this)

        initView()
        initData()
    }

    private fun initView() {
        binding?.libMarketActivityOtherVersionBookListTitle?.apply {
            setTitleContent(contentStr = "本书其他版本")
            setClickBlock {
                finish()
            }
        }

        mAdapter = OtherVersionBookListAdapter()
        mAdapter?.setClickBlock {

            GaugeSelectorDialog().open(
                supportFragmentManager,
                spuCode = spuCode,
                usageChannel = "CART",
                onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                    override fun onAddShoppingCartListener(
                        isSuccess: Boolean,
                        count: Int
                    ) {
                        if (isSuccess) {
                            toast("已加入购物车")
                        } else {
                            toast("加入购物车失败")
                        }
                    }
                }
            )


//            skuBottomSheetGlue.glue(
//                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                spuCode = it.spuCode,
//                fm = supportFragmentManager,
//                sourceName = ""
//            ) {
//                setProductViewModel(productViewMode)
//                setShoppingCartViewModel(shoppingCartViewModel)
//                setOnAddShoppingCartListener { aBoolean, count ->
//                    if (aBoolean) {
//                        toast("已加入购物车")
//                    } else {
//                        toast("加入购物车失败")
//                    }
//                }
//            }
        }
        binding?.libMarketActivityOtherVersionBookListContent?.apply {
            layoutManager = LinearLayoutManager(this@OtherVersionBookListActivity, RecyclerView.VERTICAL, false)
            adapter = mAdapter
        }
        binding?.libMarketActivityOtherVersionBookListRefresh?.apply {
            setOnRefreshListener { getData(true) }
            setOnLoadMoreListener { getData() }
        }

        initFailed()
    }

    private fun initData() {
        getData(true)
    }

    private fun getData(isFirstPage: Boolean = false) {
        if (isFirstPage) {
            pageIndex = 1
            binding?.libMarketActivityOtherVersionBookListRefresh?.setEnableLoadMore(true)
        } else {
            pageIndex += 1
        }
        val params = PageMultiVersionBySpuRequest(
            pageNum = pageIndex,
            pageSize = pageSize,
            spuCode = spuCode
        )
        marketHomeViewModel.pageMultiVersionBySpu(params).observe(this) {
            it.response?.let { response ->
                if (isFirstPage) {
                    response.data?.records?.let { it1 -> mAdapter?.setData(it1) }
                } else {
                    response.data?.records?.let { it1 -> mAdapter?.updateData(it1) }
                }
                binding?.libMarketActivityOtherVersionBookListTitle?.apply {
                    setTitleContent(contentStr = "本书其他版本（${response.data?.total ?: ""}）")
                }
                binding?.libMarketActivityOtherVersionBookListRefresh?.setEnableLoadMore(response.data?.hasNextPage == true)
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { errorResponse ->
                onFailed(FailedView.V2_FAILED_FAIL)
                toast(errorResponse.errorMessage)
            }
            binding?.libMarketActivityOtherVersionBookListRefresh?.apply {
                finishLoadMore()
                finishRefresh()
            }
            dismissLoading()
        }
    }

    private fun initFailed() {
        binding?.libMarketActivityOtherVersionBookListFailed?.setRefreshShow(true)
        binding?.libMarketActivityOtherVersionBookListFailed?.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding?.libMarketActivityOtherVersionBookListFailed?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.libMarketActivityOtherVersionBookListRefresh?.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            /*有网络*/
            if (binding?.libMarketActivityOtherVersionBookListContent?.adapter?.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding?.libMarketActivityOtherVersionBookListFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding?.libMarketActivityOtherVersionBookListFailed?.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding?.libMarketActivityOtherVersionBookListFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if (binding?.libMarketActivityOtherVersionBookListContent?.adapter?.itemCount == 0) {
                binding?.libMarketActivityOtherVersionBookListFailed?.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("请检查网络")
        }
    }

}