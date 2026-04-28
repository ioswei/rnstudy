package com.sisyphe.market.activity

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.PopupWindow
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.MarketHomeViewModel
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.market.request.AppLabelTagRequest
import com.sisyphe.gaea.pojo.market.request.MarketProductRequest
import com.sisyphe.gaea.pojo.market.response.AppLabelTagResponse
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.adapter.ProductCategoryListAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityProductListBinding

import com.sisyphe.framework.networkAvailable
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.zhy.view.flowlayout.FlowLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlin.properties.Delegates

@Route(path = Router.ActivityScope.productList, name = "独家定制、精品畅销、新书上架、角落好书")
@AndroidEntryPoint
class ProductListActivity : AppCompatActivity() {

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    /**
     * 3: 新品上架; 5: 精品畅销; 6 角落好书; 7 独家定制
     */
    @Autowired(name = CommonConstant.BundleKey.PRODUCT_CURRENT_CODE)
    @JvmField
    var productCode: Int = 0

    @Autowired(name = CommonConstant.BundleKey.PRODUCT_CURRENT_NAME)
    lateinit var topLevelCategoryName: String

    @Inject
    lateinit var productAdapter: ProductCategoryListAdapter

    private val marketViewModel: MarketViewModel by viewModels()

    private val marketHomeViewModel: MarketHomeViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private lateinit var binding: LibMarketActivityProductListBinding

    private var pageNum: Int by Delegates.observable(1) { _, old, new ->
        if (old != new) {
            marketProductRequest.pageNum = new
        }
    }

    private var popupWindow: PopupWindow? = null

    /**
     * 请求商品数据实体
     */
    private val marketProductRequest =
        MarketProductRequest(type = productCode, pageNum = pageNum, pageSize = 10)

    /**
     * 排序变量
     */
    private var sortType: SortType by Delegates.observable(SortType.Default) { _, old, new ->
        if (old != new) {
            when (new) {
                SortType.Default -> {
                    marketProductRequest.orderDirection = null
                    marketProductRequest.orderField = arrayListOf()

                    binding.libMarketActivityProductListRbtnNormal.setTextColor(Color.parseColor("#D7A462"))
                    binding.libMarketActivityProductListTvPrice.setTextColor(Color.parseColor("#7A7A7A"))
                    binding.libMarketActivityProductListRbtnSales.setTextColor(Color.parseColor("#7A7A7A"))

                    val priceDrawableNormal = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_market_ic_arrow_double_normal,
                        null
                    )
                    priceDrawableNormal?.setBounds(
                        0,
                        0,
                        priceDrawableNormal.minimumWidth,
                        priceDrawableNormal.minimumHeight
                    )
                    binding.libMarketActivityProductListTvPrice.setCompoundDrawables(
                        null,
                        null,
                        priceDrawableNormal,
                        null
                    )
                }

                SortType.PriceAsc -> {
                    marketProductRequest.orderField = arrayListOf(SortEntity.PRICE.desc)
                    marketProductRequest.orderDirection = SortDirection.ASC.desc

                    binding.libMarketActivityProductListRbtnNormal.setTextColor(Color.parseColor("#7A7A7A"))
                    binding.libMarketActivityProductListTvPrice.setTextColor(Color.parseColor("#D7A462"))
                    binding.libMarketActivityProductListRbtnSales.setTextColor(Color.parseColor("#7A7A7A"))

                    val priceDrawableNormal = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_market_ic_arrow_double_up,
                        null
                    )
                    priceDrawableNormal?.setBounds(
                        0,
                        0,
                        priceDrawableNormal.minimumWidth,
                        priceDrawableNormal.minimumHeight
                    )
                    binding.libMarketActivityProductListTvPrice.setCompoundDrawables(
                        null,
                        null,
                        priceDrawableNormal,
                        null
                    )
                }

                SortType.PriceDesc -> {
                    marketProductRequest.orderField = arrayListOf(SortEntity.PRICE.desc)
                    marketProductRequest.orderDirection = SortDirection.DESC.desc

                    binding.libMarketActivityProductListRbtnNormal.setTextColor(Color.parseColor("#7A7A7A"))
                    binding.libMarketActivityProductListTvPrice.setTextColor(Color.parseColor("#D7A462"))
                    binding.libMarketActivityProductListRbtnSales.setTextColor(Color.parseColor("#7A7A7A"))

                    val priceDrawableNormal = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_market_ic_arrow_double_down,
                        null
                    )
                    priceDrawableNormal?.setBounds(
                        0,
                        0,
                        priceDrawableNormal.minimumWidth,
                        priceDrawableNormal.minimumHeight
                    )
                    binding.libMarketActivityProductListTvPrice.setCompoundDrawables(
                        null,
                        null,
                        priceDrawableNormal,
                        null
                    )
                }

                SortType.SalesVolume -> {
                    marketProductRequest.orderField = arrayListOf(SortEntity.SOLD_VOLUME.desc)
                    marketProductRequest.orderDirection = SortDirection.DESC.desc

                    binding.libMarketActivityProductListRbtnNormal.setTextColor(Color.parseColor("#7A7A7A"))
                    binding.libMarketActivityProductListTvPrice.setTextColor(Color.parseColor("#7A7A7A"))
                    binding.libMarketActivityProductListRbtnSales.setTextColor(Color.parseColor("#D7A462"))

                    val priceDrawableNormal = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_market_ic_arrow_double_normal,
                        null
                    )
                    priceDrawableNormal?.setBounds(
                        0,
                        0,
                        priceDrawableNormal.minimumWidth,
                        priceDrawableNormal.minimumHeight
                    )
                    binding.libMarketActivityProductListTvPrice.setCompoundDrawables(
                        null,
                        null,
                        priceDrawableNormal,
                        null
                    )
                }
            }
        }
    }

    /**
     * 分类变量
     */
    private var categoryType: String by Delegates.observable("") { _, old, new ->
        if (old != new) {
            if ("" == new) {
                marketProductRequest.tagList = null
                marketProductRequest.frontCategoryCode = null
            } else {
                if (7 == productCode) {
                    marketProductRequest.tagList = arrayListOf(new)
                    marketProductRequest.frontCategoryCode = null
                } else {
                    marketProductRequest.tagList = null
                    marketProductRequest.frontCategoryCode = new
                }
            }

            pageNum = 1
            requestProductList(requestType = RequestType.Refresh)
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
        binding = LibMarketActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            statusBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            navigationBarColor(Color.TRANSPARENT)
        }

        ARouter.getInstance().inject(this)

        marketProductRequest.type = productCode

        productAdapter.productCode = productCode
        binding.libMarketActivityProductListTitle.text = topLevelCategoryName

        with(binding.libMarketActivityProductListRecyclerView) {
            layoutManager = LinearLayoutManager(this@ProductListActivity)
            adapter = productAdapter
            productAdapter.sourceName = "运营推荐商品列表页"
        }

        productAdapter.setOnAddCartClickListener(object :
            ProductCategoryListAdapter.ItemClickListener {
            override fun onAddCart(spuType: Int, spuCode: String, goodsEntity: GoodsEntity?) {
//                skuBottomSheetGlue.glue(
//                    dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                    spuCode = spuCode,
//                    sourceName = "运营推荐商品列表页",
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

        binding.libMarketActivityProductListNavBack.setOnClickListener { onBackPressed() }

        binding.smartRefresh.setOnRefreshListener {
            pageNum = 1
            requestProductList(requestType = RequestType.Refresh)
            binding.libMarketActivityProductListShoppingCart.refreshData()
        }
        binding.smartRefresh.setOnLoadMoreListener {
            requestProductList(requestType = RequestType.LoadMore)
        }

        /* 点击默认排序 */
        binding.libMarketActivityProductListRbtnNormal.setOnClickListener {
            if (SortType.Default != sortType) {
                sortType = SortType.Default

                pageNum = 1
                requestProductList(requestType = RequestType.Refresh)
            }
        }
        /* 点击价格排序 */
        binding.libMarketActivityProductListTvPriceBar.setOnClickListener {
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
        binding.libMarketActivityProductListRbtnSales.setOnClickListener {
            if (SortType.SalesVolume != sortType) {
                sortType = SortType.SalesVolume

                pageNum = 1
                requestProductList(requestType = RequestType.Refresh)
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        doRequest()
    }

    private fun doRequest() {
        when (productCode) {
            3 -> {
                /* 请求新品上架分类 */
                requestProductCategoryList(type = 1)
            }

            5 -> {
                /* 请求精品畅销分类 */
                requestProductCategoryList(type = 5)
            }

            6 -> {
                /* 请求角落好书分类 */
                requestProductCategoryList(type = 4)
            }

            7 -> {
                /* 请求独家定制分类 */
                requestProductCategoryList(type = 0)
            }
        }

        requestProductList(requestType = RequestType.Refresh)
    }

    /**
     * 请求商品分类
     */
    private fun requestProductCategoryList(type: Int) {
        marketViewModel.getAppLabelTag(AppLabelTagRequest(type = type)).observe(this) {
            val tagEntityList = it.response?.data ?: arrayListOf()

            handleProductCategory(tagEntityList = tagEntityList)
        }
    }

    /**
     * 处理分类展示逻辑
     */
    private fun handleProductCategory(tagEntityList: ArrayList<AppLabelTagResponse.TagEntity>) {
        val newTagEntityList = tagEntityList.apply {
            add(
                0,
                AppLabelTagResponse.TagEntity(
                    tagType = 0,
                    code = "",
                    name = "全部",
                    _isChecked = true
                )
            )
        }
        binding.libMarketActivityProductListCategoryViewRadioGroup.removeAllViews()

        newTagEntityList.forEachIndexed { index, tagEntity ->
            binding.libMarketActivityProductListCategoryViewRadioGroup.addView(
                RadioButton(this).apply {
                    /* 每个RadioButton必须设置一个唯一的ID 否则会出现RadioButton间无法互斥取消选中 */
                    id = tagEntity.hashCode()
                    layoutParams =
                        RadioGroup.LayoutParams(RadioGroup.LayoutParams.WRAP_CONTENT, 30f.roundPx())
                            .apply {
                                if (index == newTagEntityList.size - 1) {
                                    setMargins(6f.roundPx(), 0, 85f.roundPx(), 0)
                                } else {
                                    setMargins(6f.roundPx(), 0, 6f.roundPx(), 0)
                                }
                            }
                    text = tagEntity.name
                    isChecked = if (tagEntity._isChecked) {
                        setTextColor(Color.parseColor("#046626"))
                        true
                    } else {
                        setTextColor(Color.parseColor("#7A7A7A"))
                        false
                    }
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                    setBackgroundResource(R.drawable.lib_market_product_category_bg)
                    buttonDrawable = ColorDrawable(Color.TRANSPARENT)
                    setPadding(12f.roundPx(), 0, 12f.roundPx(), 0)
                    setOnCheckedChangeListener { buttonView, isChecked ->
                        buttonView.isChecked = isChecked
                        if (isChecked) {
                            newTagEntityList.filter { it._isChecked }
                                .forEach { it._isChecked = false }
                            tagEntity._isChecked = true
                            calculateView(view = buttonView)
                            buttonView.setTextColor(Color.parseColor("#046626"))
                            categoryType = tagEntity.code
                        } else {
                            buttonView.setTextColor(Color.parseColor("#7A7A7A"))
                        }
                    }
                }
            )
        }

        binding.libMarketActivityProductListCategoryViewOpenView.setRepeatClickListener {
            if (!isPopupWindowOpen) {
                isPopupWindowOpen = true

                popupWindow = PopupWindow(FlowLayout(this@ProductListActivity).apply {
                    setBackgroundResource(R.drawable.lib_market_ic_product_category_popup_window_bg)
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setPadding(10f.roundPx(), 8f.roundPx(), 10f.roundPx(), 16f.roundPx())
                    }
                    removeAllViews()
                    newTagEntityList.forEachIndexed { index, tagEntity ->
                        addView(TextView(this@ProductListActivity).apply {
                            id = tagEntity.hashCode()
                            layoutParams = RadioGroup.LayoutParams(
                                RadioGroup.LayoutParams.WRAP_CONTENT,
                                24f.roundPx()
                            ).apply {
                                setMargins(6f.roundPx(), 8f.roundPx(), 6f.roundPx(), 8f.roundPx())
                            }
                            text = tagEntity.name
                            gravity = Gravity.CENTER
                            if (tagEntity._isChecked) {
                                setTextColor(Color.parseColor("#046626"))
                                setBackgroundResource(R.drawable.lib_market_product_category_bg_checked)
                            } else {
                                setTextColor(Color.parseColor("#7A7A7A"))
                                setBackgroundResource(R.drawable.lib_market_product_category_bg_unchecked)
                            }
                            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)

                            setPadding(12f.roundPx(), 0, 12f.roundPx(), 0)

                            setRepeatClickListener {
                                newTagEntityList.filter { it._isChecked }
                                    .forEach { it._isChecked = false }
                                tagEntity._isChecked = true
                                popupWindow?.dismiss()
                                popupWindow = null

                                findRadioButton(index)

                                isPopupWindowOpen = false
                            }
                        })
                    }
                }, screenWidth, (screenHeight * .4f).roundToInt())
                popupWindow?.apply {
                    setOnDismissListener {
                        isPopupWindowOpen = false

                        binding.libMarketActivityProductListCategoryViewContainer.visibility =
                            View.VISIBLE
                        binding.libMarketActivityProductListCategoryViewOpenViewText.text = "展开"
                        binding.libMarketActivityProductListCategoryViewOpenViewIndicator.setImageResource(
                            R.drawable.lib_framework_more_open_green
                        )
                    }
                    isOutsideTouchable = true
                    showAsDropDown(binding.libMarketActivityProductListCategoryViewOpenViewText)
                }

                binding.libMarketActivityProductListCategoryViewContainer.visibility =
                    View.INVISIBLE
                binding.libMarketActivityProductListCategoryViewOpenViewText.text = "收起"
                binding.libMarketActivityProductListCategoryViewOpenViewIndicator.setImageResource(R.drawable.lib_framework_more_close_green)
            } else {
                isPopupWindowOpen = false

                popupWindow?.dismiss()
                popupWindow = null

                binding.libMarketActivityProductListCategoryViewContainer.visibility = View.VISIBLE
                binding.libMarketActivityProductListCategoryViewOpenViewText.text = "展开"
                binding.libMarketActivityProductListCategoryViewOpenViewIndicator.setImageResource(R.drawable.lib_framework_more_open_green)
            }
        }
    }

    private var isPopupWindowOpen = false

    private fun findRadioButton(index: Int) {
        val view =
            binding.libMarketActivityProductListCategoryViewRadioGroup.getChildAt(index) as RadioButton
        view.isChecked = true
        calculateView(view)
    }

    private fun calculateView(view: View) {
        lifecycleScope.launch {
            val positionArr = intArrayOf(0, 0)
            view.getLocationInWindow(positionArr)

            val offset = (screenWidth - view.width) / 2 - positionArr[0]
            binding.libMarketActivityProductListCategoryViewContainer.smoothScrollBy(-offset, 0)
        }
    }

    /**
     * 请求商品列表
     */
    private fun requestProductList(requestType: RequestType) {
        marketHomeViewModel.marketProducts(marketProductRequest).observe(this) { response ->
            binding.smartRefresh.finishRefresh()
            binding.smartRefresh.finishLoadMore()

            val pageInfoEntity = response.cacheResponse?.data
            val goodsEntityList = pageInfoEntity?.records ?: arrayListOf()

            when (requestType) {
                RequestType.Refresh -> {
                    productAdapter.setData(goodsEntityList)
                }

                RequestType.LoadMore -> {
                    productAdapter.addData(goodsEntityList)
                }
            }

            if (null != response.errorResponse) {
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

    override fun onResume() {
        super.onResume()
        binding.libMarketActivityProductListShoppingCart.refreshData()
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
                binding.libMarketActivityProductListFail.setFailedType(FailedView.V2_FAILED_FAIL)

                binding.libMarketActivityProductListRecyclerView.visibility = View.GONE
            } else {
                binding.libMarketActivityProductListFail.setFailedType(FailedView.FAILED_NORMAL)

                binding.libMarketActivityProductListRecyclerView.visibility = View.VISIBLE
            }
        } else {
            binding.libMarketActivityProductListFail.setFailedType(FailedView.V2_NET_FAIL)

            binding.libMarketActivityProductListRecyclerView.visibility = View.GONE
            toast("网络不可用，请稍后再试")
        }
    }

}