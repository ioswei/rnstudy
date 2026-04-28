package com.sisyphe.market.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MarketHomeViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.statusBarHeight
import com.pocket.doraemon.systemBarAppearance
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnRefreshLoadMoreListener
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.CenterLayoutManager
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.FilterCodeEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryDetailCategoryEntity
import com.sisyphe.gaea.pojo.market.request.MarketHomeCategoryDetailCategoryRequest
import com.sisyphe.gaea.pojo.market.request.MarketHomeCategoryDetailProductListRequest
import com.sisyphe.market.activity.adapter.MarketHomeCategoryDetailCategoryAdapter
import com.sisyphe.market.activity.adapter.ProductCategoryListAdapter
import com.sisyphe.market.activity.adapter.ProductGridCategoryListAdapter
import com.sisyphe.market.activity.view.CategoryDetailFilterBarView.CategoryDetailFilter
import com.sisyphe.mobile.databinding.LibMarketActivityMarketHomeCategoryDetailBinding

import com.sisyphe.framework.networkAvailable
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城分类-分类详情
 */
@Route(path = Router.ActivityScope.marketHomeCategoryDetail, name = "商城分类详情")
@AndroidEntryPoint
class MarketHomeCategoryDetailActivity : AppCompatActivity() {

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    private lateinit var binding: LibMarketActivityMarketHomeCategoryDetailBinding
    private val viewModel: MarketHomeViewModel by viewModels()
    private val productViewModel: ProductViewModel by viewModels()
    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    //顶部横向滚动分类适配器
    private val categoryAdapter by lazy {
        MarketHomeCategoryDetailCategoryAdapter(block = { position, bean ->
            currentCategoryCode = bean.categoryContentId
            productRequest.contentCategoryId = currentCategoryCode
            scrollCenter2Position(position)
            binding.libMarketActivityMarketHomeCategoryDetailCategoryLoadDialog.visibility =
                View.VISIBLE
            requestRefresh()
        })
    }

    //顶部竖直滚动垂直列表分类适配器
    private val productLinearAdapter by lazy { ProductCategoryListAdapter(this) }

    //顶部竖直滚动九宫格列表分类适配器
    private val productGridAdapter by lazy { ProductGridCategoryListAdapter(this) }

    /**
     * 布局方式：竖直-Linear、九宫格-Grid
     */
    private var currentLayoutType = "Linear"

    /***
     * 楼层名称
     */
    @Autowired(name = CommonConstant.BundleKey.FLOOR_NAME)
    @JvmField
    var floorName: String? = null

    /***
     * 楼层ID
     */
    @Autowired(name = CommonConstant.BundleKey.FLOOR_ID)
    @JvmField
    var floorId: String? = null

    /***
     * 分类CODE
     */
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    @JvmField
    var categoryCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER)
    @JvmField
    var categoryCurrentFilter: String? = CategoryDetailFilter.Normal.type

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_SHOW)
    @JvmField
    var categoryShow: Boolean? = true

    //当前分类CODE
    private var currentCategoryCode: String? = null

    //根据楼层和分类请求Request
    private val productRequest by lazy {
        MarketHomeCategoryDetailProductListRequest(id = floorId, contentCategoryId = categoryCode)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityMarketHomeCategoryDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        systemBarAppearance {
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }
        ARouter.getInstance().inject(this)

        initView()
        initFailed()

        currentCategoryCode = categoryCode
        if (categoryShow == true) {
            requestCategory()
            if (categoryCode.isNullOrEmpty()) {
                dealInitRequest()
            }
        } else {
            dealInitRequest()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.libMarketActivityMarketHomeCategoryDetailTitleBarShoppingCart.refreshData()
    }

    private fun initView() {
        binding.root.setPadding(0, statusBarHeight(), 0, 0)
        binding.libMarketActivityMarketHomeCategoryDetailTitleBarTitle.text = floorName

        binding.libMarketActivityMarketHomeCategoryDetailTitleBarBack.setRepeatClickListener { finish() }

        binding.libMarketActivityMarketHomeCategoryDetailCategoryRecyclerView.apply {
            layoutManager = CenterLayoutManager(
                this@MarketHomeCategoryDetailActivity,
                RecyclerView.HORIZONTAL,
                false
            )
            adapter = categoryAdapter
        }

        productLinearAdapter.showStyle = 1
        binding.libMarketActivityMarketHomeCategoryDetailCategoryProductRecyclerView.apply {
            layoutManager = LinearLayoutManager(
                this@MarketHomeCategoryDetailActivity,
                RecyclerView.VERTICAL,
                false
            )
            adapter = productLinearAdapter
        }

        binding.libMarketActivityMarketHomeCategoryDetailCategoryFilterScreenBar.setFilterBar(
            this@MarketHomeCategoryDetailActivity,
            filterCode = categoryCurrentFilter,
            block = { normalFilter, priceList, filterCodeList, layoutType ->
                if (layoutType == currentLayoutType) {
                    // 切换筛选条件，请求接口
                    switchFilterSort(
                        normalFilter = normalFilter,
                        priceList = priceList,
                        filterCodeList = filterCodeList
                    )
                } else {
                    currentLayoutType = layoutType
                    // 切换布局，无须请求接口
                    binding.libMarketActivityMarketHomeCategoryDetailCategoryProductRecyclerView.apply {
                        if (layoutType == "Grid") {
                            layoutManager =
                                GridLayoutManager(this@MarketHomeCategoryDetailActivity, 3)
                            adapter = productGridAdapter
                            setPadding(16.roundPx(), 0, 4.roundPx(), 0)
                        } else {
                            layoutManager = LinearLayoutManager(
                                this@MarketHomeCategoryDetailActivity,
                                RecyclerView.VERTICAL,
                                false
                            )
                            adapter = productLinearAdapter
                            setPadding(4.roundPx(), 0, 4.roundPx(), 0)
                        }
                    }
                }
            }
        )

        productLinearAdapter.setOnAddCartClickListener(object :
            ProductCategoryListAdapter.ItemClickListener {
            override fun onAddCart(spuType: Int, spuCode: String, goodsEntity: GoodsEntity?) {
                dealAddCart(spuCode)
            }
        })

        productGridAdapter.setOnAddCartClickListener(object :
            ProductCategoryListAdapter.ItemClickListener {
            override fun onAddCart(spuType: Int, spuCode: String, goodsEntity: GoodsEntity?) {
                dealAddCart(spuCode)
            }
        })

        binding.libMarketActivityMarketHomeCategoryDetailCategoryRefresh.setOnRefreshLoadMoreListener(
            object : OnRefreshLoadMoreListener {
                override fun onRefresh(refreshLayout: RefreshLayout) {
                    //刷新
                    requestRefresh()
                }

                override fun onLoadMore(refreshLayout: RefreshLayout) {
                    //加载更多
                    requestProduct()
                }

            })
    }

    private fun scrollCenter2Position(position: Int) {
        binding.libMarketActivityMarketHomeCategoryDetailCategoryRecyclerView.apply {
            (layoutManager as CenterLayoutManager)
                .smoothScrollToPosition(
                    this,
                    RecyclerView.State(),
                    position
                )
        }
    }

    /**
     * 获取分类名称列表
     */
    private fun requestCategory() {
        viewModel.marketHomeCategoryFloorCategory(MarketHomeCategoryDetailCategoryRequest(floorId))
            .observe(this) {
                val categoryList = mutableListOf<MarketHomeCategoryDetailCategoryEntity>()
                categoryList.add(MarketHomeCategoryDetailCategoryEntity(categoryContentName = "全部"))

                var scrollPosition = 0
                val categoryBeans = it.response?.data
                if (categoryBeans?.isNotEmpty() == true) {
                    val isContain =
                        categoryBeans.any { bean -> bean.categoryContentId == categoryCode }
                    categoryList.addAll(categoryBeans)
                    if (isContain) {
                        for (i in 0 until categoryList.size) {
                            if (categoryList[i].categoryContentId == categoryCode) {
                                categoryList[i].isSelect = true
                                scrollPosition = i
                                break
                            }
                        }
                        dealInitRequest()
                    } else {
                        categoryList[0].isSelect = true
                    }
                } else {
                    categoryList[0].isSelect = true
                }
                categoryAdapter.setAllData(categoryList)

                binding.libMarketActivityMarketHomeCategoryDetailCategoryRecyclerView.postDelayed({
                    if (scrollPosition > 0) {
                        scrollCenter2Position(scrollPosition)
                    }
                }, 50)
            }
    }

    /**
     *  请求商品数据
     */
    private fun requestProduct() {
        viewModel.marketHomeCategoryFloorProductList(productRequest).observe(this) {
            //处理刷新和加载状态
            if (productRequest.pageNum == 1) {
                binding.libMarketActivityMarketHomeCategoryDetailCategoryRefresh.finishRefresh()
                binding.libMarketActivityMarketHomeCategoryDetailCategoryLoadDialog.visibility =
                    View.GONE
            } else {
                binding.libMarketActivityMarketHomeCategoryDetailCategoryRefresh.finishLoadMore()
            }

            //数据添加
            val productBeans = it.response?.data?.records
            if (productRequest.pageNum == 1) {
                productBeans?.let { beans ->
                    productLinearAdapter.setData(beans)
                    productGridAdapter.setData(beans)
                }
            } else {
                productBeans?.let { beans ->
                    productLinearAdapter.addData(beans)
                    productGridAdapter.addData(beans)
                }
            }

            //处理是否还有下一页数据
            if (it.response?.data?.hasNextPage == false) {
                binding.libMarketActivityMarketHomeCategoryDetailCategoryRefresh.setNoMoreData(true)
            } else {
                productRequest.pageNum++
                binding.libMarketActivityMarketHomeCategoryDetailCategoryRefresh.setNoMoreData(false)
            }

            onFailed()
        }
    }

    /**
     * 切换过滤筛选条件
     */
    private fun switchFilterSort(
        normalFilter: String?,
        priceList: MutableList<String?>,
        filterCodeList: MutableList<FilterCodeEntity>
    ) {
        productRequest.apply {
            id = floorId
            contentCategoryId = if (currentCategoryCode != "") currentCategoryCode else null
            categoryFloorListSort = normalFilter
            dealRequestParams(priceList, filterCodeList)
        }

        binding.libMarketActivityMarketHomeCategoryDetailCategoryLoadDialog.visibility =
            View.VISIBLE
        requestRefresh()
    }

    /**
     * 处理区间价格和标签过滤
     */
    private fun dealRequestParams(
        priceList: MutableList<String?>,
        filterCodeList: MutableList<FilterCodeEntity>
    ) {
        //价格区间值参数
        productRequest.minPrice = null
        productRequest.maxPrice = null
        if (priceList.size > 0) {
            priceList.forEachIndexed { index, price ->
                if (index == 0) {
                    productRequest.minPrice = price
                } else {
                    productRequest.maxPrice = price
                }
            }
        }

        //筛选过滤CODE参数
        if (filterCodeList.size > 0) {
            productRequest.goodsFilterTypeEnums.clear()
            filterCodeList.forEach {
                productRequest.goodsFilterTypeEnums.add(it.code)
            }
        } else {
            productRequest.goodsFilterTypeEnums.clear()
        }
    }

    /**
     * 处理添加购物车
     */
    private fun dealAddCart(spuCode: String) {
//        skuBottomSheetGlue.glue(
//            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//            spuCode = spuCode,
//            sourceName = "",
//            fm = supportFragmentManager
//        ) {
//            setProductViewModel(productViewModel)
//            setShoppingCartViewModel(shoppingCartViewModel)
//            setOnAddShoppingCartListener { aBoolean, count ->
//                if (aBoolean) {
//                    toast("已加入购物车")
//                } else {
//                    toast("加入购物车失败")
//                }
//            }
//        }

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

    private fun dealInitRequest() {
        when (categoryCurrentFilter) {
            CategoryDetailFilter.BestSell.type -> {
                switchFilterSort(
                    normalFilter = categoryCurrentFilter,
                    priceList = mutableListOf(),
                    filterCodeList = mutableListOf()
                )
            }

            CategoryDetailFilter.NewGoods.type, CategoryDetailFilter.OnSale.type -> {
                switchFilterSort(
                    normalFilter = null,
                    priceList = mutableListOf(),
                    filterCodeList = mutableListOf(FilterCodeEntity(code = categoryCurrentFilter!!))
                )
            }

            else -> {
                requestRefresh()
            }
        }
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            binding.libMarketActivityMarketHomeCategoryDetailCategoryRefresh.finishRefresh()
            onFailed()

            toast("网络不可用，请稍后再试")
        } else {
            productRequest.pageNum = 1
            requestProduct()
        }
    }

    private fun initFailed() {
        binding.libMarketActivityMarketHomeCategoryDetailCategoryFail.setRefreshShow(true)

        binding.libMarketActivityMarketHomeCategoryDetailCategoryFail.setOnRefreshClickListener(
            object :
                FailedView.OnRefreshClickListener {
                override fun onRefresh() {
                    binding.libMarketActivityMarketHomeCategoryDetailCategoryLoadDialog.visibility =
                        View.VISIBLE
                    requestRefresh()
                }
            })
    }

    private fun onFailed() {
        if (this.networkAvailable()) {
            if (productLinearAdapter.itemCount == 0) {
                binding.libMarketActivityMarketHomeCategoryDetailCategoryFail.setFailedType(
                    FailedView.V2_NO_DATA
                )

                binding.libMarketActivityMarketHomeCategoryDetailCategoryProductRecyclerView.visibility =
                    View.GONE
            } else {
                binding.libMarketActivityMarketHomeCategoryDetailCategoryFail.setFailedType(
                    FailedView.FAILED_NORMAL
                )

                binding.libMarketActivityMarketHomeCategoryDetailCategoryProductRecyclerView.visibility =
                    View.VISIBLE
            }
        } else {
            if (productLinearAdapter.itemCount == 0) {
                binding.libMarketActivityMarketHomeCategoryDetailCategoryFail.setFailedType(
                    FailedView.V2_NET_FAIL
                )

                binding.libMarketActivityMarketHomeCategoryDetailCategoryProductRecyclerView.visibility =
                    View.GONE
            }
            toast("网络不可用，请稍后再试")
        }
    }

}