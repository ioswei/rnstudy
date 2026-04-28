package com.sisyphe.market.activity

import BookFlippingHeaderView
import android.graphics.Color
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.PopupWindow
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.core.util.forEach
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MarketHomeViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnRefreshLoadMoreListener
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.BookFlippingFooterView
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.FlowLayout
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.gaea.entity.FilterCodeEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.request.MarketCategoryProductsRequest
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.adapter.ProductCategoryListAdapter
import com.sisyphe.market.activity.view.ProductCommonFilterBarView
import com.sisyphe.mobile.databinding.LibMarketActivityProductCategoryListBinding
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCategoryPopwindowBinding
import com.sisyphe.market.viewModel.CategoryViewModel

import com.sisyphe.framework.networkAvailable
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@Route(path = Router.ActivityScope.productCategoryList, name = "商品分类列表")
@AndroidEntryPoint
class ProductCategoryListActivity : AppCompatActivity() {

    private val marketHomeViewModel: MarketHomeViewModel by viewModels()

    private val productViewMode: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Inject
    lateinit var categoryViewModel: CategoryViewModel

    private var mPageNum = 1

    /**
     * 0：加載更多； 1：刷新
     */
    private var refreshStatus = 0

    @Inject
    lateinit var productAdapter: ProductCategoryListAdapter

    private var requestProduct: MarketCategoryProductsRequest? = null

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    @JvmField
    var categoryCurrentCode: String? = ""

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_NAME)
    @JvmField
    var categoryName: String? = null

    @Autowired(name = CommonConstant.BundleKey.LEVEL)
    @JvmField
    var level: Int? = 0

    lateinit var binding: LibMarketActivityProductCategoryListBinding

    private var mPopupWindow2Category: PopupWindow? = null

    //当前选中分类树
    private var currentFirstCategoryTreeBeans = mutableListOf<MarketCategoryBean>()
    private var currentSecondCategoryTreeBeans = mutableListOf<MarketCategoryBean>()
    private var currentThreeCategoryTreeBeans = mutableListOf<MarketCategoryBean>()

    //当前选中一级分类item
    private var currentFirstCategoryBean: MarketCategoryBean? = null

    //当前选中二级分类item
    private var currentSecondCategoryBean: MarketCategoryBean? = null

    //当前选中三级分类item
    private var currentThreeCategoryBean: MarketCategoryBean? = null

    private var currentCategoryBean: MarketCategoryBean? = null

    private var currentSort: ProductCommonFilterBarView.ProductCommonFilterBarSort? = null
    private var currentPrice: MutableList<String?> = mutableListOf()
    private var currentFilterCodeBean: MutableList<FilterCodeEntity> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityProductCategoryListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(Color.WHITE)
            navigationBarColor(Color.TRANSPARENT)
        }

        ARouter.getInstance().inject(this)

        with(binding.libMarketActivityProductCategoryListRecyclerView) {
            layoutManager = LinearLayoutManager(this@ProductCategoryListActivity)
            adapter = productAdapter
            productAdapter.sourceName = "分类商品列表页"
        }

        productAdapter.categoryCode = categoryCurrentCode ?: ""
        val strings = categoryName?.split("·")
        val categoryNameTitle = if ((strings?.size ?: 0) > 0) {
            strings?.get(0)
        } else {
            ""
        }
        dealCultural()
        binding.libMarketActivityProductCategoryListTitle.text = categoryNameTitle

        binding.libMarketActivityProductCategoryListNavBack.setOnClickListener { onBackPressed() }

        binding.libMarketActivityProductCategoryListTitle.setRepeatClickListener {
            showCategoryPopWindow(block = {
                // 一级分类回调（更新标题）
                if (it.childList.size > 0 && it.childList[0].categoryCode == "-1") {
                    it.childList[0].isSelect = true
                }
                currentFirstCategoryBean = it
                currentCategoryBean = it
                //切换二级分类（更新二级分类）
                currentSecondCategoryTreeBeans = it.childList
                binding.libMarketActivityProductCategoryListCategoryBar.update(
                    productType = currentCategoryBean?.hasCulture == true,
                    categoryBeans = currentSecondCategoryTreeBeans
                )
                //切换三级分类(无数据，隐藏控件)
                currentThreeCategoryTreeBeans = mutableListOf()
                binding.libMarketActivityProductCategoryListFilterScreenBar.updateCategory(
                    beans = currentThreeCategoryTreeBeans,
                    isReset = true
                )

                binding.libMarketActivityProductCategoryListTitle.text = currentCategoryBean?.categoryName

                dealCultural(currentCategoryBean?.categoryCode)
                //选择一级分类需要重置当前筛选数据
                currentSort = null
                currentFilterCodeBean = mutableListOf()
                currentPrice = mutableListOf()

                mPageNum = 1
                requestProduct(true)
            })
        }

        setRefreshLoadMoreListener()

        initFailed()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        categoryCurrentCode?.let { queryCategoryTree(it) }
        dealCultural()
        requestFilterCodes()

        requestProduct(true)
    }

    override fun onResume() {
        super.onResume()
        binding.libMarketActivityProductCategoryListShoppingCart.refreshData()
    }

    private fun dealCultural(categoryCode: String? = null) {
        val selectedCategoryCode = categoryCode ?: categoryCurrentCode
        productAdapter.setCulturalStyle(selectedCategoryCode?.uppercase()?.startsWith("BR") ?: false)
    }

    private fun setRefreshLoadMoreListener() {
        binding.smartRefresh.apply {
            setRefreshHeader(BookFlippingHeaderView(context = this@ProductCategoryListActivity, theme = BookFlippingHeaderView.Theme.BLACK))
            setRefreshFooter(BookFlippingFooterView(context = this@ProductCategoryListActivity, theme = BookFlippingFooterView.Theme.BLACK))
            setOnRefreshLoadMoreListener(object : OnRefreshLoadMoreListener {

                override fun onRefresh(refreshLayout: RefreshLayout) {
                    requestRefresh()
                    binding.libMarketActivityProductCategoryListShoppingCart.refreshData()
                }

                override fun onLoadMore(refreshLayout: RefreshLayout) {
                    refreshStatus = 0
                    requestProduct(false)
                }

            })
        }

        productAdapter.setOnAddCartClickListener(object : ProductCategoryListAdapter.ItemClickListener {
            override fun onAddCart(spuType: Int, spuCode: String, goodsEntity: GoodsEntity?) {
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
    }

    /**
     * 默认排序
     * {
     * "frontCategoryCode": [],
     * "goodsFilterTypeEnums": [],
     * "maxPrice": 0,
     * "minPrice": 0,
     * "orderDirection": "",
     * "orderField": [],
     * "pageNum": 1,
     * "pageSize": 10
     * }
     */
    private fun requestProduct(isResetFilter: Boolean) {
        if (isResetFilter) {
            currentSort = null
            currentPrice.clear()
            currentFilterCodeBean.clear()
            if (requestProduct != null) {
                //重置排序参数
                requestProduct?.orderField?.clear()
                requestProduct?.orderDirection = null
                //重置区间价
                requestProduct?.minPrice = null
                requestProduct?.maxPrice = null
                //重置筛选过滤CODE参数
                requestProduct?.goodsFilterTypeEnums = null
            }
        }

        if (requestProduct == null) {
            requestProduct = MarketCategoryProductsRequest()
            val categoryCodes: MutableList<String> = mutableListOf()
            categoryCurrentCode?.let { categoryCodes.add(it) }
            requestProduct?.frontCategoryCode = categoryCodes
            requestProduct?.orderField = arrayListOf()
            requestProduct?.pageSize = 10
        } else {
            val categoryCodes: MutableList<String> = mutableListOf()
            categoryCurrentCode = if (currentCategoryBean?.categoryCode == "-1") {
                currentCategoryBean?.parentCode
            } else {
                currentCategoryBean?.categoryCode
            }
            categoryCurrentCode?.let { categoryCodes.add(it) }
            requestProduct?.frontCategoryCode = categoryCodes
        }

        //排序参数
        when (currentSort) {
            ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_DEFAULT -> {
                //默认排序
                requestProduct?.orderField?.clear()
                requestProduct?.orderDirection = null
            }

            ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_ORDER_ASC -> {
                //价格由低到高
                requestProduct?.orderField?.clear()
                requestProduct?.orderDirection = "ASC"
                requestProduct?.orderField?.add("PRICE")
            }

            ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_ORDER_REVERSE -> {
                //价格由高到低
                requestProduct?.orderField?.clear()
                requestProduct?.orderDirection = "DESC"
                requestProduct?.orderField?.add("PRICE")
            }

            ProductCommonFilterBarView.ProductCommonFilterBarSort.SORT_SALE_REVERSE -> {
                //销量由高到低
                requestProduct?.orderField?.clear()
                requestProduct?.orderDirection = "DESC"
                requestProduct?.orderField?.add("SOLD_VOLUME")
            }

            else -> {}
        }

        //价格区间值参数
        if (currentPrice.size > 0) {
            currentPrice.forEachIndexed { index, price ->
                if (index == 0) {
                    requestProduct?.minPrice = price
                } else {
                    requestProduct?.maxPrice = price
                }
            }
        } else {
            requestProduct?.minPrice = null
            requestProduct?.maxPrice = null
        }

        //筛选过滤CODE参数
        if (currentFilterCodeBean.size > 0) {
            if (requestProduct?.goodsFilterTypeEnums == null) {
                requestProduct?.goodsFilterTypeEnums = ArrayList()
            } else {
                requestProduct?.goodsFilterTypeEnums?.clear()
            }
            currentFilterCodeBean.forEach {
                requestProduct?.goodsFilterTypeEnums?.add(it.code)
            }
        } else {
            requestProduct?.goodsFilterTypeEnums = null
        }

        requestProduct?.pageNum = mPageNum
        marketHomeViewModel.marketFloorCategoryProducts(requestProduct!!).observe(this) {
            val response = it.cacheResponse
            if (null != response) {
                getCategoryProductsSuccess(response)
            } else {
                getCategoryProductsFail()
            }
        }
    }

    private fun dealRefreshStatus(response: MarketProductResponse) {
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

    private fun getCategoryProductsSuccess(response: MarketProductResponse) {
        dealRefreshStatus(response)
        val pageNum = response.data.current
        val productBeans = response.data.records

        if (pageNum == 1) {
            productAdapter.setData(productBeans)
            binding.libMarketActivityProductCategoryListRecyclerView.layoutManager?.scrollToPosition(0)
        } else {
            productAdapter.addData(productBeans)
        }
        if (pageNum == 1 && (productBeans.size == 0)) {
            binding.libMarketActivityProductCategoryListRecyclerView.visibility = View.GONE
            binding.libMarketActivityProductCategoryListFaile.visibility = View.VISIBLE
        } else {
            binding.libMarketActivityProductCategoryListRecyclerView.visibility = View.VISIBLE
            binding.libMarketActivityProductCategoryListFaile.visibility = View.GONE
        }

        onFailed(FailedView.FAILED_DEFAULT)
    }


    /**
     * 分类筛选菜单
     */
    private fun showCategoryPopWindow(block: (MarketCategoryBean) -> Unit) {
        if (mPopupWindow2Category?.isShowing == true) {
            return
        }
        val mWindowBinding =
            LibMarketLayoutProductCategoryPopwindowBinding.inflate(
                LayoutInflater.from(this),
                null,
                false
            )

        val width = (52 * 5 + 8 * 4 + 32).roundPx()
        mPopupWindow2Category = PopupWindow(
            width,//com.pocket.doraemon.screenWidth,//(52 * 5 + 32).roundPx(), //
            ViewGroup.LayoutParams.WRAP_CONTENT//200.roundPx()//ViewGroup.LayoutParams.WRAP_CONTENT
        )

        mPopupWindow2Category?.apply {
            setBackgroundDrawable(
                ResourcesCompat.getDrawable(
                    resources,
                    android.R.color.transparent,
                    null
                )
            )
            setOnDismissListener { setBackgroundAlpha(1f) }
            contentView = mWindowBinding.root
            isOutsideTouchable = true
            isFocusable = true

            val w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            mWindowBinding.root.measure(w, h)
        }

        mWindowBinding.libMarketLayoutProductCategoryPopwindowContainerFilterFlow.apply {
            setMaxLinesCount(10000)
            setHorizontalSpacing(8f.roundPx())
            setVerticalSpacing(8f.roundPx())
            setAdapter(currentFirstCategoryTreeBeans,
                R.layout.lib_market_layout_product_category_popwindow_container_item,
                object : FlowLayout.ItemView<MarketCategoryBean?>() {
                    override fun getCover(
                        item: MarketCategoryBean?,
                        holder: FlowLayout.ViewHolder?,
                        inflate: View?,
                        position: Int
                    ) {
                        holder?.getView<TextView>(R.id.lib_market_layout_product_category_popwindow_container_filter_flow_item)
                            .apply {
                                this?.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                                this?.text = item?.categoryName ?: ""
                                if (item?.isSelect == true) {
                                    this?.setTextColor(Color.parseColor("#046626"))
                                    this?.setBackgroundResource(R.drawable.lib_market_shape_blue_bg_frame_radius_16)
                                } else {
                                    this?.setTextColor(Color.parseColor("#7A7A7A"))
                                    this?.setBackgroundResource(R.drawable.lib_market_shape_gray_bg_radius_16)
                                }
                                this?.setRepeatClickListener {
                                    val itemViews =
                                        mWindowBinding.libMarketLayoutProductCategoryPopwindowContainerFilterFlow.getViewList()
                                    itemViews?.forEach { index, view ->
                                        if (view is TextView) {
                                            if (index == position) {
                                                view.setTextColor(Color.parseColor("#046626"))
                                                view.setBackgroundResource(R.drawable.lib_market_shape_blue_bg_frame_radius_16)
                                            } else {
                                                view.setTextColor(Color.parseColor("#7A7A7A"))
                                                view.setBackgroundResource(R.drawable.lib_market_shape_gray_bg_radius_16)
                                            }
                                        }
                                    }
                                    mWindowBinding.libMarketLayoutProductCategoryPopwindowContainerFilterFlow.requestLayoutInner()
                                    currentFirstCategoryTreeBeans.forEach { firstBean ->
                                        firstBean.isSelect =
                                            firstBean.categoryCode == item?.categoryCode
                                        //选中需要重置所有子分类选中状态
                                        firstBean.childList.forEach { secondBean ->
                                            secondBean.isSelect = false
                                            secondBean.childList.forEach { threeBean ->
                                                threeBean.isSelect = false
                                            }
                                        }
                                    }
                                    // 刷新切换请求商品列表
                                    item?.let { block.invoke(it) }
                                    mPopupWindow2Category?.dismiss()
                                }
                            }
                    }
                })
        }

        mPopupWindow2Category?.showAtLocation(
            binding.libMarketActivityProductCategoryListTitle,
            Gravity.CENTER_HORIZONTAL or Gravity.TOP,
            0,
            com.pocket.doraemon.statusBarHeight() + 36.roundPx()
        )
        setBackgroundAlpha(0.6f)
    }


    /**
     * 设置页面的透明度
     * @param bgAlpha 1表示不透明
     */
    private fun setBackgroundAlpha(bgAlpha: Float) {
        val lp = window?.attributes
        lp?.alpha = bgAlpha
        if (bgAlpha == 1f) {
            //不移除该Flag的话,在有视频的页面上的视频会出现黑屏
            window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        } else {
            //主要解决在华为手机上半透明效果无效
            window?.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
        window?.attributes = lp
    }

    /**
     * 请求查询商品筛选码表
     */
    private fun requestFilterCodes() {
        marketHomeViewModel.queryProductFilterCodes().observe(this) {
            binding.libMarketActivityProductCategoryListFilterScreenBar.setFixedFilterCode(
                it.response?.data ?: mutableListOf()
            )
        }
    }

    private fun queryCategoryTree(categoryCode: String) {
        //当前未初始化，需要从数据库中查询
        categoryViewModel.queryMarketCategoryListWithAll()
            .observe(this) { categoryBeans ->
                val level1 = arrayListOf<MarketCategoryBean>()
                val level2 = arrayListOf<MarketCategoryBean>()
                val level3 = arrayListOf<MarketCategoryBean>()

                //分组（依据一、二、三级类目）
                categoryBeans.forEach {
                    when (it.level) {
                        1 -> {
                            level1.add(it)
                        }

                        2 -> {
                            level2.add(it)
                        }

                        3 -> {
                            level3.add(it)
                        }
                    }
                }

                //组装2、3级分类
                level2.forEach { it2 ->
                    val categoryCode2 = it2.categoryCode
                    it2.childList = mutableListOf()
                    level3.forEach { it3 ->
                        if (categoryCode2 == it3.parentCode) {
                            it2.childList.add(it3)
                        }
                    }
                }

                //组装1、2级分类
                level1.forEach { it1 ->
                    val categoryCode1 = it1.categoryCode
                    it1.childList = mutableListOf()
                    level2.forEach { it2 ->
                        if (categoryCode1 == it2.parentCode) {
                            it1.childList.add(it2)
                        }
                    }
                }
                level1.forEach { firstBean ->
                    firstBean.childList.forEach { secondBean ->
                        secondBean.childList.add(
                            0,
                            MarketCategoryBean(
                                parentCode = secondBean.categoryCode,
                                categoryCode = "-1",
                                categoryName = "全部${secondBean.categoryName}",
                                level = 3,
                                isSelect = false,
                                hasCulture = firstBean.hasCulture,
                                iconUrl = firstBean.iconUrl
                            )
                        )
                    }
                    firstBean.childList.add(
                        0,
                        MarketCategoryBean(
                            parentCode = firstBean.categoryCode,
                            categoryCode = "-1",
                            categoryName = "全部",
                            level = 2,
                            isSelect = false,
                            hasCulture = firstBean.hasCulture,
                            iconUrl = firstBean.iconUrl
                        )
                    )

                }
                currentFirstCategoryTreeBeans = level1
                dealSelect(categoryCode)
            }
    }

    private fun dealSelect(categoryCode: String) {
        //已经初始化，从内存中读取查询
        currentFirstCategoryTreeBeans.forEach { firstCategoryBean ->
            val firstCategoryCode = firstCategoryBean.categoryCode
            val secondCategoryBeans = firstCategoryBean.childList
            if (firstCategoryCode == categoryCode) {
                currentCategoryBean = firstCategoryBean
                currentFirstCategoryBean = firstCategoryBean
                firstCategoryBean.isSelect = true
                currentSecondCategoryTreeBeans = secondCategoryBeans
            } else {
                firstCategoryBean.isSelect = false
            }

            secondCategoryBeans.forEach { secondCategoryBean ->
                val secondCategoryCode = secondCategoryBean.categoryCode
                val threeCategoryBeans = secondCategoryBean.childList
                if (secondCategoryCode == categoryCode) {
                    firstCategoryBean.isSelect = true
                    secondCategoryBean.isSelect = true
                    if (secondCategoryBean.childList.size > 0) {
                        secondCategoryBean.childList[0].isSelect = true
                    }

                    currentCategoryBean = secondCategoryBean
                    currentFirstCategoryBean = firstCategoryBean
                    currentSecondCategoryBean = secondCategoryBean

                    currentSecondCategoryTreeBeans = secondCategoryBeans
                    currentThreeCategoryTreeBeans = threeCategoryBeans

                } else {
                    secondCategoryBean.isSelect = false
                }

                threeCategoryBeans.forEach { threeCategoryBean ->
                    val threeCategoryCode = threeCategoryBean.categoryCode
                    if (threeCategoryCode == categoryCode) {
                        firstCategoryBean.isSelect = true
                        secondCategoryBean.isSelect = true
                        threeCategoryBean.isSelect = true
                        if (threeCategoryBean.childList.size > 0) {
                            threeCategoryBean.childList[0].isSelect = true
                        }

                        currentCategoryBean = threeCategoryBean
                        currentFirstCategoryBean = firstCategoryBean
                        currentSecondCategoryBean = secondCategoryBean

                        currentSecondCategoryTreeBeans = secondCategoryBeans
                        currentThreeCategoryTreeBeans = threeCategoryBeans
                    } else {
                        threeCategoryBean.isSelect = false
                    }

                }
            }
        }

        //以前设置的标题是选中id的标题，现在修改为一级标题
        if (binding.libMarketActivityProductCategoryListTitle.text.toString().isEmpty()) {
            binding.libMarketActivityProductCategoryListTitle.text = currentFirstCategoryBean?.categoryName
        }

        //接受二级分类
        if (currentSecondCategoryTreeBeans.isNotEmpty() && currentSecondCategoryTreeBeans.indexOfFirst { it.isSelect } == -1) {
            //处理二级分类没有选中项时默认选中第一项全部分类
            currentSecondCategoryTreeBeans[0].isSelect = true
        }
        binding.libMarketActivityProductCategoryListCategoryBar.initBar(
            activity = this,
            categoryBeans = currentSecondCategoryTreeBeans,
            position = currentSecondCategoryTreeBeans.indexOfFirst { it.isSelect },
            productType = currentFirstCategoryBean?.hasCulture == true,
            block = {
                // 二级分类回调
                it.childList.forEach { childBean ->
                    childBean.isSelect = childBean.categoryCode == "-1"
                }
                currentSecondCategoryBean = it
                currentCategoryBean = it
                //切换三级分类（更新三级分类）
                currentThreeCategoryTreeBeans = it.childList
                // 切换三级分类
                binding.libMarketActivityProductCategoryListFilterScreenBar.updateCategory(
                    beans = currentThreeCategoryTreeBeans,
                    isReset = false
                )

                categoryCurrentCode = if (it.categoryCode == "-1") {
                    it.parentCode
                } else {
                    it.categoryCode
                }
                mPageNum = 1
                requestProduct(false)
            })
        //接受三级分类(以及筛选数据)
        binding.libMarketActivityProductCategoryListFilterScreenBar.initBar(
            activity = this,
            categoryBeans = currentThreeCategoryTreeBeans,
            productType = ProductCommonFilterBarView.ProductType.CATEGORY,
            block = { sort, price, filterCodeBean, categoryBean ->
                // 排序筛选回调
                if (categoryBean != null) {
                    currentThreeCategoryBean = categoryBean
                    currentCategoryBean = categoryBean
                }
                currentFilterCodeBean = filterCodeBean
                currentPrice = price
                currentSort = sort

                categoryCurrentCode = if (currentCategoryBean?.categoryCode == "-1") {
                    currentCategoryBean?.parentCode
                } else {
                    currentCategoryBean?.categoryCode
                }
                mPageNum = 1
                requestProduct(false)
            })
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
            requestProduct(false)
        }
    }

    private fun initFailed() {
        binding.libMarketActivityProductCategoryListFaile.setRefreshShow(true)

        binding.libMarketActivityProductCategoryListFaile.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.smartRefresh.autoRefresh()
                binding.libMarketActivityProductCategoryListShoppingCart.refreshData()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if (productAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libMarketActivityProductCategoryListFaile.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libMarketActivityProductCategoryListFaile.setFailedType(FailedView.V2_NO_DATA)
                }

                binding.libMarketActivityProductCategoryListRecyclerView.visibility = View.GONE
            } else {
                binding.libMarketActivityProductCategoryListFaile.setFailedType(FailedView.FAILED_NORMAL)

                binding.libMarketActivityProductCategoryListRecyclerView.visibility = View.VISIBLE
            }
        } else {
            if (productAdapter.itemCount == 0) {
                binding.libMarketActivityProductCategoryListFaile.setFailedType(FailedView.V2_NET_FAIL)

                binding.libMarketActivityProductCategoryListRecyclerView.visibility = View.GONE
            }
            toast("网络不可用，请稍后再试")
        }
    }
}
