package com.sisyphe.market.activity

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.NewBookViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnRefreshLoadMoreListener
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.market.request.NewBookProductRequest
import com.sisyphe.gaea.pojo.market.response.MarketFrontCategoryResponse
import com.sisyphe.gaea.pojo.response.NewBookCategoryGoodsResponse
import com.sisyphe.market.activity.adapter.ProductCategoryListAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityNewBookProductListBinding
import com.sisyphe.market.viewModel.CategoryViewModel

import com.sisyphe.framework.networkAvailable
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@Route(path = Router.ActivityScope.newBookProductList, name = "人气新品商品列表")
@AndroidEntryPoint
class ProductList2NewBookActivity : AppCompatActivity() {
    lateinit var binding: LibMarketActivityNewBookProductListBinding

    private val newBookModel: NewBookViewModel by viewModels()

    private val productViewMode: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Inject
    lateinit var categoryViewModel: CategoryViewModel

    private var mPageNum = 1

    /**
     * 0：刷新， 0：加載更多
     */
    private var refreshStatus = 0

    @Inject
    lateinit var productAdapter: ProductCategoryListAdapter

    private var requestProduct: NewBookProductRequest? = null

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Deprecated("没有被使用")
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_NAME)
    @JvmField
    var categoryCurrentName: String? = "人气新品"

    @Autowired(name = CommonConstant.BundleKey.NEW_BOOK_POSITION)
    @JvmField
    var requestType: Int = 1

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_INFO)
    @JvmField
    var packageCategoryBean: MarketFrontCategoryResponse.PackageCategoryBean? = null

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    @JvmField
    var categoryCurrentCode: String? = null

    private var currentCategoryBean: MarketFrontCategoryResponse.FrontCategoryEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityNewBookProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(Color.WHITE)
            navigationBarColor(Color.TRANSPARENT)
        }

        ARouter.getInstance().inject(this)

        binding.libMarketActivityNewBookProductListTitle.apply {
            text = if (requestType == 2) {
                "文创人气新品"
            } else if (requestType == 3) {
                "少儿人气新品"
            } else {
                "图书人气新品"
            }
        }

        with(binding.libMarketActivityNewBookProductListRecyclerView) {
            layoutManager = LinearLayoutManager(this@ProductList2NewBookActivity)
            adapter = productAdapter
        }

        binding.libMarketActivityNewBookProductListNavBack.setOnClickListener { onBackPressed() }


        setRefreshLoadMoreListener()

        initFailed()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        dealSelect(packageCategoryBean?.data ?: mutableListOf())
        requestProduct()
    }

    override fun onResume() {
        super.onResume()
        binding.libMarketActivityNewBookProductListShoppingCart.refreshData()
    }

    private fun setRefreshLoadMoreListener() {
        binding.smartRefresh.setOnRefreshLoadMoreListener(object : OnRefreshLoadMoreListener {
            override fun onLoadMore(refreshLayout: RefreshLayout) {
                refreshStatus = 0
                requestProduct()
            }

            override fun onRefresh(refreshLayout: RefreshLayout) {
                requestRefresh()
                binding.libMarketActivityNewBookProductListShoppingCart.refreshData()
            }

        })

        productAdapter.setOnAddCartClickListener(object :
            ProductCategoryListAdapter.ItemClickListener {
            override fun onAddCart(spuType: Int, spuCode: String, goodsEntity: GoodsEntity?) {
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

//                skuBottomSheetGlue.glue(
//                    dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                    fm = supportFragmentManager,
//                    spuCode = spuCode,
//                    sourceName = "分类商品列表页"
//                ) {
//                    setProductViewModel(productViewMode)
//                    setShoppingCartViewModel(shoppingCartViewModel)
//                    setOnAddShoppingCartListener { aBoolean, count ->
//                        if (aBoolean) {
//                            toast("已加入购物车")
//                        } else {
//                            toast("加入购物车失败")
//                        }
//                    }
//                }
            }

        })
    }

    private fun requestProduct() {
        if (requestProduct == null) {
            requestProduct = NewBookProductRequest()
            requestProduct?.categoryType = requestType
            requestProduct?.frontCategoryCode = if (categoryCurrentCode == "-1") {
                ""
            } else {
                categoryCurrentCode
            }
            requestProduct?.pageSize = 10
        } else {
            requestProduct?.frontCategoryCode =
                if (currentCategoryBean?.frontCategoryCode == "-1") {
                    ""
                } else {
                    currentCategoryBean?.frontCategoryCode
                }
        }

        requestProduct?.pageNum = mPageNum
        newBookModel.doNewCategoryPopularityProduct(requestProduct!!).observe(this) {
            val response = it.response
            if (response?.data != null) {
                getCategoryProductsSuccess(response)
            } else {
                getCategoryProductsFail()
            }
        }
    }

    private fun dealSelect(categoryBeans: MutableList<MarketFrontCategoryResponse.FrontCategoryEntity>) {
        categoryBeans.forEach { bean ->
            bean._isChecked = bean.frontCategoryCode == categoryCurrentCode
        }
        //分类数据
        binding.libMarketActivityNewBookProductListCategoryBar.initBar(
            activity = this,
            categoryBeans = categoryBeans,
            position = categoryBeans.indexOfFirst { it._isChecked },
            productType = false,
            block = {
                currentCategoryBean = it
                categoryCurrentCode = it.frontCategoryCode
                mPageNum = 1
                requestProduct()
            })
    }

    private fun dealRefreshStatus(response: NewBookCategoryGoodsResponse) {
        val dataList = response.data
        val isHasNextPage = dataList.hasNextPage
        if (refreshStatus == 0) {
            if (isHasNextPage) {
                binding.smartRefresh.finishLoadMore()
            }
        } else {
            binding.smartRefresh.finishRefresh()
        }
        if (isHasNextPage) {
            mPageNum++
            binding.smartRefresh.setNoMoreData(false)
        } else {
            binding.smartRefresh.setNoMoreData(true)
        }
    }

    private fun getCategoryProductsSuccess(response: NewBookCategoryGoodsResponse) {
        dealRefreshStatus(response)
        val pageNum = response.data.current
        val productBeans = response.data.records

        if (pageNum == 1) {
            productAdapter.setData(productBeans)
            binding.libMarketActivityNewBookProductListRecyclerView.layoutManager?.scrollToPosition(
                0
            )
        } else {
            productAdapter.addData(productBeans)
        }
        if (pageNum == 1 && (productBeans.size == 0)) {
            binding.libMarketActivityNewBookProductListRecyclerView.visibility = View.GONE
            binding.libMarketActivityNewBookProductListFaile.visibility = View.VISIBLE
        } else {
            binding.libMarketActivityNewBookProductListRecyclerView.visibility = View.VISIBLE
            binding.libMarketActivityNewBookProductListFaile.visibility = View.GONE
        }

        onFailed(FailedView.FAILED_DEFAULT)
    }

    private fun getCategoryProductsFail() {
        onFailed(FailedView.V2_FAILED_FAIL)
        binding.smartRefresh.apply {
            finishRefresh()
            finishLoadMore()
        }
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            //没有网络
            binding.smartRefresh.finishRefresh()
            onFailed(FailedView.FAILED_DEFAULT)

            toast("网络不可用，请稍后再试")
        } else {
            //有网
            refreshStatus = 1
            mPageNum = 1
            requestProduct()
        }
    }

    private fun initFailed() {
        binding.libMarketActivityNewBookProductListFaile.setRefreshShow(true)

        binding.libMarketActivityNewBookProductListFaile.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.smartRefresh.autoRefresh()
                binding.libMarketActivityNewBookProductListShoppingCart.refreshData()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if (productAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libMarketActivityNewBookProductListFaile.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libMarketActivityNewBookProductListFaile.setFailedType(FailedView.V2_NO_DATA)
                }

                binding.libMarketActivityNewBookProductListRecyclerView.visibility = View.GONE
            } else {
                binding.libMarketActivityNewBookProductListFaile.setFailedType(FailedView.FAILED_NORMAL)

                binding.libMarketActivityNewBookProductListRecyclerView.visibility =
                    View.VISIBLE
            }
        } else {
            if (productAdapter.itemCount == 0) {
                binding.libMarketActivityNewBookProductListFaile.setFailedType(FailedView.V2_NET_FAIL)

                binding.libMarketActivityNewBookProductListRecyclerView.visibility = View.GONE
            }
            toast("网络不可用，请稍后再试")
        }
    }
}
