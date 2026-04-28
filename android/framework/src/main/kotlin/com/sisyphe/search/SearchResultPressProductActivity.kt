package com.sisyphe.search

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.SearchViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnRefreshLoadMoreListener
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSearchActivityPressProductBinding
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.pojo.request.SearchPressProductRequest

import com.sisyphe.framework.networkAvailable
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.search.adapter.SearchResultProductAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import javax.inject.Inject
import kotlin.properties.Delegates

@Route(path = Router.ActivityScope.pressProductActivity, name = "出版社搜索结果商品列表页")
@AndroidEntryPoint
class SearchResultPressProductActivity : AppCompatActivity(), CoroutineScope by MainScope() {

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Autowired(name = CommonConstant.BundleKey.SEARCH_PRESS_NAME)
    @JvmField
    var currentPressName: String? = ""

    @Autowired(name = CommonConstant.BundleKey.SEARCH_PRESS_SEARCH_NAME)
    @JvmField
    var pressSearchName: String? = ""

    @Autowired(name = CommonConstant.BundleKey.SEARCH_PRESS_SEARCH_TYPE)
    @JvmField
    var pressSearchType: String? = ""

    private val searchResultViewModel: SearchViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Inject
    lateinit var productAdapter: SearchResultProductAdapter


    private lateinit var binding: LibFrameworkSearchActivityPressProductBinding

    private var pageNum: Int by Delegates.observable(1) { _, old, new ->
        if (old != new) {
            pressProductRequest.pageNum = new
        }
    }


    private val pressProductRequest =
        SearchPressProductRequest(
            pressName = pressSearchName,
            type = pressSearchType,
            pageNum = pageNum,
            pageSize = 10
        )

    /**
     * 排序变量
     */
    private var sortType: SortType by Delegates.observable(SortType.Default) { _, old, new ->
        if (old != new) {
            when (new) {
                SortType.Default -> {
                    pressProductRequest.orderDirection = null
                    pressProductRequest.orderField = arrayListOf()

                    binding.libFrameworkSearchActivityPressProductRbtnNormal.setTextColor(
                        Color.parseColor(
                            "#D7A462"
                        )
                    )
                    binding.libFrameworkSearchActivityPressProductTvPrice.setTextColor(
                        Color.parseColor(
                            "#7A7A7A"
                        )
                    )
                    binding.libFrameworkSearchActivityPressProductRbtnSales.setTextColor(
                        Color.parseColor(
                            "#7A7A7A"
                        )
                    )

                    val priceDrawableNormal = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_framework_search_ic_arrow_double_normal,
                        null
                    )
                    priceDrawableNormal?.setBounds(
                        0,
                        0,
                        priceDrawableNormal.minimumWidth,
                        priceDrawableNormal.minimumHeight
                    )
                    binding.libFrameworkSearchActivityPressProductTvPrice.setCompoundDrawables(
                        null,
                        null,
                        priceDrawableNormal,
                        null
                    )
                }

                SortType.PriceAsc -> {
                    pressProductRequest.orderField = arrayListOf(SortEntity.PRICE.desc)
                    pressProductRequest.orderDirection = SortDirection.ASC.desc

                    binding.libFrameworkSearchActivityPressProductRbtnNormal.setTextColor(
                        Color.parseColor(
                            "#7A7A7A"
                        )
                    )
                    binding.libFrameworkSearchActivityPressProductTvPrice.setTextColor(
                        Color.parseColor(
                            "#D7A462"
                        )
                    )
                    binding.libFrameworkSearchActivityPressProductRbtnSales.setTextColor(
                        Color.parseColor(
                            "#7A7A7A"
                        )
                    )

                    val priceDrawableUp = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_framework_search_ic_arrow_double_up,
                        null
                    )
                    priceDrawableUp?.setBounds(
                        0,
                        0,
                        priceDrawableUp.minimumWidth,
                        priceDrawableUp.minimumHeight
                    )
                    binding.libFrameworkSearchActivityPressProductTvPrice.setCompoundDrawables(
                        null,
                        null,
                        priceDrawableUp,
                        null
                    )
                }

                SortType.PriceDesc -> {
                    pressProductRequest.orderField = arrayListOf(SortEntity.PRICE.desc)
                    pressProductRequest.orderDirection = SortDirection.DESC.desc

                    binding.libFrameworkSearchActivityPressProductRbtnNormal.setTextColor(
                        Color.parseColor(
                            "#7A7A7A"
                        )
                    )
                    binding.libFrameworkSearchActivityPressProductTvPrice.setTextColor(
                        Color.parseColor(
                            "#D7A462"
                        )
                    )
                    binding.libFrameworkSearchActivityPressProductRbtnSales.setTextColor(
                        Color.parseColor(
                            "#7A7A7A"
                        )
                    )

                    val priceDrawableDown = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_framework_search_ic_arrow_double_down,
                        null
                    )
                    priceDrawableDown?.setBounds(
                        0,
                        0,
                        priceDrawableDown.minimumWidth,
                        priceDrawableDown.minimumHeight
                    )
                    binding.libFrameworkSearchActivityPressProductTvPrice.setCompoundDrawables(
                        null,
                        null,
                        priceDrawableDown,
                        null
                    )
                }

                SortType.SalesVolume -> {
                    pressProductRequest.orderField = arrayListOf(SortEntity.SOLD_VOLUME.desc)
                    pressProductRequest.orderDirection = SortDirection.ASC.desc

                    binding.libFrameworkSearchActivityPressProductRbtnNormal.setTextColor(
                        Color.parseColor(
                            "#7A7A7A"
                        )
                    )
                    binding.libFrameworkSearchActivityPressProductTvPrice.setTextColor(
                        Color.parseColor(
                            "#7A7A7A"
                        )
                    )
                    binding.libFrameworkSearchActivityPressProductRbtnSales.setTextColor(
                        Color.parseColor(
                            "#D7A462"
                        )
                    )

                    val priceDrawableNormal = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_framework_search_ic_arrow_double_normal,
                        null
                    )
                    priceDrawableNormal?.setBounds(
                        0,
                        0,
                        priceDrawableNormal.minimumWidth,
                        priceDrawableNormal.minimumHeight
                    )
                    binding.libFrameworkSearchActivityPressProductTvPrice.setCompoundDrawables(
                        null,
                        null,
                        priceDrawableNormal,
                        null
                    )
                }
            }
        }
    }

    open class SortType {
        object Default : SortType()
        object PriceAsc : SortType()
        object PriceDesc : SortType()
        object SalesVolume : SortType()
    }

    open class RequestType {
        object Refresh : RequestType()
        object LoadMore : RequestType()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibFrameworkSearchActivityPressProductBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ARouter.getInstance().inject(this)

        systemBarAppearance {
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            navigationBarColor(Color.WHITE)
        }

        binding.libFrameworkSearchActivityPressProductTitleBar.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, com.pocket.doraemon.statusBarHeight(), 0, 0)
            }
        }

        binding.libFrameworkSearchActivityPressProductPressName.text = pressSearchName
        binding.libFrameworkSearchActivityPressProductPressType.text = pressSearchType

        with(binding.libFrameworkSearchActivityPressProductRecyclerView) {
            layoutManager = LinearLayoutManager(this@SearchResultPressProductActivity)
            adapter = productAdapter
            productAdapter.sourceName = "出版社搜索结果商品列表页"
        }

        productAdapter.setOnAddCartClickListener(object :
            SearchResultProductAdapter.ItemClickListener {
            override fun onAddCart(spuType: Int, spuCode: String) {
//                skuBottomSheetGlue.glue(
//                    dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                    spuCode = spuCode,
//                    sourceName = "出版社搜索结果商品列表页",
//                    fm = supportFragmentManager
//                ) {
//                    setProductViewModel(productViewModel)
//                    setShoppingCartViewModel(shoppingCartViewModel)
//                    setOnAddShoppingCartListener { aBoolean, count ->
//                        if (aBoolean) {
//                            toast("已加入购物车")
//                        } else {
//                            toast("加入购物车失败")
//                        }
//                    }
//                }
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
            }

        })

        binding.libFrameworkSearchActivityPressProductTitleBack.setOnClickListener { onBackPressed() }

        binding.smartRefresh.setOnRefreshLoadMoreListener(object : OnRefreshLoadMoreListener {
            override fun onRefresh(refreshLayout: RefreshLayout) {
                pageNum = 1
                requestProductList(requestType = RequestType.Refresh)
            }

            override fun onLoadMore(refreshLayout: RefreshLayout) {
                requestProductList(requestType = RequestType.LoadMore)
            }

        })

        /* 点击默认排序 */
        binding.libFrameworkSearchActivityPressProductRbtnNormal.setOnClickListener {
            if (SortType.Default != sortType) {
                sortType = SortType.Default

                pageNum = 1
                requestProductList(requestType = RequestType.Refresh)
            }
        }
        /* 点击价格排序 */
        binding.libFrameworkSearchActivityPressProductTvPriceBar.setOnClickListener {
            sortType = when (sortType) {
                SortType.PriceAsc -> {
                    SortType.PriceDesc
                }

                SortType.PriceDesc -> {
                    SortType.PriceAsc
                }

                else -> {
                    SortType.PriceAsc
                }
            }

            pageNum = 1
            requestProductList(requestType = RequestType.Refresh)
        }
        /* 点击销量排序 */
        binding.libFrameworkSearchActivityPressProductRbtnSales.setOnClickListener {
            if (SortType.SalesVolume != sortType) {
                sortType = SortType.SalesVolume

                pageNum = 1
                requestProductList(requestType = RequestType.Refresh)
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestProductList(RequestType.Refresh)
    }

    /**
     * 请求商品列表
     */
    private fun requestProductList(requestType: RequestType) {
        searchResultViewModel.searchPressProduct(pressProductRequest.apply {
            pressName = pressSearchName
            type = pressSearchType
        }).observe(this) {
            binding.smartRefresh.finishRefresh()
            binding.smartRefresh.finishLoadMore()

            val pageInfoEntity = it.response?.data
            val goodsEntityList = pageInfoEntity?.records ?: arrayListOf()

            when (requestType) {
                RequestType.Refresh -> {
                    productAdapter.setData(goodsEntityList)
                }

                RequestType.LoadMore -> {
                    productAdapter.addData(goodsEntityList)
                }
            }

            if (null != it.errorResponse) {
                getCategoryProductsFail()
            }

            if (true == pageInfoEntity?.hasNextPage) {
                pageNum++
                binding.smartRefresh.setEnableLoadMore(true)
            } else {
                binding.smartRefresh.setEnableLoadMore(false)
            }
        }
    }

    private fun getCategoryProductsFail() {
        onFailed()
        binding.smartRefresh.apply {
            finishRefresh()
            finishLoadMore()
        }
    }

    private fun onFailed() {
        if (this.networkAvailable()) {
            if (productAdapter.itemCount == 0) {
                binding.libFrameworkSearchActivityPressProductFail.setFailedType(FailedView.V2_FAILED_FAIL)

                binding.libFrameworkSearchActivityPressProductRecyclerView.visibility = View.GONE
            } else {
                binding.libFrameworkSearchActivityPressProductFail.setFailedType(FailedView.FAILED_NORMAL)

                binding.libFrameworkSearchActivityPressProductRecyclerView.visibility = View.VISIBLE
            }
        } else {
            binding.libFrameworkSearchActivityPressProductFail.setFailedType(FailedView.V2_NET_FAIL)

            binding.libFrameworkSearchActivityPressProductRecyclerView.visibility = View.GONE
            toast("网络不可用，请稍后再试")
        }
    }
}