package com.sisyphe.market.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.MarketHomeViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.gaea.pojo.market.request.MarketGroupProductRequest
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.market.activity.adapter.ProductGroupListAdapter
import com.sisyphe.market.activity.view.ProductCommonFilterBarView
import com.sisyphe.mobile.databinding.LibMarketActivityGroupProductListBinding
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
import kotlin.properties.Delegates

@Route(path = Router.ActivityScope.groupProductList, name = "商品分组")
@AndroidEntryPoint
class GroupProductListActivity : AppCompatActivity() {

    @Inject
    lateinit var categoryViewModel: CategoryViewModel

    private val marketHomeViewModel: MarketHomeViewModel by viewModels()

    private val productViewMode: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    /**
     * 分组ID
     */
    @Autowired(name = CommonConstant.BundleKey.GROUP_CURRENT_CODE)
    @JvmField
    var currentGroupCode: String? = null

    /**
     * 分组名称
     */
    @Autowired(name = CommonConstant.BundleKey.GROUP_CURRENT_NAME)
    lateinit var currentGroupName: String

    @Inject
    lateinit var productAdapter: ProductGroupListAdapter

    private lateinit var binding: LibMarketActivityGroupProductListBinding

    private var pageNum: Int by Delegates.observable(1) { _, old, new ->
        if (old != new) {
            marketGroupProductRequest.pageNum = new
        }
    }

    /**
     * 请求商品数据实体
     */
    private val marketGroupProductRequest = MarketGroupProductRequest(
        goodsGroupId = currentGroupCode, pageNum = pageNum, pageSize = 10
    )

    open class RequestType {
        object Refresh : RequestType()
        object LoadMore : RequestType()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = LibMarketActivityGroupProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ARouter.getInstance().inject(this)
        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()

        binding.libMarketActivityGroupProductListTitle.text = currentGroupName
        marketGroupProductRequest.goodsGroupId = currentGroupCode

        with(binding.libMarketActivityGroupProductListRecyclerView) {
            layoutManager = LinearLayoutManager(this@GroupProductListActivity)
            adapter = productAdapter
            productAdapter.sourceName = "商品组商品列表页"
        }

        productAdapter.setOnAddCartClickListener(object :
            ProductGroupListAdapter.ItemClickListener {
            override fun onAddCart(spuType: Int, spuCode: String) {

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
//                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                    spuCode = spuCode,
//                    fm = supportFragmentManager,
//                    sourceName = "商品组商品列表页"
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

        binding.libMarketActivityGroupProductListNavBack.setOnClickListener { onBackPressed() }

        binding.smartRefresh.setOnRefreshListener {
            pageNum = 1
            requestGroupProducts(requestType = RequestType.Refresh)
            binding.libMarketActivityGroupProductListShoppingCart.refreshData()
        }
        binding.smartRefresh.setOnLoadMoreListener {
            requestGroupProducts(requestType = RequestType.LoadMore)
        }

        initFilterBar()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestRefresh()
    }

    override fun onResume() {
        super.onResume()
        binding.libMarketActivityGroupProductListShoppingCart.refreshData()
    }

    /**
     * 请求查询商品筛选码表
     */
    private fun requestFilterCodes() {
        marketHomeViewModel.queryProductFilterCodes().observe(this) {
            binding.libMarketActivityGroupProductListFilterScreenBar.setFixedFilterCode(
                it.response?.data ?: mutableListOf()
            )
        }
    }

    /**
     * 请求商品列表
     */
    private fun requestGroupProducts(requestType: RequestType) {
        if (currentGroupCode == "-1") {
            //品管推荐商品分组
            marketHomeViewModel.marketQARecommend(marketGroupProductRequest).observe(this) {
                dealResponse(requestType = requestType, cacheResponse = it, isFromCache = true)
            }
        } else {
            marketHomeViewModel.marketGroupProducts(marketGroupProductRequest).observe(this) {
                dealResponse(requestType = requestType, remoteResponse = it, isFromCache = false)
            }
        }
    }

    private fun dealResponse(
        requestType: RequestType,
        cacheResponse: CacheWrapResponse<MarketProductResponse>? = null,
        remoteResponse: RemoteWrapResponse<MarketProductResponse>? = null,
        isFromCache: Boolean = false
    ) {
        binding.smartRefresh.finishRefresh()
        binding.smartRefresh.finishLoadMore()

        val pageInfoEntity = if (isFromCache) {
            cacheResponse?.cacheResponse?.data
        } else {
            remoteResponse?.response?.data
        }
        val goodsEntityList = pageInfoEntity?.records ?: arrayListOf()

        when (requestType) {
            RequestType.Refresh -> {
                productAdapter.setData(goodsEntityList)
            }

            RequestType.LoadMore -> {
                productAdapter.addData(goodsEntityList)
            }
        }

        if (null != cacheResponse?.errorResponse) {
            val errorType = cacheResponse.errorResponse?.errorType ?: 0
            getCategoryProductsFail(errorType)
        } else {
            onFailed(null)
        }

        if (true == pageInfoEntity?.hasNextPage) {
            pageNum++
            binding.smartRefresh.setEnableLoadMore(true)
        } else {
            binding.smartRefresh.setEnableLoadMore(false)
        }
    }

    /**
     * 初始化筛选器栏
     */
    private fun initFilterBar() {
        //1.11.0 暂不使用分类筛选
        categoryViewModel.queryMarketCategoryListWithLevel(level = "1")
            .observe(this) { categoryBeans ->
                //添加全部分类按钮（分类名显示是在adapter内自动更正为显示名“全部”，数据模型显示上层分类名称）
                categoryBeans.add(
                    0, MarketCategoryBean(
                        categoryCode = "-1",
                        categoryName = "全部分类",
                        parentCode = "",
                        isSelect = true
                    )
                )

                binding.libMarketActivityGroupProductListFilterScreenBar.initBar(
                    activity = this,
                    categoryBeans = categoryBeans,
                    productType = ProductCommonFilterBarView.ProductType.GROUP,
                    block = { currentSort, currentPrice, currentFilterCode, _ ->
                        //排序参数
                        when (currentSort) {
                            ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_DEFAULT -> {
                                //默认排序
                                marketGroupProductRequest.orderField.clear()
                                marketGroupProductRequest.orderDirection = null
                            }

                            ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_ORDER_ASC -> {
                                //价格由低到高
                                marketGroupProductRequest.orderField.clear()
                                marketGroupProductRequest.orderDirection = "ASC"
                                marketGroupProductRequest.orderField.add("PRICE")
                            }

                            ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_ORDER_REVERSE -> {
                                //价格由高到低
                                marketGroupProductRequest.orderField.clear()
                                marketGroupProductRequest.orderDirection = "DESC"
                                marketGroupProductRequest.orderField.add("PRICE")
                            }

                            ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_SALE_REVERSE -> {
                                //销量由高到低
                                marketGroupProductRequest.orderField.clear()
                                marketGroupProductRequest.orderDirection = "DESC"
                                marketGroupProductRequest.orderField.add("SOLD_VOLUME")
                            }
                        }
                        //价格区间值参数
                        if (currentPrice.size > 0) {
                            currentPrice.forEachIndexed { index, price ->
                                if (index == 0) {
                                    marketGroupProductRequest.minPrice = price
                                } else {
                                    marketGroupProductRequest.maxPrice = price
                                }
                            }
                        }
                        //筛选过滤CODE参数
                        if (currentFilterCode.size > 0) {
                            if (marketGroupProductRequest.goodsFilterTypeEnums == null) {
                                marketGroupProductRequest.goodsFilterTypeEnums = ArrayList()
                            } else {
                                marketGroupProductRequest.goodsFilterTypeEnums?.clear()
                            }
                            currentFilterCode.forEach {
                                marketGroupProductRequest.goodsFilterTypeEnums?.add(it.code)
                            }
                        } else {
                            marketGroupProductRequest.goodsFilterTypeEnums = null
                        }

                        pageNum = 1
                        requestGroupProducts(requestType = RequestType.Refresh)
                    })
            }

        requestFilterCodes()
    }

    private fun getCategoryProductsFail(errorType: Int) {
        if (errorType == 200003) {
            onFailed(FailedView.PRODUCT_GROUP_TIPS)
        } else {
            onFailed(FailedView.V2_FAILED_FAIL)
        }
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
            pageNum = 1
            requestGroupProducts(requestType = RequestType.Refresh)
        }
    }

    private fun onFailed(failType: Int?) {
        if (this.networkAvailable()) {
            if (productAdapter.itemCount == 0) {
                when (failType) {
                    FailedView.PRODUCT_GROUP_TIPS -> {
                        binding.libMarketActivityGroupProductListFail.setFailedType(FailedView.PRODUCT_GROUP_TIPS)
                    }

                    FailedView.V2_FAILED_FAIL -> {
                        binding.libMarketActivityGroupProductListFail.setFailedType(FailedView.V2_FAILED_FAIL)
                    }

                    else -> {
                        binding.libMarketActivityGroupProductListFail.setFailedType(FailedView.V2_NO_DATA)
                    }
                }

                binding.libMarketActivityGroupProductListRecyclerView.visibility = View.GONE
            } else {
                binding.libMarketActivityGroupProductListFail.setFailedType(FailedView.FAILED_NORMAL)

                binding.libMarketActivityGroupProductListRecyclerView.visibility = View.VISIBLE
            }
        } else {
            binding.libMarketActivityGroupProductListFail.setFailedType(FailedView.V2_NET_FAIL)

            binding.libMarketActivityGroupProductListRecyclerView.visibility = View.GONE
            toast("网络不可用，请稍后再试")
        }
    }

}