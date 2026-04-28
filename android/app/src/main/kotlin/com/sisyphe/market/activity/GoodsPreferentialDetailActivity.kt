package com.sisyphe.market.activity

import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.ListFilterView
import com.sisyphe.framework.view.SearchTitleXView
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.request.SearchPreferentialGoodsRequest
import com.sisyphe.gaea.pojo.response.GoodsActivitySubtotalResponse
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.market.activity.adapter.ProductCategoryListAdapter
import com.sisyphe.market.dialog.GoodsPreferentialDetailExplainDialog
import com.sisyphe.market.dialog.GoodsPreferentialDetailGoodsDialog
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityGoodsPreferentialDetailBinding
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Route(path = Router.ActivityScope.goodsPreferentialDetailActivity, name = "商品活动详情")
@AndroidEntryPoint
class GoodsPreferentialDetailActivity : AppCompatActivity() {

    private lateinit var binding: LibMarketActivityGoodsPreferentialDetailBinding

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    // 活动code
    @Autowired(name = CommonConstant.BundleKey.GOODS_ACTIVITY_CODE)
    @JvmField
    var goodsActivityCode: String? = null

    // 活动
    @Autowired(name = CommonConstant.BundleKey.GOODS_ACTIVITY)
    @JvmField
    var goodsActivityEntity: GoodsActivityEntity? = null

    // 活动规则code
    @Autowired(name = CommonConstant.BundleKey.GOODS_ACTIVITY_RULE_CODE)
    @JvmField
    var goodsActivityRuleCode: String? = null

    // 购物车进入类型(见：ActionStatusType.class)
    @Autowired(name = CommonConstant.BundleKey.GOODS_ACTIVITY_STATUS_TYPE)
    @JvmField
    var goodsActivityStatusType: String? = null

    // 从哪里进入
    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var comeFrom: String? = null

    // 活动赠送/换购商品skuId
    private var selectedGoodsSkuIds: MutableList<String>? = null

    private val mAdapter = ProductCategoryListAdapter(this)

    private var pageIndex = 1

    // 搜索关键字
    private var searchKeyword = ""

    // 搜索筛选 0默认 1价格升序 2价格降序 3销量
    private var filterType = 0

    private var skeleton: ViewSkeletonScreen? = null

    private var isFirstOpen = true;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)

        binding = LibMarketActivityGoodsPreferentialDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        selectedGoodsSkuIds = intent.getStringArrayListExtra(CommonConstant.BundleKey.ACTION_SKUS)

        skeleton = SkeletonUtil.show(
            binding.libMarketActivityGoodsPreferentialDetailRefreshViewTwo,
            R.layout.lib_skeleton_activity_goods_preferential_detail
        )

        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        if (!isFirstOpen) {
            getActivitySubtotal()
        }
    }

    private fun initView() {
        binding.libMarketActivityGoodsPreferentialDetailTitle.apply {
            setStateBarVisible(View.VISIBLE)
            setHintStr("搜索商品")
            setBackState(true)
            setClickBlock { i, s ->
                when (i) {
                    SearchTitleXView.CLICK_BACK -> {
                        when (s) {
                            "left" -> finish()
                            "right" -> setContentStr("", false)
                        }

                    }

                    SearchTitleXView.CLICK_SEARCH -> {
                        searchKeyword = s
                        setBackState(false)
                        getGoodsList(true)
                    }

                    SearchTitleXView.INPUT_CONTENT -> {
                        if (searchKeyword != s && s.isEmpty()) {
                            searchKeyword = s
                            setBackState(true)
                            getGoodsList(true)
                            setContentStr("", false)
                        }
                    }
                }
            }
        }

        initFilterView(false)

        mAdapter.apply {
            isShowGoodsActivity = false
            setOnAddCartClickListener(object : ProductCategoryListAdapter.ItemClickListener {
                override fun onAddCart(spuType: Int, spuCode: String, goodsEntity: GoodsEntity?) {
                    verificationActivityFailure {

                        val usageChannel =
                            if (goodsActivityEntity?.activityType == "COUPON" && goodsActivityEntity?.conditionActivityType == "EXCHANGE") {
                                "EXCHANGE"
                            } else {
                                "CART"
                            }

                        GaugeSelectorDialog().open(
                            supportFragmentManager,
                            spuCode = spuCode,
                            usageChannel = usageChannel,
                            onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                                override fun onAddShoppingCartListener(
                                    isSuccess: Boolean,
                                    count: Int
                                ) {
                                    if (isSuccess) {
                                        getActivitySubtotal()
                                        toast("已加入购物车")
                                    } else {
                                        toast("加入购物车失败")
                                    }
                                }
                            }
                        )

//                        skuBottomSheetGlue.glue(
//                            dialogEntrance = if (goodsActivityEntity?.activityType == "COUPON") {
//                                if (goodsActivityEntity?.conditionActivityType == "EXCHANGE") {
//                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE
//                                } else {
//                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART
//                                }
//                            } else {
//                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART
//                            },
//                            spuCode = spuCode,
//                            fm = supportFragmentManager,
//                            sourceName = "优惠活动商品列表页"
//                        ) {
//                            setProductViewModel(productViewModel)
//                            setShoppingCartViewModel(shoppingCartViewModel)
//                            setActivityCode(goodsActivityEntity?.activityCode ?: "")
//                            setCouponCode(goodsActivityEntity?.couponInfoCode ?: "")
//                            setGoodsEntity(goodsEntity)
//                            setOnAddShoppingCartListener { aBoolean, count ->
//                                if (aBoolean) {
//                                    getActivitySubtotal()
//                                    toast("已加入购物车")
//                                } else {
//                                    toast("加入购物车失败")
//                                }
//                            }
//                        }
                    }
                }
            })
        }

        binding.libMarketActivityGoodsPreferentialDetailRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@GoodsPreferentialDetailActivity)
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    super.getItemOffsets(outRect, view, parent, state)
                    outRect.bottom = 16.roundPx()
                }
            })
            adapter = mAdapter
            mAdapter.sourceName = "优惠活动商品列表页"
        }

        binding.libMarketActivityGoodsPreferentialDetailRefreshViewTwo.apply {
            setEnableLoadMore(false)
            setOnRefreshListener {
                getGoodsActivityDetail {
                    getGoodsList(true)
                }
            }
        }
        binding.libMarketActivityGoodsPreferentialDetailRefreshView.apply {
            setOnRefreshListener {
                verificationActivityFailure {
                    getGoodsList(true)
                    getActivitySubtotal()
                }
            }
            setOnLoadMoreListener {
                verificationActivityFailure {
                    getGoodsList()
                }
            }
            setEnableLoadMore(false)
        }

        binding.libMarketActivityGoodsPreferentialDetailDescribeTime.setRepeatClickListener {
            val dialog = GoodsPreferentialDetailExplainDialog()
            val data = Bundle()
            data.putParcelable("entity", goodsActivityEntity)
            dialog.arguments = data
            dialog.show(supportFragmentManager, "GoodsPreferentialDetailExplainDialog")
        }

        goodsActivityEntity?.let { setGoodsActivityInfo() }

        this.initFailed()
    }

    private fun initData() {
        getGoodsActivityDetail()
        getGoodsList(true)
    }

    /**
     * 初始化筛选器
     */
    private fun initFilterView(isCombo: Boolean) {
        val filterList = mutableListOf(
            ListFilterView.FilterEntity(name = "默认", isSelect = true),
            ListFilterView.FilterEntity(name = "价格", drawableStyle = 2)
        )
        if (!isCombo) {
            filterList.add(ListFilterView.FilterEntity(name = "销量"))
        }
        binding.libMarketActivityGoodsPreferentialDetailFilter.apply {
            refresh(filterList)
            // index筛选器字段顺序，由传入的字段集合觉得；isAscend 是否为升序
            setBackBlock { index, isAscend ->
                filterType = when (index) {
                    1 -> {
                        if (isAscend == true) {
                            1
                        } else {
                            2
                        }
                    }

                    2 -> 3
                    else -> 0
                }
                getGoodsList(true)
            }
        }
    }

    /**
     * 验证活动是否失效（调用活动详情接口）
     */
    private fun verificationActivityFailure(callBlock: (() -> Unit)? = null) {
        val params = mutableMapOf<String, String>()
        val activityCode = goodsActivityCode
        if (true == activityCode?.isNotEmpty()) {
            params["activityCode"] = activityCode
        }
        val couponCode = goodsActivityEntity?.couponInfoCode
        if (true == couponCode?.isNotEmpty()) {
            params["couponCode"] = couponCode
        }
        productViewModel.getActivityDetailsInfo(params).observeForever {
            it.response?.let { response ->
                // 如果返回活动为空，则认为活动失效
                if (response.data?.activityInvalid == true) {
                    setActivityInvalidView()
                    finishRefresh()
                } else {
                    callBlock?.invoke()
                }
            } ?: it.errorResponse?.let { response ->
                toast(response.errorMessage)
                this.finishRefresh()
            }
        }
    }

    /**
     * 获取活动详情
     */
    private fun getGoodsActivityDetail(callBlock: (() -> Unit)? = null) {
        val params = mutableMapOf<String, String>()
        val activityCode = goodsActivityCode
        if (true == activityCode?.isNotEmpty()) {
            params["activityCode"] = activityCode
        }
        val couponCode = goodsActivityEntity?.couponInfoCode
        if (true == couponCode?.isNotEmpty()) {
            params["couponCode"] = couponCode
        }

        productViewModel.getActivityDetailsInfo(params).observeForever {
            it.response?.let { response ->
                val conditionActivityType = goodsActivityEntity?.conditionActivityType
                goodsActivityEntity = response.data
                if (!conditionActivityType.isNullOrEmpty()) {
                    goodsActivityEntity?.conditionActivityType = conditionActivityType
                }

                // 如果返回活动为空，则认为活动失效
                if (response.data?.activityInvalid == true) {
                    setActivityInvalidView()
                } else {
                    getActivitySubtotal()
                    setGoodsActivityInfo()
                    binding.libMarketActivityGoodsPreferentialDetailRefreshViewTwo.setEnableRefresh(
                        false
                    )
                    onFailedTwo(FailedView.FAILED_NORMAL)
                    callBlock?.invoke()
                }
                goodsActivityEntity?.let {
                    setBottomButton()
                }
            } ?: it.errorResponse?.let { response ->
                if (response.errorType == ErrorType.ACTIVITY_INVALID.code) {
                    setActivityInvalidView()
                } else {
                    this.onFailedTwo(FailedView.V2_FAILED_FAIL)
                }
            }
            finishRefresh()
            skeleton?.hide()
            skeleton = null
        }
    }

    private var goodsListObserver: Observer<RemoteWrapResponse<MarketProductResponse>>? = null
    private var goodsListLiveData: MutableLiveData<RemoteWrapResponse<MarketProductResponse>>? =
        null

    /**
     * 获取商品列表
     */
    private fun getGoodsList(isFirst: Boolean = false) {
        verificationActivityFailure {
            if (isFirst) {
                pageIndex = 1
                mAdapter.addData(mutableListOf())
                binding.libMarketActivityGoodsPreferentialDetailRefreshView.setEnableLoadMore(false)
            } else {
                pageIndex += 1
            }

            val sortList = arrayListOf<String>()
            if (filterType == 1 || filterType == 2) {
                sortList.add(SortEntity.PRICE.desc)
            } else if (filterType == 3) {
                sortList.add(SortEntity.SOLD_VOLUME.desc)
            } else if (filterType == 0) {
                sortList.add(SortEntity.PUBLISH_TIME.desc)
                sortList.add(SortEntity.SOLD_OUT.desc)
            }

            val requestEntity = SearchPreferentialGoodsRequest(
                activityCode = goodsActivityCode,
                keyWord = searchKeyword,
                pageNum = pageIndex,
                orderField = sortList,
                orderDirection = if (filterType == 0 || filterType == 2 || filterType == 3) SortDirection.DESC.desc else SortDirection.ASC.desc
            )
            goodsListObserver?.let { goodsListLiveData?.removeObserver(it) }

            goodsListLiveData = productViewModel.searchPreferentialGoodsList(requestEntity)
            goodsListObserver = getGoodListObserve()

            goodsListObserver?.let { goodsListLiveData?.observe(this, it) }
        }
    }

    private fun getGoodListObserve(): Observer<RemoteWrapResponse<MarketProductResponse>> {
        return Observer<RemoteWrapResponse<MarketProductResponse>> {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    initFilterView(response.data.records.firstOrNull()?.isCombo == true)
                    mAdapter.setData(response.data.records)
                    binding.libMarketActivityGoodsPreferentialDetailRecyclerView.scrollToPosition(0)
                } else {
                    mAdapter.addData(response.data.records)
                }
                binding.libMarketActivityGoodsPreferentialDetailRefreshView.setEnableLoadMore(
                    response.data.hasNextPage
                )
                this.onFailedOne(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { response ->
                if (response.errorType == ErrorType.ACTIVITY_INVALID.code) {
                    setActivityInvalidView()
                } else {
                    onFailedOne(FailedView.V2_FAILED_FAIL)
                    toast(response.errorMessage)
                }
            }
            finishRefresh()
        }
    }

    /**
     * 获取活动小计
     */
    private fun getActivitySubtotal() {
        if (isShowToExchange()) return
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
        if (token.isNotEmpty()) {
            //已登录，获取用户信息
            productViewModel.getActivitySubtotal(goodsActivityCode ?: "").observe(this) {
                it.response?.let { response ->
                    if (goodsActivityEntity?.activityInvalid == true) {
                        setActivitySubtotal()
                    } else {
                        setActivitySubtotal(response.data)
                        if (isFirstOpen) {
                            setShowGiftDialog()
                        }
                    }
                } ?: it.errorResponse?.let { response ->
                    toast(response.errorMessage)
                }
                isFirstOpen = false
            }
        }
    }

    /**
     * 设置活动详情信息
     */
    private fun setGoodsActivityInfo() {
        mAdapter.setIsShowToExchange(isShowToExchange())
        binding.libMarketActivityGoodsPreferentialDetailBuy.apply {
            visibility = if (isShowToExchange()) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
        binding.libMarketActivityGoodsPreferentialDetailDescribeType.text =
            goodsActivityEntity?.activityCategoryName
        binding.libMarketActivityGoodsPreferentialDetailDescribeName.text =
            if (goodsActivityEntity?.activityType == "COUPON") {
                "以下商品可使用${goodsActivityEntity?.visibleName}的优惠券"
            } else {
                "以下商品可享受优惠：${goodsActivityEntity?.visibleName}"
            }
        val preferentialTime =
            "${if (goodsActivityEntity?.activityType == "COUPON") "有效期" else "活动时间"}：${
                goodsActivityEntity?.startDate?.replace(
                    "-",
                    "."
                )
            }至${goodsActivityEntity?.endDate?.replace("-", ".")}"

        binding.libMarketActivityGoodsPreferentialDetailDescribeTime.text = preferentialTime
        if (goodsActivityEntity?.visibleDescription.isNullOrEmpty() && goodsActivityEntity?.visibleDescription.isNullOrEmpty()) {
            binding.libMarketActivityGoodsPreferentialDetailDescribeTime.apply {
                setDrawableRes(
                    leftDrawableRes = R.drawable.lib_market_ic_time,
                    drawablePadding = 4f
                )
                isEnabled = false
            }
        } else {
            binding.libMarketActivityGoodsPreferentialDetailDescribeTime.apply {
                setDrawableRes(
                    leftDrawableRes = R.drawable.lib_market_ic_time,
                    rightDrawableRes = R.drawable.lib_framework_ic_go_yellow,
                    drawablePadding = 4f
                )
                isEnabled = true
            }
        }
    }

    /**
     * 是否是我的优惠券列表进入，且需要显示“去兑换”
     */
    private fun isShowToExchange(): Boolean {
        return (comeFrom == Router.ActivityScope.couponListActivity
                && goodsActivityEntity?.activityType == "COUPON"
                && goodsActivityEntity?.conditionActivityType == "EXCHANGE")
    }


    /**
     * 处理显示换购、满赠商品
     */
    private fun setShowGiftDialog() {
        // 如果从购物车换购、满赠活动进入的, 活动规格code和赠送数量限制不为空
        if (
            ((goodsActivityStatusType == "SELECTABLE_SWAP_DO"
                    || goodsActivityStatusType == "SELECTABLE_SWAP_AGAIN"
                    || goodsActivityStatusType == "SELECTABLE_GIFT")
                    && goodsActivityRuleCode != null
                    && goodsActivityEntity?.conditionActivityType == "EXCHANGE_PURCHASE")
            || goodsActivityEntity?.conditionActivityType == "REACH_GIFT"
            || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT"
        ) {
            // 设置从购物车带过来的数据
            goodsActivityEntity?.apply {
                activityRuleCode = goodsActivityRuleCode ?: ""
            }
            lifecycleScope.launch(Dispatchers.IO) {
                delay(800)
                withContext(Dispatchers.Main) {
                    showGiftDialog(binding.libMarketActivityGoodsPreferentialDetailBuyChange.text.toString() == "查看赠品")
                }
            }
        }
    }

    /**
     * 设置底部按钮
     *
     * @param isInvalid 是否失效
     * @param subtotalData 小计数据
     */
    private fun setBottomButton(
        isInvalid: Boolean? = false,
        subtotalData: GoodsActivitySubtotalResponse.Data? = null
    ) {
        if (isInvalid == true) {
            binding.libMarketActivityGoodsPreferentialDetailBuyChange.apply {
                setBackgroundResource(R.drawable.lib_market_shape_yellow_gray_bg)
                isEnabled = false
            }
            binding.libMarketActivityGoodsPreferentialDetailBuyCart.apply {
                setBackgroundResource(R.drawable.lib_market_shape_green_bg_three)
            }
        } else {
            if (goodsActivityEntity?.activityType == "CONDITION" &&
                (goodsActivityEntity?.conditionActivityType == "EXCHANGE_PURCHASE"
                        || goodsActivityEntity?.conditionActivityType == "REACH_GIFT"
                        || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT")
            ) {
                val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
                binding.libMarketActivityGoodsPreferentialDetailBuyChange.apply {
                    visibility = View.VISIBLE
                    text = when (goodsActivityEntity?.conditionActivityType) {
                        "EXCHANGE_PURCHASE" -> {
                            "换购商品"
                        }

                        "REACH_GIFT", "EACH_REACH_GIFT" -> {
                            if (subtotalData?.activityJoinStatus == "USABLE" && token.isNotEmpty()) {
                                /*满足活动*/
                                if (subtotalData.giftStatus == 1) {
                                    "更换赠品"
                                } else {
                                    "领取赠品"
                                }
                            } else {
                                "查看赠品"
                            }
                        }

                        else -> ""
                    }

                }
                binding.libMarketActivityGoodsPreferentialDetailBuyCart.apply {
                    setBackgroundResource(R.drawable.lib_market_shape_green_bg)
                }
            } else {
                binding.libMarketActivityGoodsPreferentialDetailBuyChange.visibility = View.GONE
            }
        }
        binding.libMarketActivityGoodsPreferentialDetailBuyChange.setRepeatClickListener {
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
            if (token.isNotEmpty()) {
                //已登录，获取用户信息
                // 从购物车进入当前页面
                showGiftDialog(binding.libMarketActivityGoodsPreferentialDetailBuyChange.text.toString() == "查看赠品")
            } else {
                LoginJumpUtils.oneKeyLogin(this@GoodsPreferentialDetailActivity)
            }
        }
        binding.libMarketActivityGoodsPreferentialDetailBuyCart.setRepeatClickListener {
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
            if (token.isNotEmpty()) {
                //已登录，获取用户信息
                // 从购物车进入当前页面
                if (comeFrom == Router.FragmentScope.shoppingCartFragment) {
                    onBackPressed()
                } else {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.shoppingCart)
                        .navigation()
                }
            } else {
                LoginJumpUtils.oneKeyLogin(this)
            }
        }
    }

    /**
     * 设置活动失效界面样式
     */
    private fun setActivityInvalidView() {
        binding.libMarketActivityGoodsPreferentialDetailDescribeType.setBackgroundResource(R.drawable.lib_market_shape_gray_bg_three)
        binding.libMarketActivityGoodsPreferentialDetailDescribeName.setTextColor(Color.parseColor("#4D000000"))
        binding.libMarketActivityGoodsPreferentialDetailDescribeTime.setTextColor(Color.parseColor("#99DFA450"))

        setBottomButton(isInvalid = true)

        setActivitySubtotal()

        this.onFailedTwo(FailedView.FAILED_NORMAL, ErrorType.ACTIVITY_INVALID.code)
        mAdapter.setData()
        binding.libMarketActivityGoodsPreferentialDetailEmptyView.setFailedDataTips("活动已结束，先看看其他的吧")
        onFailedOne(FailedView.V2_NO_DATA)
    }


    /**
     * 显示换购、满赠弹框
     */
    private fun showGiftDialog(isOnlyLook: Boolean) {
        if (supportFragmentManager.isStateSaved) return
        GoodsPreferentialDetailGoodsDialog { error, skuIds ->
            // 活动失效
            error?.let {
                if (it["errorCode"] == ErrorType.ACTIVITY_INVALID) {
                    setActivityInvalidView()
                }
            }
            // 换购、满赠弹窗 选中并加入购物车的商品
            skuIds?.let {
                selectedGoodsSkuIds?.apply {
                    clear()
                    addAll(it)
                }
            }
            getActivitySubtotal()
        }.apply {
            arguments = Bundle().apply {
                putParcelable("entity", goodsActivityEntity)
                putBoolean("onlyLook", isOnlyLook)
                putStringArrayList("selectedGoodsSkuIds", selectedGoodsSkuIds?.convert())
                putString(CommonConstant.BundleKey.SOURCE_FROM, comeFrom)
            }
        }.show(supportFragmentManager, GoodsPreferentialDetailGoodsDialog::class.simpleName)
    }

    /**
     * 设置活动详情小计
     */
    private fun setActivitySubtotal(data: GoodsActivitySubtotalResponse.Data? = null) {
        // 失效
        val mData = if (goodsActivityEntity?.activityInvalid == true) {
            null
        } else {
            data
        }
        val quantity = "小计(${mData?.currentActivityGroupGoodsChoseAmount ?: "0"}件):"
        binding.libMarketActivityGoodsPreferentialDetailBuyNum.text = quantity
        val amount = BigDecimalUtils.round(mData?.afterDiscountPrice ?: "0", 2)
        binding.libMarketActivityGoodsPreferentialDetailBuyMoney.text = amount
        setBottomButton(subtotalData = mData)
        // 底部提示文案
        val buyDescribe = when (goodsActivityEntity?.activityType) {
            "CONDITION" -> {
                when (mData?.activityJoinStatus) {
                    "SELECTABLE" -> {
                        if ((mData.afterDiscountPrice ?: "0").toDouble() <= 0) {
                            "快去选购商品参加活动吧"
                        } else {
                            when (mData.deficiencyType) {
                                1 -> {
                                    "再买¥${
                                        BigDecimalUtils.round(mData.insufficientPrice ?: "0", 2)
                                    }元，${
                                        if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT" || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") {
                                            "可领取赠品"
                                        } else {
                                            "可享受满减优惠"
                                        }
                                    }"
                                }

                                2 -> {
                                    "再买${
                                        (mData.insufficientAmount ?: "0").toDouble().toInt()
                                    }件，${
                                        if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT" || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") {
                                            "可领取赠品"
                                        } else {
                                            "可享受满减优惠"
                                        }
                                    }"
                                }

                                3 -> {
                                    "再买${
                                        (mData.insufficientCategory ?: "0").toDouble().toInt()
                                    }种，${
                                        if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT" || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") {
                                            "可领取赠品"
                                        } else {
                                            "可享受满减优惠"
                                        }
                                    }"
                                }

                                else -> {
                                    "快去选购商品参加活动吧"
                                }
                            }
                        }
                    }

                    "USABLE" -> {
                        if (mData.deficiencyType == 1 && (mData.insufficientPrice
                                ?: "0").toDouble() > 0
                        ) {
                            "${
                                if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT" || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") {
                                    "已领${(mData.discountAmount ?: "0").toDouble().toInt()}件"
                                } else {
                                    "已优惠¥${
                                        BigDecimalUtils.round(
                                            mData.discountPrice ?: "0",
                                            2
                                        )
                                    }元"
                                }
                            }，再买${
                                BigDecimalUtils.round(mData.insufficientPrice ?: "0", 2)
                            }元，${
                                if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT" || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") {
                                    "可继续领取赠品"
                                } else {
                                    "可享受满减优惠"
                                }
                            }"
                        } else if (mData.deficiencyType == 2 && (mData.insufficientAmount
                                ?: "0").toDouble() > 0
                        ) {
                            "${
                                if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT" || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") {
                                    "已领${(mData.discountAmount ?: "0").toDouble().toInt()}件"
                                } else {
                                    "已优惠¥${
                                        BigDecimalUtils.round(
                                            mData.discountPrice ?: "0",
                                            2
                                        )
                                    }元"
                                }
                            }，再买${
                                (mData.insufficientAmount ?: "0").toDouble().toInt()
                            }件，${
                                if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT" || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") {
                                    "可继续领取赠品"
                                } else {
                                    "可享受满减优惠"
                                }
                            }"
                        } else if (mData.deficiencyType == 3 && (mData.insufficientCategory
                                ?: "0").toDouble() > 0
                        ) {
                            "${
                                if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT" || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") {
                                    "已领${(mData.discountAmount ?: "0").toDouble().toInt()}件"
                                } else {
                                    "已优惠¥${
                                        BigDecimalUtils.round(
                                            mData.discountPrice ?: "0",
                                            2
                                        )
                                    }元"
                                }
                            }，再买${
                                (mData.insufficientCategory ?: "0").toDouble().toInt()
                            }种，${
                                if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT" || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") {
                                    "可继续领取赠品"
                                } else {
                                    "可享受满减优惠"
                                }
                            }"
                        } else {
                            if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT" || goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") {
                                if ((mData.discountAmount ?: "0").toDouble() > 0) {
                                    "已领${(mData.discountAmount ?: "0").toDouble().toInt()}件"
                                } else {
                                    "已满足领取赠品条件"
                                }
                            } else {
                                "已优惠¥${BigDecimalUtils.round(mData.discountPrice ?: "0", 2)}元"
                            }
                        }
                    }

                    else -> {
                        "快去选购商品参加活动吧"
                    }
                }
            }

            "COUPON" -> {
                when (mData?.activityJoinStatus) {
                    "SELECTABLE" -> {
                        if ((mData.afterDiscountPrice ?: "0").toDouble() <= 0) {
                            "快去选购商品参加活动吧"
                        } else {
                            when (mData.deficiencyType) {
                                1 -> {
                                    "再买¥${
                                        BigDecimalUtils.round(mData.insufficientPrice ?: "0", 2)
                                    }元，可享受优惠"
                                }

                                2 -> {
                                    "再买${
                                        (mData.insufficientAmount ?: "0").toDouble().toInt()
                                    }件，可享受优惠"
                                }

                                3 -> {
                                    "再买${
                                        (mData.insufficientCategory ?: "0").toDouble().toInt()
                                    }种，可享受优惠"
                                }

                                else -> {
                                    "快去选购商品参加活动吧"
                                }
                            }
                        }
                    }

                    "USABLE" -> {
                        "已满足优惠条件,下单可使用该券"
                    }

                    else -> {
                        "快去选购商品参加活动吧"
                    }
                }
            }

            else -> {
                "快去选购商品参加活动吧"
            }
        }
        binding.libMarketActivityGoodsPreferentialDetailBuyDescribe.apply {
            text = buyDescribe
        }
    }

    private fun finishRefresh() {
        binding.libMarketActivityGoodsPreferentialDetailRefreshViewTwo.apply {
            finishRefresh()
            finishLoadMore()
        }
        binding.libMarketActivityGoodsPreferentialDetailRefreshView.apply {
            finishRefresh()
            finishLoadMore()
        }
    }

    private fun initFailed() {
        binding.libMarketActivityGoodsPreferentialDetailEmptyView.setRefreshShow(true)
        binding.libMarketActivityGoodsPreferentialDetailEmptyView.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding.libMarketActivityGoodsPreferentialDetailEmptyView.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libMarketActivityGoodsPreferentialDetailRefreshView.autoRefresh()
            }
        })

        binding.libMarketActivityGoodsPreferentialDetailEmptyViewTwo.setRefreshShow(true)
        binding.libMarketActivityGoodsPreferentialDetailEmptyViewTwo.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding.libMarketActivityGoodsPreferentialDetailEmptyViewTwo.setOnRefreshClickListener(
            object : FailedView.OnRefreshClickListener {
                override fun onRefresh() {
                    binding.libMarketActivityGoodsPreferentialDetailRefreshViewTwo.autoRefresh()
                }
            })
    }

    private fun onFailedOne(failType: Int) {
        if (this.networkAvailable()) {
            //有网络
            if (mAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libMarketActivityGoodsPreferentialDetailEmptyView.setFailedType(
                        FailedView.V2_FAILED_FAIL
                    )
                } else {
                    binding.libMarketActivityGoodsPreferentialDetailEmptyView.setFailedType(
                        FailedView.V2_NO_DATA
                    )
                }
            } else {
                binding.libMarketActivityGoodsPreferentialDetailEmptyView.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            //没有网络
            if (mAdapter.itemCount == 0) {
                binding.libMarketActivityGoodsPreferentialDetailEmptyView.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }

    private fun onFailedTwo(failType: Int, errorCode: Int? = null) {
        if (this.networkAvailable()) {
            //有网络
            if (goodsActivityEntity == null && errorCode != ErrorType.ACTIVITY_INVALID.code) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libMarketActivityGoodsPreferentialDetailEmptyViewTwo.setFailedType(
                        FailedView.V2_FAILED_FAIL
                    )
                } else {
                    binding.libMarketActivityGoodsPreferentialDetailEmptyViewTwo.setFailedType(
                        FailedView.V2_NO_DATA
                    )
                }
                binding.libMarketActivityGoodsPreferentialDetailRefreshViewTwo.setEnableRefresh(true)
            } else {
                binding.libMarketActivityGoodsPreferentialDetailRefreshViewTwo.setEnableRefresh(
                    false
                )
                binding.libMarketActivityGoodsPreferentialDetailEmptyViewTwo.setFailedType(
                    FailedView.FAILED_NORMAL
                )
            }
        } else {
            //没有网络
            if (goodsActivityEntity == null) {
                binding.libMarketActivityGoodsPreferentialDetailRefreshViewTwo.setEnableRefresh(true)
                binding.libMarketActivityGoodsPreferentialDetailEmptyViewTwo.setFailedType(
                    FailedView.V2_NET_FAIL
                )
            }
            toast("网络不可用，请稍后再试")
        }
    }
}