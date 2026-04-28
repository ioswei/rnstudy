package com.sisyphe.market.activity

import android.graphics.Color
import androidx.activity.viewModels
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.response.PageEntity
import com.gaea.viewModel.ChildrenHallViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.gyf.immersionbar.ImmersionBar
import com.sisyphe.framework.BaseBindingActivity
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.market.request.ChildrenCategoryThemeProductRequest
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.adapter.MarketChildrenCategoryProductListAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityChildrenFloorGoodsListBinding

import com.sisyphe.framework.networkAvailable
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Route(path = Router.ActivityScope.childrenGoodsListActivity, name = "少儿馆首页精选系列商品列表页")
@AndroidEntryPoint
class ChildrenGoodsListActivity : BaseBindingActivity<LibMarketActivityChildrenFloorGoodsListBinding>() {

    private val childrenHallViewModel: ChildrenHallViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()


    //年龄CODE
    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_AGE_CODE)
    @JvmField
    var ageTagCode: String? = ""

    //主题分类无法确认的分类code，主要用于非分类列表进入，无法确定分类级数
    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_COMMON_CODE)
    @JvmField
    var commonCode: String? = ""

    @Deprecated("未被使用")
    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_COMMON_NAME)
    @JvmField
    var cateName: String? = ""

    //自定义标题
    @Autowired(name = CommonConstant.BundleKey.CHILDREN_CATEGORY_PRODUCT_LIST_CUSTOM_TITLE)
    @JvmField
    var customTitle: String? = ""

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    @Inject
    lateinit var mAdapter: MarketChildrenCategoryProductListAdapter

    //当前选中的主题分类或者标签Code
    private var currentTopicTagCode = ""

    //分页下标
    private var pageIndex = 1

    //排序类型
    private var sortType = OrderField.TYPE_DEFAULT

    //升序降序（默认降序：DESC）
    private var directionType = OrderDirection.TYPE_DEF


    override fun onResume() {
        super.onResume()
        mViewBinding.libMarketActivityChildrenThemeProductListShoppingCart.refreshData()
    }

    override fun initView() {
        ARouter.getInstance().inject(this)
        ImmersionBar.with(this)
            .statusBarView(mViewBinding.libMarketActivityChildrenThemeProductListStatus)
            .statusBarDarkFont(true)
            .autoNavigationBarDarkModeEnable(true)
            .init()


        mViewBinding.libMarketActivityChildrenThemeProductListBack.setRepeatClickListener {
            finish()
        }
        mViewBinding.libMarketActivityChildrenThemeProductListTitle.text = customTitle

        mViewBinding.libMarketActivityChildrenThemeProductListRecyclerView.apply {
            val mLayoutManager = LinearLayoutManager(this@ChildrenGoodsListActivity)
            this.layoutManager = mLayoutManager
            this.adapter = mAdapter.apply {
                itemClickListener = { goodsEntity ->
//                    skuBottomSheetGlue.glue(
//                        dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                        spuCode = goodsEntity.spuCode,
//                        sourceName = "主题商品列表页",
//                        fm = supportFragmentManager
//                    ) {
//                        setProductViewModel(productViewModel)
//                        setShoppingCartViewModel(shoppingCartViewModel)
//                        setOnAddShoppingCartListener { aBoolean, count ->
//                            if (aBoolean) {
//                                toast("已加入购物车")
//                            } else {
//                                toast("加入购物车失败")
//                            }
//                        }
//                    }
                    GaugeSelectorDialog().open(
                        supportFragmentManager,
                        spuCode = goodsEntity.spuCode,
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
            }
        }
        mViewBinding.libMarketActivityChildrenThemeProductListSortCount.setRepeatClickListener {
            sortType = OrderField.TYPE_COUNT
            directionType = OrderDirection.TYPE_DEF
            dealSort2Price(directionType)
            mViewBinding.libMarketActivityChildrenThemeProductListSortCount.isSelected = true
            mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.autoRefresh()
        }
        mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.setRepeatClickListener {
            sortType = OrderField.TYPE_PRICE

            directionType = when (directionType) {
                OrderDirection.TYPE_DEF -> {
                    OrderDirection.TYPE_ASC
                }

                OrderDirection.TYPE_ASC -> {
                    OrderDirection.TYPE_DESC
                }

                else -> {
                    OrderDirection.TYPE_ASC
                }
            }
            dealSort2Price(directionType)
            mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListSortCount.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.isSelected = true
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.autoRefresh()
        }
        mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.setRepeatClickListener {
            sortType = OrderField.TYPE_DEFAULT
            directionType = OrderDirection.TYPE_DEF
            dealSort2Price(directionType)
            mViewBinding.libMarketActivityChildrenThemeProductListSortCount.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.isSelected = false
            mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.isSelected = true
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.autoRefresh()
        }
        mViewBinding.libMarketActivityChildrenThemeProductListSortDefault.isSelected = true
        mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.apply {
            setOnRefreshListener { loadList(true) }
            setOnLoadMoreListener { loadList() }
        }
    }

    /**
     * 价格升降排序
     */
    private fun dealSort2Price(direction: OrderDirection) {
        val drawable = when (direction) {
            OrderDirection.TYPE_DEF -> {
                //排序（默认）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_market_ic_arrow_double_normal,
                    null
                )
            }

            OrderDirection.TYPE_ASC -> {
                //排序（升序）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_market_ic_arrow_double_up,
                    null
                )
            }

            else -> {
                //排序（降序）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_market_ic_arrow_double_down,
                    null
                )

            }
        }
        drawable?.setBounds(
            0,
            0,
            drawable.minimumWidth,
            drawable.minimumHeight
        )
        mViewBinding.libMarketActivityChildrenThemeProductListSortPrice.setCompoundDrawables(
            null,
            null,
            drawable,
            null
        )
    }

    override fun loadData() {
        currentTopicTagCode = commonCode ?: ""
        loadList(isRefresh = false)
    }


    /**
     * 获取商品列表
     */
    private fun loadList(isRefresh: Boolean = false) {
        if (isRefresh) {
            pageIndex = 1
        }
        //获取分类信息
        childrenHallViewModel.getChildrenCategoryThemeProduct(
            ChildrenCategoryThemeProductRequest(
                ageTagCode = ageTagCode ?: "",
                childTopicTagCode = currentTopicTagCode,
                orderDirection = directionType.sortPriceType,
                orderField = mutableListOf(sortType.sortype),
                pageNum = pageIndex
            )
        ).observe(this) {
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.apply {
                finishLoadMore()
                finishRefresh()
            }
            it.cacheResponse?.data?.let { data ->
                //执行商品列表数据加载
                getDataSuccess(data)
            } ?: it.errorResponse?.let {
                onFailed(FailedView.V2_NO_DATA)
            }
        }
    }

    private fun getDataSuccess(data: PageEntity<GoodsEntity>) {
        mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.apply {
            if (!data.hasNextPage) {
                setEnableLoadMore(false)
            } else {
                setEnableLoadMore(true)
            }
        }
        if (pageIndex == 1) {
            mAdapter.insertData(data.records)
            onFailed(FailedView.FAILED_NORMAL)
            mViewBinding.libMarketActivityChildrenThemeProductListRecyclerView.post {
                mViewBinding.libMarketActivityChildrenThemeProductListRecyclerView.scrollToPosition(
                    0
                )
            }
        } else {
            mAdapter.addData(data.records)
        }
        if (data.hasNextPage) {
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.setEnableLoadMore(true)
        } else {
            mViewBinding.libMarketActivityChildrenThemeProductListRefreshView.setEnableLoadMore(
                false
            )
        }
        pageIndex++
    }


    private fun onFailed(failType: Int) {
        mViewBinding.libMarketActivityChildrenThemeProductListFail.setViewBackGround(
            Color.parseColor(
                "#FFFFFF"
            )
        )
        if (this.networkAvailable()) {
            /*有网络*/
            if (mViewBinding.libMarketActivityChildrenThemeProductListRecyclerView.adapter?.itemCount == 0) {
                when (failType) {
                    FailedView.V2_FAILED_FAIL -> {
                        mViewBinding.libMarketActivityChildrenThemeProductListFail.setFailedType(
                            FailedView.V2_FAILED_FAIL
                        )
                    }

                    FailedView.V2_DEFAULT_LOADING -> {
                        mViewBinding.libMarketActivityChildrenThemeProductListFail.setFailedType(
                            FailedView.V2_DEFAULT_LOADING
                        )
                    }

                    else -> {
                        mViewBinding.libMarketActivityChildrenThemeProductListFail.setFailedType(
                            FailedView.V2_NO_DATA
                        )
                    }
                }
            } else {
                mViewBinding.libMarketActivityChildrenThemeProductListFail.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if (mViewBinding.libMarketActivityChildrenThemeProductListRecyclerView.adapter?.itemCount == 0) {
                mViewBinding.libMarketActivityChildrenThemeProductListFail.setRefreshShow(true)
                mViewBinding.libMarketActivityChildrenThemeProductListFail.setOnRefreshClickListener(
                    object :
                        FailedView.OnRefreshClickListener {
                        override fun onRefresh() {
                            //这里刷新界面数据
                            loadData()
                        }
                    })
                mViewBinding.libMarketActivityChildrenThemeProductListFail.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }

    enum class OrderDirection(val sortPriceType: String, val description: String) {
        TYPE_ASC("ASC", "升序"),
        TYPE_DESC("DESC", "降序"),
        TYPE_DEF("ASC", "默认")
    }

    enum class OrderField(val sortype: String, val description: String) {
        TYPE_DEFAULT("PUBLISH_TIME", "默认"),
        TYPE_PRICE("PRICE", "价格"),
        TYPE_COUNT("SOLD_VOLUME", "销量")
    }
}