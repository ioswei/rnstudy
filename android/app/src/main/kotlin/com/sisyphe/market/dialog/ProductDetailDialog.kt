package com.sisyphe.market.dialog

import android.content.Context
import android.content.DialogInterface
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.OrderViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.ProductDetailDialogConfig
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.RefreshShoppingCartCountEvent
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.view.showActivityInsufficient
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PreSaleEntity
import com.sisyphe.gaea.entity.PressEntity
import com.sisyphe.gaea.entity.ProductGroupRequest
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.SkuPropertiesEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.market.request.PresaleInspectRequest
import com.sisyphe.gaea.pojo.mirror.request.RecordBuyRequest
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.GoodsActivityListRequest
import com.sisyphe.gaea.pojo.request.MarketActivityGiftRequest
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.gaea.pojo.request.PurchaseInspectRequest
import com.sisyphe.gaea.pojo.request.QueryPurchaseLimitBySkuRequest
import com.sisyphe.gaea.pojo.request.ShoppingCartControlStatusRequest
import com.sisyphe.gaea.pojo.request.user.ReceiveCouponRequest
import com.sisyphe.gaea.pojo.response.GoodsActivityListResponse
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.market.dialog.specSelector.Contract
import com.sisyphe.market.dialog.specSelector.presenter.NewcomerPresenter
import com.sisyphe.framework.event.GiftsListEvent
import com.sisyphe.framework.event.ProductPropertiesSwitchEvent
import com.sisyphe.market.fragment.adapter.ProductGroupListAdapter
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketDialogProductDetailBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.annotation.ProductType
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import kotlin.math.max
import kotlin.math.min

/**
 * 商品详情弹窗
 */
@AndroidEntryPoint
class ProductDetailDialog(
    private val dialogEntrance: IProductDetailDialogGlue.DialogEntrance,
    spuCode: String,
    private val config: ProductDetailDialogConfig,
    private var sourceName: String,
) : BaseDialogFragment(), Contract.View {

    private var binding: LibMarketDialogProductDetailBinding? = null

    private val productViewModel: ProductViewModel by viewModels()

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private val marketViewModel: MarketViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val orderViewModel: OrderViewModel by viewModels()

    /**
     * 当前选中的活动对象
     */
    private var selectGoodsActivityEntity: GoodsActivityEntity? = null

    /**
     * 是否用户手动选择活动
     */
    private var isHandChoiceActivity: Boolean = false

    /**
     * 当前选中的 skuCode
     */
    private var currentSkuCode: String = ""

    /**
     * 当前商品选择的数量
     */
    private var currentCount = config.count.toInt()

    /**
     * 当前组合选择的数量
     */
    private var currentComboCount = 1

    /**
     * 当前选择的 SkuEntity
     */
    private var currentSkuEntity: SkuEntity? = null

    private var currentSpuCode: String = spuCode

    /**
     * 规格是否选满
     */
    private var isSelectAllProperties = true

    @ProductType
    private var currentSpuType: Int = CommonConstant.ProductType.BOOK

    /**
     * 是否开售 0 未开售； 1 已开售（默认）； 2 已停售
     */
    private var onSale = 1

    /**
     * 是否是预售
     */
    private var isPresale = false

    /**
     * 用户是否更改过数量
     */
    private var isChangeByUser = false

    /**
     * 是否关闭
     */
    private var isClose = false

    /**
     * 是否用户主动放弃赠品
     */
    private var isUserAbandonGift = false

    private var goodsEntity: GoodsEntity? = null

    /**
     * 组合商品数据
     */
    private var comboProductList = arrayListOf<ProductGroupResponse.ProductGroupEntity>()

    /**
     * 上一次请求活动列表参数
     */
    private var prevRequestActivityListParams = mutableMapOf<String, Any>()

    /**
     * 是否选中组合
     */
    private var isSelectedCombo: Boolean = false

    /**
     * 选中规格是否有活动
     */
    private var isHasActivity: Boolean = false

    override fun onAttach(context: Context) {
        super.onAttach(context)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibMarketDialogProductDetailBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding?.libMarketDialogProductDetailMainView?.layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            com.pocket.doraemon.screenHeight / 8 * 6
        ).apply {
            leftToLeft = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
        }

        when (dialogEntrance) {
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NEWCOMER_ZONE -> {
                presenter = NewcomerPresenter(this@ProductDetailDialog)
                initView()
                presenter?.initData(
                    mutableMapOf(
                        "productViewModel" to productViewModel,
                        "shoppingCartViewModel" to shoppingCartViewModel,
                        "spuCode" to currentSpuCode,
                    )
                )
            }

            else -> {
                oldInitView()
            }
        }
    }

    private fun oldInitView() {

        loadData()

        binding?.libMarketDialogProductDetailActivitySelectView?.apply {
            setBackBlock { activityEntity, isHandChoice ->
                val oldActivityCode = selectGoodsActivityEntity?.activityCode
                selectGoodsActivityEntity = activityEntity
                if (!isHandChoiceActivity) {
                    isHandChoiceActivity = isHandChoice
                }
                if ("REACH_GIFT" == selectGoodsActivityEntity?.conditionActivityType || "EACH_REACH_GIFT" == selectGoodsActivityEntity?.conditionActivityType) {
                    // 设置重置用户主动放弃赠品状态
                    if (oldActivityCode != activityEntity?.activityCode) {
                        isUserAbandonGift = false
                    }
                    requestGiftList()
                }
                // 处理最优解优惠活动提示框
                if (selectGoodsActivityEntity?.activityCode != (goodsActivityListResponse?.data?.baseConditionCode
                        ?: selectGoodsActivityEntity?.activityCode)
                ) {
                    /* 如果最优解活动不是当前选择的活动 */
                    binding?.libMarketDialogProductDetailMoreFavorable?.apply {
                        refreshData(
                            hintStr = "立即使用推荐最佳优惠",
                            moneyNum = goodsActivityListResponse?.data?.baseConditionDiscount
                        ) {
                            binding?.libMarketDialogProductDetailActivitySelectView?.setSelected(
                                goodsActivityListResponse?.data?.baseConditionCode
                            )
                        }
                    }
                } else {
                    binding?.libMarketDialogProductDetailMoreFavorable?.refreshData()
                }
            }
        }

        binding?.libMarketDialogProductDetailStepView?.apply {
            setNotify(true)
            enableEditor(true)
            setOnCounterListener(
                onSub = {
                },
                onAdd = {
                },
                onActiveEdit = { count, active ->
                    if (!isChangeByUser && active) {
                        isChangeByUser = true
                    }
                    currentCount = count.also {
                        currentSkuEntity?.count = count.toUInt()
                    }
                    /* 防止重复调用 */
                    if (prevRequestActivityListParams["skuCode"] != currentSkuCode
                        || prevRequestActivityListParams["currentCount"] != currentCount
                    ) {
                        /* 上一次请求skuCode不等于本次请求code||上一次请求数量不等于本次请求数量 */
                        requestActivityList(skuCode = currentSkuCode, quantity = currentCount)
                    }
                }
            )
        }

        binding?.libMarketDialogProductDetailComboStepView?.apply {
            setNotify(true)
            enableEditor(false)
            setOnCounterListener(
                onActiveEdit = { count, _ ->
                    currentComboCount = count
                }
            )
        }

        binding?.libMarketDialogProductDetailComboProductWidget?.apply {
            setOnItemCheckListener { isCheck, productGroupEntity ->
                setComboSureButtonStyle(productGroupEntity)
                isSelectedCombo = isCheck
                if (isCheck) {
                    goodsEntity?.let { it1 ->
                        binding?.libMarketDialogProductDetailPropertiesSelectView?.setData(
                            it1,
                            ""
                        )
                    }

                    binding?.libMarketDialogProductDetailProductInfo?.visibility = View.GONE
                    binding?.libMarketDialogProductDetailComboProductInfo?.apply {
                        visibility = View.VISIBLE
                        setData(productGroupEntity)
                    }
                    binding?.libMarketDialogProductDetailComboButtons?.visibility = View.VISIBLE
                    if (dialogEntrance == IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT &&
                        productGroupEntity.comboPreSaleControl == ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADD_COMBO
                    ) {
                        binding?.libMarketDialogProductDetailComboAddShoppingCartButton?.visibility = View.VISIBLE
                        binding?.libMarketDialogProductDetailComboDivide?.visibility = View.VISIBLE
                        binding?.libMarketDialogProductDetailComboSureButton?.visibility = View.VISIBLE
                    } else {
                        binding?.libMarketDialogProductDetailComboAddShoppingCartButton?.visibility = View.GONE
                        binding?.libMarketDialogProductDetailComboDivide?.visibility = View.GONE
                        binding?.libMarketDialogProductDetailComboSureButton?.visibility = View.VISIBLE
                    }
                    binding?.libMarketDialogProductDetailButtons?.visibility = View.GONE
                    binding?.libMarketDialogProductDetailActivitySelectViewMasker?.visibility = View.VISIBLE

                    binding?.libMarketDialogProductDetailStepView?.visibility = View.GONE
                    binding?.libMarketDialogProductDetailComboStepView?.apply {
                        visibility = View.VISIBLE
                        setMin(1)
                        setMax(if (CommonConstant.BUY_LIMIT_COUNT >= productGroupEntity.stockAmount) productGroupEntity.stockAmount else CommonConstant.BUY_LIMIT_COUNT)
                        text(1)
                    }

                    binding?.libMarketDialogProductDetailLimitPurchaseViewMasker?.visibility = View.VISIBLE
                } else {
                    goodsEntity?.let { it1 ->
                        binding?.libMarketDialogProductDetailPropertiesSelectView?.setData(
                            it1,
                            currentSkuCode
                        )
                    }

                    binding?.libMarketDialogProductDetailProductInfo?.visibility = View.VISIBLE
                    binding?.libMarketDialogProductDetailComboProductInfo?.visibility = View.GONE

                    binding?.libMarketDialogProductDetailComboButtons?.visibility = View.GONE
                    binding?.libMarketDialogProductDetailButtons?.visibility = View.VISIBLE
                    binding?.libMarketDialogProductDetailActivitySelectViewMasker?.visibility = View.GONE

                    binding?.libMarketDialogProductDetailStepView?.visibility = View.VISIBLE
                    binding?.libMarketDialogProductDetailComboStepView?.visibility = View.GONE

                    binding?.libMarketDialogProductDetailLimitPurchaseViewMasker?.visibility = View.GONE
                }
            }
        }
    }

    /**
     * 设置组合商品确认按钮样式
     */
    private fun setComboSureButtonStyle(
        productGroupEntity: ProductGroupResponse.ProductGroupEntity
    ) {
        val textStr = getComboSureButtonStr(productGroupEntity)
        val colorStr =
            if (dialogEntrance == IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE) {
                "#FFCCCCCC"
            } else {
                when (productGroupEntity.comboPreSaleControl) {
                    ProductGroupResponse.ProductGroupEntity.ComboProductStatus.STOCK_NOT_ENOUGH,
                    ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADVANCE_NOT_STARTED -> {
                        /* 库存不足, 预售未开始 */
                        "#FFCCCCCC"
                    }

                    else -> "#046626"
                }
            }
        binding?.libMarketDialogProductDetailComboAddShoppingCartButton?.apply {
            setRepeatClickListener {
                addCartStatistics(productGroupEntity)
                requestComboAddShoppingCart(context, productGroupEntity)
            }
        }
        binding?.libMarketDialogProductDetailComboSureButton?.apply {
            text = textStr
            isEnabled = (dialogEntrance != IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE)
            backgroundTintList = ColorStateList.valueOf(Color.parseColor(colorStr))
            setOnClickListener {
                if (text.toString() == "确定") {
                    confirmStatistics(productGroupEntity)
                } else if (text.toString() == "预售购买") {
                    presaleBuyStatistics(productGroupEntity)
                } else if (text.toString() == "立即购买") {
                    nowBuyStatistics(productGroupEntity)
                }
                when (productGroupEntity.comboPreSaleControl) {
                    ProductGroupResponse.ProductGroupEntity.ComboProductStatus.PRESALE -> {
                        /* 预售购买 */
                        comboPresalePurchase(context, productGroupEntity)
                    }

                    ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADD_COMBO -> {
                        /* 确定 */
                        when (dialogEntrance) {
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE -> {
                                /* 立即购买 */
                                comboPurchase(context, productGroupEntity)
                            }

                            else -> {
                                /* 确定,加入购物车 */
                                requestComboAddShoppingCart(context, productGroupEntity)
                            }
                        }
                    }

                    else -> {}
                }
            }
        }
    }

    /**
     * 获取组合商品确认按钮文字内容
     */
    private fun getComboSureButtonStr(
        productGroupEntity: ProductGroupResponse.ProductGroupEntity
    ): String {
        return when (dialogEntrance) {
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                getComboProductStatusStr(productGroupEntity)
            }

            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART -> {
                getComboProductStatusStr(productGroupEntity)
            }

            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE -> {
                getComboProductStatusStr(productGroupEntity)
            }

            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE -> {
                "当前商品不可参与该活动"
            }

            else -> {
                getComboProductStatusStr(productGroupEntity)
            }
        }
    }

    /**
     * 获取组合商品状态
     */
    private fun getComboProductStatusStr(productGroupEntity: ProductGroupResponse.ProductGroupEntity): String {
        return when (productGroupEntity.comboPreSaleControl) {
            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.PRESALE -> {
                "预售购买"
            }

            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADD_COMBO -> {
                when (dialogEntrance) {
                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                        "立即购买"
                    }

                    else -> {
                        "确定"
                    }
                }
            }

            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.STOCK_NOT_ENOUGH -> {
                "库存不足"
            }

            ProductGroupResponse.ProductGroupEntity.ComboProductStatus.ADVANCE_NOT_STARTED -> {
                "预售未开始"
            }
        }
    }

    private fun loadData() {
        requestData(currentSkuCode)
        requestActivityDetail()
    }

    override fun onDestroy() {
        binding = null
        isClose = true
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    fun open(fm: FragmentManager) {
        try {
            super.show(fm, ProductDetailDialog::class.simpleName)
        } catch (ignore: Exception) {
            val ft = fm.beginTransaction()
            ft.add(this, ProductDetailDialog::class.simpleName)
            ft.commitAllowingStateLoss()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {
            is GiftsListEvent -> {
                isUserAbandonGift = any.goodsList.isEmpty() == true
                binding?.libMarketDialogProductDetailActivitySelectView?.setGiftsListSkuCodes(any)
            }
        }
    }

    /**
     * 请求组合商品列表
     */
    private fun requestComboProductList(spuCode: String, skuCode: String) {
        when (dialogEntrance) {
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO -> {
                if (isClose) {
                    return
                }
                marketViewModel.getProductGroupList(
                    ProductGroupRequest(
                        spuCode = spuCode,
                        skuCode = skuCode
                    )
                ).observeForever { response ->
                    response.response?.let {
                        with(comboProductList) {
                            clear()
                            addAll(it.data)
                        }
                        binding?.libMarketDialogProductDetailComboProductWidget?.setData(it.data)
                        binding?.libMarketDialogProductDetailProductInfo?.setComboGoodsInfo(it.data)
                    }
                }
            }

            else -> {}
        }
    }

    /**
     * 请求数据
     */
    private fun requestData(skuCode: String = "") {
        openModalProgress()
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            goodsEntity = requestProductDetail()
            currentSkuCode = skuCode.ifEmpty {
                if (true == config.skuCode?.isNotEmpty()) {
                    config.skuCode ?: ""
                } else {
                    goodsEntity?.displaySkuCode ?: ""
                }
            }

            currentSpuType = goodsEntity?.spuType ?: CommonConstant.ProductType.BOOK

            /* 从文章详情一键购买进入后，只取多规格的 SkuEntity */
            val targetSkuList =
                if (IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES == dialogEntrance) {
                    val mGoodsEntity = goodsEntity
                    if (true == mGoodsEntity?.goodsAggList?.isNotEmpty()) {
                        /* 聚合商品 */
                        val filteredSkuList =
                            mGoodsEntity.goodsAggList.filter { it.spuCode == currentSpuCode }
                        /* 当从文章详情点击聚合商品进入后，此处用于渲染规格选择器的字段变得不可信，需要前端自己拼接数据 */
                        val skuValues = filteredSkuList.pick { it.aggregateName }
                        mGoodsEntity.skuPrimaryProperty = arrayListOf(
                            SkuPropertiesEntity(
                                propertyName = "规格",
                                propertyValues = skuValues.toMutableList()
                            )
                        )
                        filteredSkuList
                    } else {
                        /* 多规格商品 */
                        goodsEntity?.skus
                    }
                } else {
                    goodsEntity?.goodsAggList?.ifEmpty { goodsEntity?.skus }
                }

            withContext(Dispatchers.Main) {
                goodsEntity?.let { getProductDetailSuccess(it, targetSkuList) }

                requestComboProductList(spuCode = currentSpuCode, skuCode = currentSkuCode)
            }
        }
    }

    /**
     * 请求购买限制接口，同步实时库存
     */
    private fun requestPurchaseLimit(goodsEntity: GoodsEntity, block: (GoodsEntity) -> Unit) {
        requestPurchaseLimitDetail(currentSkuCode, currentSkuEntity?.presaleId ?: "") {
            /* 将选中的sku的库存信息更新为限购接口的数据 */
            if (null != it) {
                val stock = it.stock
                val limit = it.limit
                val purchased = it.purchased
                val realStock = if (0 == limit) {
                    stock
                } else {
                    val surplus = limit - purchased
                    if (stock < surplus) {
                        stock
                    } else {
                        surplus
                    }
                }

                goodsEntity.goodsAggList.find { skuEntity -> skuEntity.skuCode == currentSkuCode }
                    ?.apply {
                        stockAmountWithUser = realStock
                        stockAmount = stock
                    }
                goodsEntity.skus.find { skuEntity -> skuEntity.skuCode == currentSkuCode }?.apply {
                    stockAmountWithUser = realStock
                    stockAmount = stock
                }

                block(goodsEntity)
            }
        }
    }

    /**
     * 请求商品信息
     */
    private suspend fun requestProductDetail(): GoodsEntity? {
        val productDeferred = coroutineScope {
            async {
                productViewModel.getProductDetail2SpecWithoutSchedule(
                    ProductDetailRequest(
                        spuCode = currentSpuCode,
                        stationCode = config.stationCode,
                        displayChannel = config.displayChannel
                    )
                )
            }
        }
        return productDeferred.await().response?.data
    }

    /**
     * 请求商品限购信息
     */
    private fun requestPurchaseLimitDetail(
        skuCode: String,
        presaleId: String = "",
        block: (QueryPurchaseLimitBySkuResponse.DataBean?) -> Unit
    ) {
        val params = QueryPurchaseLimitBySkuRequest(
            skuCode = skuCode,
            presaleId = presaleId,
        )
        if (isClose) {
            return
        }
        productViewModel.queryPurchaseLimitBySku(params).observeForever { response ->
            response.response?.let {
                block(it.data)
            } ?: response.errorResponse?.let {

            }
        }
    }

    /**
     * 请求预售商品信息
     */
    private fun requestPresaleProductDetail(block: (PreSaleEntity) -> Unit) {
        if (isClose) {
            return
        }
        marketViewModel.getPresaleGoodsList(currentSpuCode).observeForever { response ->
            response.response?.let {
                block(it.data)
            } ?: response.errorResponse?.let {
                when (it.errorType) {
                    200102 -> {
//                            onDismissDialog()
                    }

                    else -> {

                    }
                }
                context?.toast(it.errorMessage)
            }
        }
    }

    /**
     * 最优券code
     */
    private var baseCouponCodes: MutableList<String> = mutableListOf()

    /**
     * 商品活动列表返回内容
     */
    private var goodsActivityListResponse: GoodsActivityListResponse? = null

    /**
     * 请求活动列表
     */
    private fun requestActivityList(skuCode: String, quantity: Int, block: (Boolean) -> Unit = {}) {
        isHasActivity = false
        prevRequestActivityListParams["skuCode"] = skuCode
        prevRequestActivityListParams["currentCount"] = quantity
        goodsActivityListResponse = null
        baseCouponCodes.clear()
        /* 只有从商品详情页立即购买的情况下进入弹窗才请求活动列表 */
        if (1 == onSale && (IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE == dialogEntrance
                    || IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON == dialogEntrance
                    || IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT == dialogEntrance
                    || (IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART == dialogEntrance))
        ) {
            if (0 < (currentSkuEntity?.stockAmount ?: 0)) {
                openModalProgress()
                if (isClose) {
                    return
                }
                productViewModel.goodsActivityListInfo(
                    GoodsActivityListRequest(
                        skuCode = skuCode,
                        quantity = quantity,
                        filterCoupon = 1
                    )
                ).observe(viewLifecycleOwner) {
                    it.response?.let { response ->
                        goodsActivityListResponse = response
                        updateActivityList(
                            activityList = response.data.activity,
                            quantity = quantity,
                            skuCode = skuCode
                        )
                        block(checkActivityCodeIsBelong(response.data.activity))
                    } ?: it.errorResponse?.let { response ->
                        context?.toast(response.errorMessage)
                        binding?.libMarketDialogProductDetailMoreFavorable?.refreshData()
                        block(true)
                    }

                    closeModalProgress()
                }
            } else {
                updateActivityList(
                    activityList = arrayListOf(),
                    quantity = quantity,
                    skuCode = skuCode
                )
                binding?.libMarketDialogProductDetailMoreFavorable?.refreshData()
                block(true)
            }
        } else {
            binding?.libMarketDialogProductDetailMoreFavorable?.refreshData()
            binding?.libMarketDialogProductDetailActivitySelectView?.visibility = View.GONE
            block(true)
        }
    }

    /**
     * 判断传递进来的活动是否包含该商品
     * @return false 该商品不属于该活动； true 该商品属于该活动
     */
    private fun checkActivityCodeIsBelong(activityList: ArrayList<GoodsActivityEntity>): Boolean {
        val activityCode = config.activityCode
        return null != activityList.find { it.activityCode == activityCode }
    }

    /**
     * 更新活动列表
     */
    private fun updateActivityList(activityList: ArrayList<GoodsActivityEntity>, quantity: Int, skuCode: String) {
        if (activityList.isNotEmpty()) {
            isHasActivity = true
            binding?.libMarketDialogProductDetailActivitySelectView?.apply {
                refresh(activityList, quantity, skuCode)
                /* 当商品未开售、已停售时，不显示活动列表 */
                visibility = if (1 == onSale) {
                    isShowActivityWidget()
                } else {
                    View.GONE
                }
                when (dialogEntrance) {
                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                        if (isEnabled && goodsActivityListResponse?.data?.couponHadGet == "2") {
                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                text = String.format("%s", "领券购买")
                            }
                        }
                    }

                    else -> {}
                }
                baseCouponCodes = goodsActivityListResponse?.data?.baseCouponCodes ?: mutableListOf()

                if (isHandChoiceActivity && activityList.any { entity -> entity.activityCode == selectGoodsActivityEntity?.activityCode }) {
                    val entity = activityList.find { entity -> entity.activityCode == selectGoodsActivityEntity?.activityCode }
                    if (entity?.isCanCheck == true) {
                        setSelected(selectGoodsActivityEntity?.activityCode)
                    } else {
                        isHandChoiceActivity = false
                        setSelected(goodsActivityListResponse?.data?.baseConditionCode)
                    }
                } else {
                    isHandChoiceActivity = false
                    setSelected(goodsActivityListResponse?.data?.baseConditionCode)
                }
            }
        } else if (true == goodsActivityListResponse?.data?.baseCouponCodes?.isNotEmpty()) {
            binding?.libMarketDialogProductDetailActivitySelectView?.apply {
                refresh(activityList, quantity, skuCode)
                /* 当商品未开售、已停售时，不显示活动列表 */
                visibility = if (1 == onSale && activityList.isNotEmpty()) {
                    isShowActivityWidget()
                } else {
                    View.GONE
                }
                when (dialogEntrance) {
                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                        if (isEnabled && goodsActivityListResponse?.data?.couponHadGet == "2") {
                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                text = String.format("%s", "领券购买")
                            }
                        }
                    }

                    else -> {}
                }
            }
            baseCouponCodes = goodsActivityListResponse?.data?.baseCouponCodes ?: mutableListOf()
        } else {
            binding?.libMarketDialogProductDetailActivitySelectView?.apply {
                refresh(activityList, quantity, skuCode)
                /* 当商品未开售、已停售时，不显示活动列表 */
                visibility = if (1 == onSale && activityList.isNotEmpty()) {
                    isShowActivityWidget()
                } else {
                    View.GONE
                }
                when (dialogEntrance) {
                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                        if (isEnabled && goodsActivityListResponse?.data?.couponHadGet == "2") {
                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                text = String.format("%s", "领券购买")
                            }
                        }
                    }

                    else -> {}
                }
            }
            baseCouponCodes = goodsActivityListResponse?.data?.baseCouponCodes ?: mutableListOf()
        }
    }

    /**
     * 请求活动详情信息
     */
    private fun requestActivityDetail() {
        config.activityCode?.let { goodsActivityCode ->
            if (isClose) {
                return
            }
            val params = mutableMapOf<String, String>()
            if (goodsActivityCode.isNotEmpty()) {
                params["activityCode"] = goodsActivityCode
            }
            if (!config.couponCode.isNullOrEmpty()) {
                params["couponCode"] = config.couponCode ?: ""
            }

            productViewModel.getActivityDetailsInfo(params).observeForever { response ->
                response.response?.let {
                    this.selectGoodsActivityEntity = it.data

                    binding?.libMarketDialogProductDetailActivitySelectView?.visibility = isShowActivityWidget()
                } ?: response.errorResponse?.let {
                    selectGoodsActivityEntity = null
                    context?.toast(it.errorMessage)

                    binding?.libMarketDialogProductDetailActivitySelectView?.visibility = View.GONE
                }
            }
        }
    }

    /**
     * 是否显示活动组件
     */
    private fun isShowActivityWidget(): Int {
        return if (
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART == dialogEntrance
            || IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART == dialogEntrance
            || IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE == dialogEntrance
        ) {
            View.GONE
        } else {
            View.VISIBLE
        }
    }

    /**
     * 请求赠品列表
     */
    private fun requestGiftList() {
        val giftList = mutableListOf<MarketActivityGiftRequest.GiftEntity>()
        selectGoodsActivityEntity?.selectedGoods?.forEach {
            giftList.add(MarketActivityGiftRequest.GiftEntity(skuCode = it.skuCode))
        }
        // 是否用户放弃赠品(第一次选中活动，赠品列表默认为空，后期放弃赠品中列表不为空，但长度为0)
        val cancelAll = if (isUserAbandonGift) 1 else 0
        val params = MarketActivityGiftRequest(
            activityCode = selectGoodsActivityEntity?.activityCode ?: "",
            productInfoList = mutableListOf(
                MarketActivityGiftRequest.ProductEntity(
                    amount = if (0 == currentCount) 1 else currentCount,
                    productCode = currentSkuCode,
                    productType = MarketActivityGiftRequest.ProductType.SKU
                )
            ),
            gifts = giftList,
            cancelAll = cancelAll
        )
        if (isClose) {
            return
        }
        productViewModel.queryActivityGiftsBuyImmediately(params).observeForever {
            it.response?.let { response ->
                val gifts = response.data.gifts.filter { entity -> entity.selected }
                val selectedGoodsSkuIds = mutableListOf<String>()
                gifts.forEach { entity ->
                    entity.skuCode.let { it1 -> selectedGoodsSkuIds.add("$it1,${entity.recommendAmount}") }
                }

                val giftsListEvent = GiftsListEvent(
                    goodsActivityCode = selectGoodsActivityEntity?.activityCode,
                    goodsList = gifts.toMutableList(),
                    skuCodes = selectedGoodsSkuIds
                )
                binding?.libMarketDialogProductDetailActivitySelectView?.setGiftsListSkuCodes(
                    giftsListEvent
                )
            }
        }
    }

    /**
     * 将 spu 上面的 spuCode、spuType、作者和出版社信息填充到sku上，便于使用
     */
    private fun recombination(goodsEntity: GoodsEntity) {
        goodsEntity.goodsAggList.forEach {
            it.authorAdapter = goodsEntity.authorAdapter
//            it.pressInfo = goodsEntity.pressInfo
        }
        goodsEntity.skus.forEach {
            it.spuCode = goodsEntity.spuCode
            it.spuType = goodsEntity.spuType
            it.authorAdapter = goodsEntity.authorAdapter
            it.pressInfo = goodsEntity.pressInfo
        }
    }

    /**
     * 获取商品信息成功
     */
    private fun getProductDetailSuccess(goodsEntity: GoodsEntity, targetSkuList: List<SkuEntity>?) {
        when (goodsEntity.spuStatus) {
            3 -> {
                /* 商品已删除 */
                dismissAllowingStateLoss()
            }

            else -> {
                recombination(goodsEntity)

                currentSkuEntity = targetSkuList?.find { it.skuCode == currentSkuCode }

                binding?.libMarketDialogProductDetailProductInfo?.apply {
                    currentSkuEntity?.let { setData(it, goodsEntity = goodsEntity) }
                }

                renderSkuPropertiesSelector(goodsEntity)

                onSale = currentSkuEntity?.onSale ?: 1

                binding?.libMarketDialogProductDetailTips?.visibility = View.GONE
                binding?.libMarketDialogProductDetailTipsTwo?.visibility = View.GONE

                if (0 == currentSkuEntity?.appChannelOpen) {
                    /* App销售渠道未开放 */
                    binding?.libMarketDialogProductDetailAddShoppingCartButton?.visibility = View.GONE
                    binding?.libMarketDialogProductDetailSureButton?.apply {
                        isEnabled = false
                        backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFCCCCCC"))
                        setTextColor(Color.parseColor("#FFFFFF"))
                        text = "确定"
                        setRepeatClickListener {
                            if (0 != currentSkuEntity?.miniChannelOpen) {
                                onDismissDialog()
                            }
                        }
                    }

                    binding?.libMarketDialogProductDetailTipsTwo?.apply {
                        visibility = View.VISIBLE
                        text = if (1 == currentSkuEntity?.miniChannelOpen) {
                            "APP暂不支持购买该商品，请前往西西弗书店官方商城小程序查看"
                        } else {
                            "商品暂不支持购买"
                        }
                    }

                    binding?.libMarketDialogProductDetailStepView?.apply {
                        setMin(0)
                        setMax(0)
                        text(0)
                        currentCount = 0.also {
                            currentSkuEntity?.count = 0U
                        }
                    }

                    binding?.libMarketDialogProductDetailStepViewTitle?.visibility = View.VISIBLE
                    binding?.libMarketDialogProductDetailStepView?.visibility = View.VISIBLE

                    binding?.libMarketDialogProductDetailLimitPurchaseView?.visibility = View.GONE

                    binding?.libMarketDialogProductDetailActivitySelectView?.visibility = View.GONE
                } else if (0 == onSale) {
                    /* 待开售 */
//                    if (goodsEntity.skuPrimaryProperty.isNotEmpty()) {
//                        /* 有销售属性 */
                    when (dialogEntrance) {
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES,
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                        IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES -> {
                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                isEnabled = false
                                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFCCCCCC"))
                                setTextColor(Color.parseColor("#FFFFFF"))
                                text = String.format("开售时间：%s", currentSkuEntity?.onSaleTime)
                            }
                        }

                        else -> {}
                    }

                    binding?.libMarketDialogProductDetailStepView?.apply {
                        setMin(0)
                        setMax(0)
                        text(0)
                        currentCount = 0.also {
                            currentSkuEntity?.count = it.toUInt()
                        }
                    }
//                    } else {
//                        /* 无销售属性 */
//                        // 此种场景在详情页已经过滤掉，不会进入弹窗故暂不处理
//                    }

                    binding?.libMarketDialogProductDetailStepViewTitle?.visibility = View.VISIBLE
                    binding?.libMarketDialogProductDetailStepView?.visibility = View.VISIBLE

                    binding?.libMarketDialogProductDetailLimitPurchaseView?.setData(
                        skuCode = currentSkuCode,
                        presaleId = currentSkuEntity?.presaleId ?: "",
                        productViewModel = productViewModel,
                    )
                    binding?.libMarketDialogProductDetailLimitPurchaseViewMasker?.visibility = View.GONE
                    binding?.libMarketDialogProductDetailActivitySelectViewMasker?.visibility = if (isSelectedCombo || !isSelectAllProperties) View.VISIBLE else View.GONE
                    binding?.libMarketDialogProductDetailActivitySelectView?.visibility = View.GONE
                    binding?.libMarketDialogProductDetailAddShoppingCartButton?.visibility = View.GONE
                } else if (1 == onSale) {
                    /* 已开售 */
                    isPresale = 1 == currentSkuEntity?.advanceSale
                    if (isPresale) {
                        /* 预售 */
                        requestPresaleProductDetail { presaleInfoResponse ->
                            currentSkuEntity?.presaleId = presaleInfoResponse.id

                            requestPurchaseLimit(goodsEntity) {
                                binding?.libMarketDialogProductDetailPropertiesSelectView?.setData(
                                    goodsEntity = goodsEntity,
                                    defaultSelectSkuCode = currentSkuCode
                                )
                                requestActivityList(
                                    skuCode = currentSkuCode,
                                    quantity = if (0 == currentCount) 1 else currentCount
                                ) {
                                    when (presaleInfoResponse.advanceStatus) {
                                        1 -> {
                                            /* 预售未开始 */
                                            when (dialogEntrance) {
                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,
                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE -> {
                                                    binding?.libMarketDialogProductDetailSureButton?.apply {
                                                        isEnabled = false
                                                        backgroundTintList = ColorStateList.valueOf(
                                                            Color.parseColor("#CCCCCC")
                                                        )
                                                        setTextColor(Color.WHITE)
                                                        text = String.format("%s", "预售未开始")
                                                    }

                                                    binding?.libMarketDialogProductDetailStepViewTitle?.visibility = View.VISIBLE
                                                    binding?.libMarketDialogProductDetailStepView?.visibility = View.VISIBLE
                                                }

                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES,
                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART -> {
                                                    binding?.libMarketDialogProductDetailSureButton?.apply {
                                                        isEnabled = false
                                                        backgroundTintList = ColorStateList.valueOf(
                                                            Color.parseColor("#CCCCCC")
                                                        )
                                                        setTextColor(Color.WHITE)
                                                        text = String.format("%s", "预售未开始")
                                                        setOnClickListener {
                                                        }
                                                    }

                                                    binding?.libMarketDialogProductDetailTips?.visibility = View.GONE

                                                    binding?.libMarketDialogProductDetailStepViewTitle?.visibility = View.GONE
                                                    binding?.libMarketDialogProductDetailStepView?.visibility = View.GONE
                                                }

                                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES -> {
                                                    binding?.libMarketDialogProductDetailSureButton?.apply {
                                                        isEnabled = false
                                                        backgroundTintList = ColorStateList.valueOf(
                                                            Color.parseColor("#CCCCCC")
                                                        )
                                                        setTextColor(Color.WHITE)
                                                        text = String.format("%s", "预售未开始")
                                                        setOnClickListener {
                                                        }
                                                    }

                                                    binding?.libMarketDialogProductDetailTips?.visibility = View.GONE

                                                    binding?.libMarketDialogProductDetailStepViewTitle?.visibility = View.GONE
                                                    binding?.libMarketDialogProductDetailStepView?.visibility = View.GONE
                                                }

                                                else -> {}
                                            }

                                            binding?.libMarketDialogProductDetailAddShoppingCartButton?.visibility = View.GONE

                                            binding?.libMarketDialogProductDetailStepView?.apply {
                                                setMin(0)
                                                setMax(0)
                                                text(0)
                                                currentCount = 0.also {
                                                    currentSkuEntity?.count = it.toUInt()
                                                }
                                            }
                                        }

                                        2 -> {
                                            /* 预售中 */
                                            if (0 == currentSkuEntity?.stockAmount) {
                                                /* 预售无库存 */
                                                when (dialogEntrance) {
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE -> {
                                                        binding?.libMarketDialogProductDetailSureButton?.apply {
                                                            isEnabled = false
                                                            backgroundTintList =
                                                                ColorStateList.valueOf(
                                                                    Color.parseColor("#CCCCCC")
                                                                )
                                                            setTextColor(Color.WHITE)
                                                            text = String.format("%s", "预售已售罄")
                                                        }

                                                        binding?.libMarketDialogProductDetailStepViewTitle?.visibility = View.VISIBLE
                                                        binding?.libMarketDialogProductDetailStepView?.visibility = View.VISIBLE
                                                    }

                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES -> {
                                                        binding?.libMarketDialogProductDetailSureButton?.apply {
                                                            isEnabled = true
                                                            backgroundTintList = ColorStateList.valueOf(
                                                                Color.parseColor("#CCCCCC")
                                                            )
                                                            setTextColor(Color.WHITE)
                                                            text = String.format("%s", "预售已售罄")
                                                            setOnClickListener {
                                                            }
                                                        }

                                                        binding?.libMarketDialogProductDetailTips?.visibility = View.GONE

                                                        binding?.libMarketDialogProductDetailStepViewTitle?.visibility = View.GONE
                                                        binding?.libMarketDialogProductDetailStepView?.visibility = View.GONE
                                                    }

                                                    else -> {}
                                                }

                                                binding?.libMarketDialogProductDetailAddShoppingCartButton?.visibility = View.GONE

                                                binding?.libMarketDialogProductDetailStepView?.apply {
                                                    setMin(0)
                                                    setMax(0)
                                                    text(0)
                                                    currentCount = 0.also {
                                                        currentSkuEntity?.count = it.toUInt()
                                                    }
                                                }
                                            } else {
                                                /* 预售有库存 */
                                                when (dialogEntrance) {
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                                                        if (0 == currentSkuEntity?.stockAmountWithUser) {
                                                            binding?.libMarketDialogProductDetailAddShoppingCartButton?.apply {
                                                                visibility = View.VISIBLE
                                                                layoutParams = LayoutParams(0, 0).apply {
                                                                    leftToLeft = LayoutParams.PARENT_ID
                                                                    topToTop = LayoutParams.PARENT_ID
                                                                    rightToLeft = R.id.lib_market_dialog_product_detail_sure_button
                                                                    bottomToBottom = LayoutParams.PARENT_ID

                                                                    setMargins(0, 0, 5.roundPx(), 0)
                                                                }
                                                                isEnabled = false
                                                                backgroundTintList = ColorStateList.valueOf(
                                                                    Color.parseColor("#CCCCCC")
                                                                )
                                                                setTextColor(Color.WHITE)
                                                                text = String.format("%s", "加入购物车")
                                                                setOnClickListener {
                                                                }
                                                            }
                                                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                                                visibility = View.VISIBLE
                                                                layoutParams = LayoutParams(0, 0).apply {
                                                                    leftToRight = R.id.lib_market_dialog_product_detail_add_shopping_cart_button
                                                                    topToTop = LayoutParams.PARENT_ID
                                                                    rightToRight = LayoutParams.PARENT_ID
                                                                    bottomToBottom = LayoutParams.PARENT_ID

                                                                    setMargins(5.roundPx(), 0, 0, 0)
                                                                }
                                                                isEnabled = false
                                                                backgroundTintList = ColorStateList.valueOf(
                                                                    Color.parseColor("#CCCCCC")
                                                                )
                                                                setTextColor(Color.WHITE)
                                                                text = String.format("%s", "预售购买")
                                                                setOnClickListener {
                                                                }
                                                            }
                                                        } else {
                                                            binding?.libMarketDialogProductDetailAddShoppingCartButton?.apply {
                                                                visibility = View.VISIBLE
                                                                layoutParams = LayoutParams(0, 0).apply {
                                                                    leftToLeft = LayoutParams.PARENT_ID
                                                                    topToTop = LayoutParams.PARENT_ID
                                                                    rightToLeft = R.id.lib_market_dialog_product_detail_sure_button
                                                                    bottomToBottom = LayoutParams.PARENT_ID

                                                                    setMargins(0, 0, 5.roundPx(), 0)
                                                                }
                                                                isEnabled = true
                                                                backgroundTintList = ColorStateList.valueOf(
                                                                    Color.parseColor("#D7A462")
                                                                )
                                                                setTextColor(Color.WHITE)
                                                                text = String.format("%s", "加入购物车")
                                                                setOnClickListener {
                                                                    requestAddShoppingCart(context = context)
                                                                    if (text.toString() == "加入购物车") {
                                                                        addCartStatistics()
                                                                    }
                                                                }
                                                            }
                                                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                                                visibility = View.VISIBLE
                                                                layoutParams = LayoutParams(0, 0).apply {
                                                                    leftToRight = R.id.lib_market_dialog_product_detail_add_shopping_cart_button
                                                                    topToTop = LayoutParams.PARENT_ID
                                                                    rightToRight = LayoutParams.PARENT_ID
                                                                    bottomToBottom = LayoutParams.PARENT_ID

                                                                    setMargins(5.roundPx(), 0, 0, 0)
                                                                }
                                                                isEnabled = true
                                                                backgroundTintList = ColorStateList.valueOf(
                                                                    Color.parseColor("#046626")
                                                                )
                                                                setTextColor(Color.WHITE)
                                                                text = if (goodsActivityListResponse?.data?.couponHadGet == "2") {
                                                                    String.format("%s", "领券购买")
                                                                } else {
                                                                    String.format("%s", "预售购买")
                                                                }
                                                                setOnClickListener {
                                                                    if (text.toString() == "预售购买") {
                                                                        presaleBuyStatistics()
                                                                    }
                                                                    getCoupons(
                                                                        context = context,
                                                                        presaleId = currentSkuEntity?.presaleId,
                                                                        goodsEntity = goodsEntity
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }

                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART -> {
                                                        if (0 == currentSkuEntity?.stockAmountWithUser) {
                                                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                                                isEnabled = true
                                                                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#CCCCCC"))
                                                                setTextColor(Color.WHITE)
                                                                text = String.format("%s", "确定")
                                                                setOnClickListener {
                                                                }
                                                            }
                                                        } else {
                                                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                                                visibility = View.VISIBLE
                                                                isEnabled = true
                                                                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#046626"))
                                                                setTextColor(Color.WHITE)
                                                                text = String.format("%s", "确定")
                                                                setOnClickListener {
                                                                    requestAddShoppingCart(context = context)
                                                                    if (text.toString() == "确定") {
                                                                        confirmStatistics()
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }

                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE -> {
                                                        if (0 == currentSkuEntity?.stockAmountWithUser) {
                                                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                                                isEnabled = false
                                                                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#CCCCCC"))
                                                                setTextColor(Color.WHITE)
                                                                text = String.format("%s", "预售购买")
                                                                setOnClickListener {}
                                                            }
                                                        } else {
                                                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                                                isEnabled = true
                                                                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#046626"))
                                                                setTextColor(Color.WHITE)
                                                                text = if (goodsActivityListResponse?.data?.couponHadGet == "2") {
                                                                    String.format("%s", "领券购买")
                                                                } else {
                                                                    String.format("%s", "预售购买")
                                                                }
                                                                setOnClickListener {
                                                                    getCoupons(
                                                                        context = context,
                                                                        presaleId = currentSkuEntity?.presaleId,
                                                                        goodsEntity = goodsEntity
                                                                    )
                                                                    presaleStatistics()
                                                                    if (text.toString() == "预售购买") {
                                                                        presaleBuyStatistics()
                                                                    }
                                                                }
                                                            }
                                                        }

                                                        binding?.libMarketDialogProductDetailStepViewTitle?.visibility = View.VISIBLE
                                                        binding?.libMarketDialogProductDetailStepView?.visibility = View.VISIBLE
                                                    }

                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES -> {
                                                        if (0 == currentSkuEntity?.stockAmountWithUser) {
                                                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                                                isEnabled = false
                                                                backgroundTintList =
                                                                    ColorStateList.valueOf(
                                                                        Color.parseColor("#CCCCCC")
                                                                    )
                                                                setTextColor(Color.WHITE)
                                                                text = String.format("%s", "确定")
                                                                setOnClickListener {
                                                                }
                                                            }
                                                        } else {
                                                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                                                isEnabled = true
                                                                backgroundTintList =
                                                                    ColorStateList.valueOf(
                                                                        Color.parseColor("#046626")
                                                                    )
                                                                setTextColor(Color.WHITE)
                                                                text = String.format("%s", "确定")
                                                                setOnClickListener {
                                                                    if (text.toString() == "确定") {
                                                                        confirmStatistics()
                                                                    }
                                                                    nowBuyBuriedPoint(goodsEntity)
                                                                    if (isSelectAllProperties) {
                                                                        currentSkuEntity?.let {
                                                                            config.onSwitchPropertiesListener.invoke(
                                                                                it, currentSkuEntity?.count?.toInt() ?: 1, null
                                                                            )
                                                                        }
                                                                        dismissAllowingStateLoss()
                                                                    } else {
                                                                        context.toast("请选择规格")
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }

                                                    else -> {}
                                                }

                                                when (dialogEntrance) {
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                                    IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES -> {
                                                        /* 重置数量 */
                                                        binding?.libMarketDialogProductDetailStepView?.apply {
                                                            val count = currentSkuEntity?.stockAmountWithUser
                                                                ?: 0
                                                            setMin(if (0 == count) 0 else 1)
                                                            setMax(if (CommonConstant.BUY_LIMIT_COUNT >= count) count else CommonConstant.BUY_LIMIT_COUNT)

                                                            text(config.count.toInt())

                                                            currentCount = (if (0 == count) 0 else 1).also {
                                                                currentSkuEntity?.count = it.toUInt()
                                                            }
                                                        }
                                                    }

                                                    else -> {
                                                        /* 不重置数量 */
                                                        binding?.libMarketDialogProductDetailStepView?.apply {
                                                            val count = currentSkuEntity?.stockAmountWithUser
                                                                ?: 0
                                                            setMin(if (0 == count) 0 else 1)
                                                            setMax(if (CommonConstant.BUY_LIMIT_COUNT >= count) count else CommonConstant.BUY_LIMIT_COUNT)

                                                            val selectCount = config.count
                                                            if (0U < selectCount && selectCount.toInt() <= count) {
                                                                text(selectCount.toInt())
                                                            } else {
                                                                text(config.count.toInt())
                                                            }

                                                            currentCount =
                                                                (if (0 == count) 0 else if (0U < selectCount && selectCount.toInt() < count) selectCount.toInt() else 1).also {
                                                                    currentSkuEntity?.count =
                                                                        it.toUInt()
                                                                }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        3, 4 -> {
                                            /* 预售取消、预售结束 */
                                            // 此种场景则关闭弹窗，刷新详情页
                                            dismissAllowingStateLoss()
                                        }
                                    }
                                    binding?.libMarketDialogProductDetailLimitPurchaseView?.setData(
                                        skuCode = currentSkuCode,
                                        presaleId = currentSkuEntity?.presaleId ?: "",
                                        productViewModel = productViewModel,
                                        numBlock = { canBuyNum, _ ->
                                            /* 已限购 */
                                            if (canBuyNum <= 0) {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    isEnabled = false
                                                    backgroundTintList = ColorStateList.valueOf(
                                                        Color.parseColor("#CCCCCC")
                                                    )
                                                    setTextColor(Color.WHITE)
                                                }
                                            }
                                        }
                                    )
                                    binding?.libMarketDialogProductDetailLimitPurchaseViewMasker?.visibility = View.GONE
                                    binding?.libMarketDialogProductDetailActivitySelectViewMasker?.visibility = if (isSelectedCombo || !isSelectAllProperties) View.VISIBLE else View.GONE
                                }
                            }
                        }
                    } else {
                        /* 非预售 */
                        requestPurchaseLimit(goodsEntity) {
                            requestActivityList(
                                skuCode = currentSkuCode,
                                quantity = if (0 == currentCount) 1 else currentCount
                            ) { isBelongActivity ->
                                if (0 < (currentSkuEntity?.stockAmount ?: 0)) {
                                    /* 有库存 */
                                    if (0 < (currentSkuEntity?.stockAmountWithUser ?: 0)) {
                                        /* 用户还未达到限制购买数量 */
                                        when (dialogEntrance) {
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART -> {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    if (isBelongActivity) {
                                                        isEnabled = true
                                                        backgroundTintList = ColorStateList.valueOf(
                                                            Color.parseColor("#046626")
                                                        )
                                                        setTextColor(Color.WHITE)
                                                        text = String.format("%s", "确定")
                                                        setOnClickListener {
                                                            if (text.toString() == "确定") {
                                                                confirmStatistics()
                                                            }
                                                            requestAddShoppingCart(context = context)
                                                        }
                                                    } else {
                                                        isEnabled = false
                                                        backgroundTintList = ColorStateList.valueOf(
                                                            Color.parseColor("#CCCCCC")
                                                        )
                                                        setTextColor(Color.WHITE)
                                                        text = String.format("%s", "当前商品不可参与该活动")
                                                        setOnClickListener {
                                                        }
                                                    }
                                                }
                                            }

                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                                                binding?.libMarketDialogProductDetailAddShoppingCartButton?.apply {
                                                    visibility = View.VISIBLE
                                                    layoutParams = LayoutParams(0, 0).apply {
                                                        leftToLeft = LayoutParams.PARENT_ID
                                                        topToTop = LayoutParams.PARENT_ID
                                                        rightToLeft = R.id.lib_market_dialog_product_detail_sure_button
                                                        bottomToBottom = LayoutParams.PARENT_ID

                                                        setMargins(0, 0, 5.roundPx(), 0)
                                                    }
                                                    isEnabled = true
                                                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D7A462"))
                                                    setTextColor(Color.WHITE)
                                                    text = String.format("%s", "加入购物车")
                                                    setOnClickListener {
                                                        requestAddShoppingCart(context = context)
                                                        if (text.toString() == "加入购物车") {
                                                            addCartStatistics()
                                                        }
                                                    }
                                                }
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    visibility = View.VISIBLE
                                                    layoutParams = LayoutParams(0, 0).apply {
                                                        leftToRight = R.id.lib_market_dialog_product_detail_add_shopping_cart_button
                                                        topToTop = LayoutParams.PARENT_ID
                                                        rightToRight = LayoutParams.PARENT_ID
                                                        bottomToBottom = LayoutParams.PARENT_ID

                                                        setMargins(5.roundPx(), 0, 0, 0)
                                                    }
                                                    isEnabled = true
                                                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#046626"))
                                                    setTextColor(Color.WHITE)
                                                    text = if (goodsActivityListResponse?.data?.couponHadGet == "2") {
                                                        String.format("%s", "领券购买")
                                                    } else {
                                                        String.format("%s", "立即购买")
                                                    }
                                                    setOnClickListener {
                                                        baseCouponCodes = goodsActivityListResponse?.data?.baseCouponCodes
                                                            ?: mutableListOf<String>()
                                                        getCoupons(
                                                            context = context,
                                                            goodsEntity = goodsEntity
                                                        )
//                                                        doPurchase(context = context, goodsEntity = goodsEntity)
                                                        nowBuyBuriedPoint(goodsEntity)
                                                        if (text.toString() == "立即购买") {
                                                            nowBuyStatistics()
                                                        }
                                                    }
                                                }
                                            }

                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE -> {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    if (isBelongActivity) {
                                                        isEnabled = true
                                                        backgroundTintList = ColorStateList.valueOf(Color.parseColor("#046626"))
                                                        setTextColor(Color.WHITE)
                                                        // 处理最优解优惠券显示
                                                        text = String.format(
                                                            "%s",
                                                            if (goodsActivityListResponse?.data?.couponHadGet == "2") {
                                                                "领券购买"
                                                            } else {
                                                                "确定"
                                                            }
                                                        )
                                                        baseCouponCodes = goodsActivityListResponse?.data?.baseCouponCodes
                                                            ?: mutableListOf()
                                                        setOnClickListener {
                                                            if (text.toString() == "确定") {
                                                                confirmStatistics()
                                                            }
                                                            nowBuyBuriedPoint(goodsEntity)
                                                            getCoupons(
                                                                context = context,
                                                                goodsEntity = goodsEntity
                                                            )
                                                        }
                                                    } else {
                                                        isEnabled = false
                                                        backgroundTintList = ColorStateList.valueOf(Color.parseColor("#CCCCCC"))
                                                        setTextColor(Color.WHITE)
                                                        text = String.format("%s", "当前商品不可参与该活动")
                                                        setOnClickListener {}
                                                    }

                                                }
                                            }

                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE -> {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    isEnabled = true
                                                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#046626"))
                                                    setTextColor(Color.WHITE)
                                                    // 处理最优解优惠券显示
                                                    text = String.format(
                                                        "%s",
                                                        if (goodsActivityListResponse?.data?.couponHadGet == "2") {
                                                            "领券购买"
                                                        } else {
                                                            "确定"
                                                        }
                                                    )
                                                    baseCouponCodes = goodsActivityListResponse?.data?.baseCouponCodes
                                                        ?: mutableListOf()
                                                    setOnClickListener {
                                                        if (text.toString() == "确定") {
                                                            confirmStatistics()
                                                        }
                                                        nowBuyBuriedPoint(goodsEntity)
                                                        getCoupons(
                                                            context = context,
                                                            goodsEntity = goodsEntity
                                                        )
                                                    }
                                                }
                                            }

                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES -> {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    isEnabled = true
                                                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#046626"))
                                                    setTextColor(Color.WHITE)
                                                    text = String.format("%s", "确定")
                                                    setOnClickListener {
                                                        if (text.toString() == "确定") {
                                                            confirmStatistics()
                                                        }
                                                        nowBuyBuriedPoint(goodsEntity)
                                                        if (isSelectAllProperties) {
                                                            currentSkuEntity?.let {
                                                                config.onSwitchPropertiesListener.invoke(
                                                                    it, currentSkuEntity?.count?.toInt() ?: 1, null
                                                                )
                                                            }
                                                            dismissAllowingStateLoss()
                                                        } else {
                                                            context.toast("请选择规格")
                                                        }
                                                    }
                                                }
                                            }

                                            else -> {}
                                        }

                                        when (dialogEntrance) {
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES -> {
                                                /* 重置数量 */
                                                binding?.libMarketDialogProductDetailStepView?.apply {
                                                    val count = currentSkuEntity?.stockAmountWithUser
                                                        ?: 0
                                                    setMin(if (0 == count) 0 else 1)
                                                    setMax(if (CommonConstant.BUY_LIMIT_COUNT >= count) count else CommonConstant.BUY_LIMIT_COUNT)

                                                    text(config.count.toInt())

                                                    currentCount = (if (0 == count) 0 else 1).also {
                                                        currentSkuEntity?.count = it.toUInt()
                                                    }
                                                }
                                            }

                                            else -> {
                                                /* 不重置数量 */
                                                binding?.libMarketDialogProductDetailStepView?.apply {
                                                    /* 总库存 */
                                                    val count = currentSkuEntity?.stockAmountWithUser
                                                        ?: 0
                                                    setMin(if (0 == count) 0 else 1)
                                                    setMax(if (CommonConstant.BUY_LIMIT_COUNT >= count) count else CommonConstant.BUY_LIMIT_COUNT)

                                                    /* 外部传入的数量 */
                                                    val selectCount = config.count
                                                    if (isChangeByUser) {
                                                        text(min(currentCount, count).also {
                                                            currentSkuEntity?.count = it.toUInt()
                                                        })
                                                    } else {
                                                        text(min(selectCount.toInt(), count).also {
                                                            currentSkuEntity?.count = it.toUInt()
                                                        })
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        /* 用户可购买名额已用完 */
                                        when (dialogEntrance) {
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART -> {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    if (isBelongActivity) {
                                                        isEnabled = false
                                                        backgroundTintList = ColorStateList.valueOf(
                                                            Color.parseColor("#CCCCCC")
                                                        )
                                                        setTextColor(Color.WHITE)
                                                        text = String.format("%s", "确定")
                                                        setOnClickListener {
                                                            if (text.toString() == "确定") {
                                                                confirmStatistics()
                                                            }
                                                            requestAddShoppingCart(context = context)
                                                        }
                                                    } else {
                                                        isEnabled = false
                                                        backgroundTintList = ColorStateList.valueOf(
                                                            Color.parseColor("#CCCCCC")
                                                        )
                                                        setTextColor(Color.WHITE)
                                                        text = String.format("%s", "当前商品不可参与该活动")
                                                        setOnClickListener {

                                                        }
                                                    }
                                                }
                                            }

                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                                                binding?.libMarketDialogProductDetailAddShoppingCartButton?.apply {
                                                    visibility = View.VISIBLE
                                                    layoutParams = LayoutParams(0, 0).apply {
                                                        leftToLeft = LayoutParams.PARENT_ID
                                                        topToTop = LayoutParams.PARENT_ID
                                                        rightToLeft = R.id.lib_market_dialog_product_detail_sure_button
                                                        bottomToBottom = LayoutParams.PARENT_ID

                                                        setMargins(0, 0, 5.roundPx(), 0)
                                                    }
                                                    isEnabled = false
                                                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#CCCCCC"))
                                                    setTextColor(Color.WHITE)
                                                    text = String.format("%s", "加入购物车")
                                                    setOnClickListener {
                                                    }
                                                }
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    visibility = View.VISIBLE
                                                    layoutParams = LayoutParams(0, 0).apply {
                                                        leftToRight = R.id.lib_market_dialog_product_detail_add_shopping_cart_button
                                                        topToTop = LayoutParams.PARENT_ID
                                                        rightToRight = LayoutParams.PARENT_ID
                                                        bottomToBottom = LayoutParams.PARENT_ID

                                                        setMargins(5.roundPx(), 0, 0, 0)
                                                    }
                                                    isEnabled = false
                                                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#CCCCCC"))
                                                    setTextColor(Color.WHITE)
                                                    text = String.format("%s", "立即购买")
                                                    setOnClickListener {
                                                    }
                                                }
                                            }

                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE -> {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    isEnabled = false
                                                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#CCCCCC"))
                                                    setTextColor(Color.WHITE)
                                                    text = if (isBelongActivity) {
                                                        String.format("%s", "确定")
                                                    } else {
                                                        String.format("%s", "当前商品不可参与该活动")
                                                    }
                                                }
                                            }

                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE -> {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    isEnabled = false
                                                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#CCCCCC"))
                                                    setTextColor(Color.WHITE)
                                                    text = String.format("%s", "确定")
                                                    setOnClickListener {}
                                                }
                                            }

                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES -> {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    isEnabled = true
                                                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#046626"))
                                                    setTextColor(Color.WHITE)
                                                    text = String.format("%s", "确定")
                                                    setOnClickListener {
                                                        if (text.toString() == "确定") {
                                                            confirmStatistics()
                                                        }
                                                        nowBuyBuriedPoint(goodsEntity)
                                                        if (isSelectAllProperties) {
                                                            currentSkuEntity?.let {
                                                                config.onSwitchPropertiesListener.invoke(it, currentCount, null)
                                                            }
                                                            dismissAllowingStateLoss()
                                                        } else {
                                                            context.toast("请选择规格")
                                                        }
                                                    }
                                                }
                                            }

                                            else -> {}
                                        }

                                        when (dialogEntrance) {
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES -> {
                                                /* 重置数量 */
                                                binding?.libMarketDialogProductDetailStepView?.apply {
                                                    val count =
                                                        currentSkuEntity?.stockAmountWithUser
                                                            ?: 0
                                                    setMin(if (0 == count) 0 else 1)
                                                    setMax(if (CommonConstant.BUY_LIMIT_COUNT >= count) count else CommonConstant.BUY_LIMIT_COUNT)

                                                    text(1)

                                                    currentCount = (if (0 == count) 0 else 1).also {
                                                        currentSkuEntity?.count = it.toUInt()
                                                    }
                                                }
                                            }

                                            else -> {
                                                binding?.libMarketDialogProductDetailStepView?.apply {
                                                    val count = currentSkuEntity?.stockAmountWithUser
                                                        ?: 0
                                                    setMin(if (0 == count) 0 else 1)

                                                    val selectCount = config.count
                                                    if (0U < selectCount && selectCount.toInt() <= count) {
                                                        text(if (CommonConstant.BUY_LIMIT_COUNT >= selectCount.toInt()) selectCount.toInt() else CommonConstant.BUY_LIMIT_COUNT)
                                                    } else {
                                                        text(if (CommonConstant.BUY_LIMIT_COUNT >= count) count else CommonConstant.BUY_LIMIT_COUNT)
                                                    }

                                                    currentCount =
                                                        (if (0 == count) 0 else if (0U < selectCount && selectCount.toInt() <= count) selectCount.toInt() else 1).also {
                                                            currentSkuEntity?.count = it.toUInt()
                                                        }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    /* 无库存 */
                                    if (goodsEntity.skuPrimaryProperty.isNotEmpty()) {
                                        /* 有销售属性 */
                                        when (dialogEntrance) {
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART -> {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    isEnabled = true
                                                    backgroundTintList =
                                                        ColorStateList.valueOf(Color.parseColor("#D7A462"))
                                                    setTextColor(Color.WHITE)
                                                    text = String.format("%s", "到货提醒")
                                                    setOnClickListener {
                                                        if (isSelectAllProperties) {
                                                            requestRemindReplenishment(
                                                                context = context,
                                                                skuCode = currentSkuCode
                                                            )
                                                        } else {
                                                            context.toast("请选择规格")
                                                        }
                                                    }
                                                }
                                            }

                                            else -> {}
                                        }

                                        binding?.libMarketDialogProductDetailAddShoppingCartButton?.visibility = View.GONE
                                    } else {
                                        /* 无销售属性 */
                                        when (dialogEntrance) {
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
                                            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART -> {
                                                binding?.libMarketDialogProductDetailSureButton?.apply {
                                                    isEnabled = true
                                                    backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D7A462"))
                                                    setTextColor(Color.WHITE)
                                                    text = String.format("%s", "到货提醒")
                                                    setOnClickListener {
                                                        if (isSelectAllProperties) {
                                                            requestRemindReplenishment(
                                                                context = context,
                                                                skuCode = currentSkuCode
                                                            )
                                                        } else {
                                                            context.toast("请选择规格")
                                                        }
                                                    }
                                                }
                                            }

                                            else -> {}
                                        }

                                        binding?.libMarketDialogProductDetailAddShoppingCartButton?.visibility = View.GONE
                                    }

                                    binding?.libMarketDialogProductDetailStepView?.apply {
                                        setMin(0)
                                        setMax(0)
                                        text(0)
                                        currentCount = 0.also {
                                            currentSkuEntity?.count = it.toUInt()
                                        }
                                    }
                                }

                                binding?.libMarketDialogProductDetailLimitPurchaseView?.setData(
                                    skuCode = currentSkuCode,
                                    presaleId = currentSkuEntity?.presaleId ?: "",
                                    productViewModel = productViewModel,
                                    numBlock = { canBuyNum, _ ->
                                        /* 已限购 */
                                        if (canBuyNum <= 0) {
                                            binding?.libMarketDialogProductDetailSureButton?.apply {
                                                isEnabled = false
                                                backgroundTintList = ColorStateList.valueOf(
                                                    Color.parseColor("#CCCCCC")
                                                )
                                                setTextColor(Color.WHITE)
                                            }
                                        }
                                    }
                                )

                                binding?.libMarketDialogProductDetailLimitPurchaseViewMasker?.visibility = View.GONE
                                binding?.libMarketDialogProductDetailActivitySelectViewMasker?.visibility = if (isSelectedCombo || !isSelectAllProperties) View.VISIBLE else View.GONE

                                binding?.libMarketDialogProductDetailStepViewTitle?.visibility = View.VISIBLE
                                binding?.libMarketDialogProductDetailStepView?.visibility = View.VISIBLE
                            }
                        }
                    }
                } else {
                    binding?.libMarketDialogProductDetailAddShoppingCartButton?.visibility = View.GONE
                    /* 已停售 */
                    binding?.libMarketDialogProductDetailSureButton?.apply {
                        isEnabled = false
                        backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFCCCCCC"))
                        setTextColor(Color.parseColor("#FFFFFF"))
                        text = if (currentSkuEntity?.onSaleCopyrighting.isNullOrEmpty()) {
                            "商品暂不可购买"
                        } else {
                            currentSkuEntity?.onSaleCopyrighting
                        }
                    }

                    binding?.libMarketDialogProductDetailStepView?.apply {
                        setMin(0)
                        setMax(0)
                        text(0)
                        currentCount = 0.also {
                            currentSkuEntity?.count = 0U
                        }
                    }

                    binding?.libMarketDialogProductDetailStepViewTitle?.visibility = View.VISIBLE
                    binding?.libMarketDialogProductDetailStepView?.visibility = View.VISIBLE

                    binding?.libMarketDialogProductDetailLimitPurchaseView?.visibility = View.GONE

                    binding?.libMarketDialogProductDetailActivitySelectView?.visibility = View.GONE
                }
            }
        }

        closeModalProgress()
    }

    /**
     * 点击"确定"按钮埋点
     */
    private fun confirmStatistics(productGroupEntity: ProductGroupResponse.ProductGroupEntity? = null) {
        trackLambda("GoodsPageComfirmPopupComfirmButtonClick") {
            buildJsonObject {
                put("GoodsSpuCode", goodsEntity?.spuCode)
                put("GoodsSpuName", goodsEntity?.spuName)
                put("GoodsSkuCode", productGroupEntity?.comboCode ?: currentSkuEntity?.skuCode)
                put("GoodsSkuName", productGroupEntity?.comboName ?: currentSkuEntity?.skuName)
                put("GoodsSkuQty", productGroupEntity?.let { currentComboCount } ?: currentCount)
            }
        }
    }

    /**
     * 点击"预售购买"按钮埋点
     */
    private fun presaleBuyStatistics(productGroupEntity: ProductGroupResponse.ProductGroupEntity? = null) {
        trackLambda("GoodsPageComfirmPopupBuyPresaleButtonClick") {
            buildJsonObject {
                put("GoodsSpuCode", goodsEntity?.spuCode) // 商品SPU编码
                put("GoodsSpuName", goodsEntity?.spuName) // 商品SPU名称
                put("GoodsSkuCode", productGroupEntity?.comboCode ?: currentSkuEntity?.skuCode) // 商品SKU编码
                put("GoodsSkuName", productGroupEntity?.comboName ?: currentSkuEntity?.skuName) // 商品SKU名称
                put("GoodsSkuQty", productGroupEntity?.let { currentComboCount } ?: currentCount) // 商品SKU数
            }
        }
    }

    /**
     * 点击"立即购买"按钮埋点
     */
    private fun nowBuyStatistics(productGroupEntity: ProductGroupResponse.ProductGroupEntity? = null) {
        trackLambda("GoodsPageComfirmPopupBuyNowButtonClick") {
            buildJsonObject {
                put("GoodsSpuCode", goodsEntity?.spuCode) // 商品SPU编码
                put("GoodsSpuName", goodsEntity?.spuName) // 商品SPU名称
                put("GoodsSkuCode", productGroupEntity?.comboCode ?: currentSkuEntity?.skuCode) // 商品SKU编码
                put("GoodsSkuName", productGroupEntity?.comboName ?: currentSkuEntity?.skuName) // 商品SKU名称
                put("GoodsSkuQty", productGroupEntity?.let { currentComboCount } ?: currentCount) // 商品SKU数
            }
        }
    }

    /**
     * 点击"加入购物车"按钮埋点
     */
    private fun addCartStatistics(productGroupEntity: ProductGroupResponse.ProductGroupEntity? = null) {
        trackLambda("GoodsPageComfirmPopupAddToCartButtonClick") {
            buildJsonObject {
                put("GoodsSpuCode", goodsEntity?.spuCode) // 商品SPU编码
                put("GoodsSpuName", goodsEntity?.spuName) // 商品SPU名称
                put("GoodsSkuCode", productGroupEntity?.comboCode ?: currentSkuEntity?.skuCode) // 商品SKU编码
                put("GoodsSkuName", productGroupEntity?.comboName ?: currentSkuEntity?.skuName) // 商品SKU名称
                put("GoodsSkuQty", productGroupEntity?.let { currentComboCount } ?: currentCount) // 商品SKU数
            }
        }
    }

    /**
     * 预售埋点
     */
    private fun presaleStatistics() {
        // 重磅发售商品页 预售购买埋点
        if (sourceName == "重磅发售商品页") {
            trackLambda("MajorReleaseGoodsPageComfirmPopupComfirmButtonClick") {
                buildJsonObject {
                    put("BuyType", "预售购买") // 购买方式
                    put("GoodsSpuCode", goodsEntity?.spuCode) // 商品SPU编码
                    put("GoodsSpuName", goodsEntity?.spuName) // 商品SPU名称
                    put("GoodsSkuCode", currentSkuEntity?.skuCode) // 商品SKU编码
                    put("GoodsSkuName", currentSkuEntity?.skuName) // 商品SKU名称
                    put("GoodsSkuQty", currentCount) // 商品SKU数
                    put("MajorReleaseId", config.bigDataId) // 重磅发售id
                }
            }
        }
    }

    /**
     * 购买商品埋点
     */
    private fun nowBuyBuriedPoint(goodsEntity: GoodsEntity) {
        if (sourceName == "重磅发售商品页") {
            trackLambda("MajorReleaseGoodsPageComfirmPopupComfirmButtonClick") {
                buildJsonObject {
                    put("BuyType", "立即购买") // 购买方式
                    put("GoodsSpuCode", goodsEntity.spuCode) // 商品SPU编码
                    put("GoodsSpuName", goodsEntity.spuName) // 商品SPU名称
                    put("GoodsSkuCode", currentSkuEntity?.skuCode) // 商品SKU编码
                    put("GoodsSkuName", currentSkuEntity?.skuName) // 商品SKU名称
                    put("GoodsSkuQty", currentCount) // 商品SKU数
                    put("MajorReleaseId", config.bigDataId) // 重磅发售id
                }
            }
        }
    }

    /**
     * 使用处理后的数据渲染属性选择器（处理后的数据指包含了预售、非预售、聚合等所有场景）
     */
    private fun renderSkuPropertiesSelector(goodsEntity: GoodsEntity) {
        binding?.libMarketDialogProductDetailPropertiesSelectView?.apply {
            setOnItemSelectListener { selectTip, _, _, _, skuEntity ->
                /* 切换规格 */
                isSelectAllProperties = false
                binding?.libMarketDialogProductDetailProductInfo?.setSelectProperty(selectTip)
                skuEntity?.let {
                    binding?.libMarketDialogProductDetailMoreFavorable?.refreshData()
                    isSelectAllProperties = true
                    if (currentSkuCode != skuEntity.skuCode) {
                        isSelectedCombo = false

                        selectGoodsActivityEntity = null
                        currentSkuCode = skuEntity.skuCode
                        currentSpuCode = skuEntity.spuCode
                        currentSpuType = skuEntity.spuType

                        /* 解决切换规格后，请求活动列表请求参数数量错误问题 */
                        binding?.libMarketDialogProductDetailStepView?.text(1)
                        currentCount = 1.also {
                            currentSkuEntity?.count = it.toUInt()
                        }
                        loadData()
                    } else {
                        // 显示活动。当前规格取消选中后马上又被重新选中，此时不会请求网络，故需要判断是否需要展示活动
                        if (isHasActivity) {
                            binding?.libMarketDialogProductDetailActivitySelectViewMasker?.visibility = View.GONE
                        }
                    }

                    binding?.libMarketDialogProductDetailProductInfo?.setData(skuEntity, goodsEntity = goodsEntity)

                    if (true == this@ProductDetailDialog.goodsEntity?.skuPrimaryProperty?.isNotEmpty()) {
                        binding?.libMarketDialogProductDetailComboProductWidget?.reset(
                            comboProductList
                        )

                        binding?.libMarketDialogProductDetailProductInfo?.visibility = View.VISIBLE
                        binding?.libMarketDialogProductDetailComboProductInfo?.visibility =
                            View.GONE

                        binding?.libMarketDialogProductDetailComboButtons?.visibility = View.GONE
                        binding?.libMarketDialogProductDetailButtons?.visibility = View.VISIBLE

                        binding?.libMarketDialogProductDetailStepView?.visibility = View.VISIBLE
                        binding?.libMarketDialogProductDetailComboStepView?.visibility = View.GONE
                    }
                } ?: run {
                    binding?.libMarketDialogProductDetailActivitySelectViewMasker?.visibility = View.VISIBLE
                }
            }
            setData(goodsEntity = goodsEntity, defaultSelectSkuCode = currentSkuCode)
        }
    }


    /**
     * 请求商品加入购物车
     */
    private fun requestAddShoppingCart(context: Context) {


        LoginJumpUtils.isLoginJump(context) {
            if (isSelectAllProperties) {
                openModalProgress()
                shoppingCartViewModel.cartExecuteCommand(
                    CartExecuteCommandRequest(
                        goodsList = mutableListOf(
                            CartExecuteCommandRequest.CartExecuteCommandGoods(
                                skuCode = currentSkuCode,
                                spuCode = currentSpuCode,
//                                quantity = max(currentCount, 1),
                                quantity = max(
                                    currentSkuEntity?.count?.toInt()
                                        ?: 1, 1
                                ),
                                activityCode = if (true == config.activityCode?.isNotEmpty()) {
                                    config.activityCode
                                } else {
                                    selectGoodsActivityEntity?.activityCode
                                },
                            )
                        )
                    )
                ).observe(viewLifecycleOwner) { response ->
                    response?.response?.let {
                        config.onAddShoppingCartListener(true, it.data?.productAmount ?: 0)

                        val stationCode = config.stationCode
                        if (null != stationCode && "" != stationCode) {
                            mirrorViewModel.addGoodsTypeRecord(
                                RecordBuyRequest(
                                    quantity = max(
                                        currentSkuEntity?.count?.toInt()
                                            ?: 1, 1
                                    ),
                                    spuCode = currentSpuCode,
                                    stationCode = stationCode
                                )
                            )
                        }
                        onDismissDialog()
                    } ?: response.errorResponse?.let {
                        config.onAddShoppingCartListener(false, 0)
                    }

                    closeModalProgress()
                }
            } else {
                context.toast("请选择规格")
            }
        }
    }

    /**
     * 请求组合加入购物车
     */
    private fun requestComboAddShoppingCart(
        context: Context,
        productGroupEntity: ProductGroupResponse.ProductGroupEntity
    ) {
        LoginJumpUtils.isLoginJump(context) {
            openModalProgress()
            val selectEntityList = productGroupEntity.comboGroupList.pick {
                val targetEntity = it.comboGroupDetails.find { goodsEntity -> goodsEntity.isCheck }
                    ?: it.comboGroupDetails[0]
                ProductGroupListAdapter.ProductGroupPurchaseEntity(
                    comboName = productGroupEntity.comboName,
                    count = it.optionalNum,
                    spuCode = targetEntity.spuCode,
                    comboGroupName = it.comboGroupName,
                    comboCode = it.comboCode,
                    skuCode = targetEntity.skuCode,
                    comboGroupCode = it.comboGroupCode,
                    price = targetEntity.salePrice,
                )
            }
            shoppingCartViewModel.cartExecuteCommand(
                CartExecuteCommandRequest(
                    goodsList = arrayListOf(
                        CartExecuteCommandRequest.CartExecuteCommandGoods(
                            skuCode = productGroupEntity.comboCode,
                            spuCode = productGroupEntity.comboCode,
                            quantity = min(currentComboCount, productGroupEntity.stockAmount),
                            skuActivityTypeEnum = CartExecuteCommandRequest.SkuActivityTypeEnum.COMBO_GOODS,
                            comboDetail = selectEntityList.pick {
                                CartExecuteCommandRequest.CartExecuteCommandGoods.ComboDetail(
                                    comboName = it.comboName,
                                    optionalNum = it.count,
                                    spuCode = it.spuCode,
                                    comboGroupName = it.comboGroupName,
                                    comboCode = it.comboCode,
                                    skuCode = it.skuCode,
                                    comboGroupCode = it.comboGroupCode
                                )
                            }
                        )
                    )
                )
            ).observe(viewLifecycleOwner) { response ->
                response?.response?.let {
                    EventBus.getDefault().post(RefreshShoppingCartCountEvent(shoppingCartCount = it.data?.productAmount ?: 0))
                    config.onAddShoppingCartListener(true, it.data?.productAmount ?: 0)
                    onDismissDialog()
                } ?: response.errorResponse?.let {
                    config.onAddShoppingCartListener(false, 0)
                }

                closeModalProgress()
            }
        }
    }

    /**
     * 组合预售购买
     */
    private fun comboPresalePurchase(
        context: Context,
        productGroupEntity: ProductGroupResponse.ProductGroupEntity
    ) {
        LoginJumpUtils.isLoginJump(context) {
            marketViewModel.presaleInspect(
                PresaleInspectRequest(
                    amount = currentComboCount,
                    skuCode = productGroupEntity.comboCode,
                    goodsTypeEnum = "COMBO",
                    id = productGroupEntity.presaleId
                )
            ).observeForever { response ->
                response?.response?.let {
                    activityTimesCheck(assembleComboData(productGroupEntity), productGroupEntity.presaleId)
                } ?: response?.errorResponse?.let {
                    context.toast(it.errorMessage)
                }
            }
        }
    }

    private fun assembleComboData(productGroupEntity: ProductGroupResponse.ProductGroupEntity): ArrayList<ProductBean> {
        val selectEntityList = productGroupEntity.comboGroupList.pick {
            val targetEntity = it.comboGroupDetails.find { goodsEntity -> goodsEntity.isCheck }
                ?: it.comboGroupDetails[0]
            ProductBean(
                comboName = productGroupEntity.comboName,
                optionalNum = it.optionalNum,
                spuCode = targetEntity.spuCode,
                spuType = targetEntity.skuType,
                comboGroupName = it.comboGroupName,
                comboCode = it.comboCode,
                comboGroupCode = it.comboGroupCode,
                skuId = it.comboCode,
                skuCode = it.comboGroupDetails[0].skuCode,
                imgUrl = it.comboGroupDetails[0].imgUrl,
                appShowName = it.comboGroupDetails[0].appShowName,
                pressInfo = it.comboGroupDetails[0].pressInfo,
                authorAdapter = it.comboGroupDetails[0].authorAdapter,
                skuProperty = it.comboGroupDetails[0].primaryProperty,
                skuName = productGroupEntity.comboName,
                quantity = it.optionalNum,
                isAdvanceSale = it.comboGroupDetails[0].advanceSale == 1,
            )
        }

        val productList = arrayListOf<ProductBean>()

        val productBean = ProductBean(
            comboName = productGroupEntity.comboName,
            skuName = productGroupEntity.comboName,
            comboPrice = productGroupEntity.comboPrice,
            price = String.format("%.2f", productGroupEntity.comboPrice),
            goodsTypeEnum = "COMBO",
            quantity = currentComboCount,
            skuCode = productGroupEntity.comboCode,
            skuId = productGroupEntity.comboCode,
            comboDetail = selectEntityList,
        )
        productList.add(productBean)
        return productList
    }

    /**
     * 组合立即购买
     */
    private fun comboPurchase(
        context: Context,
        productGroupEntity: ProductGroupResponse.ProductGroupEntity
    ) {
        LoginJumpUtils.isLoginJump(context) {
            marketViewModel.comboPurchaseCheck(
                PresaleInspectRequest(
                    amount = currentComboCount,
                    skuCode = productGroupEntity.comboCode,
                    goodsTypeEnum = "COMBO"
                )
            ).observeForever { response ->
                response?.response?.let {
                    activityTimesCheck(assembleComboData(productGroupEntity))
                } ?: response?.errorResponse?.let {
                    context.toast(it.errorMessage)
                }
            }
        }
    }

    /**
     * 处理补货提醒
     */
    private fun dealRemindReplenishmentClickStatistics() {
        //埋点处理
        trackLambda("GoodsPageComfirmPopupReplenishButtonClick") {
            buildJsonObject {
                put("GoodsSpuCode", goodsEntity?.spuCode)
                put("GoodsSpuName", goodsEntity?.spuName)
                put("GoodsSkuCode", currentSkuCode)
                put("GoodsSkuName", currentSkuEntity?.skuName)
            }
        }
    }

    /**
     * 到货提醒
     */
    private fun requestRemindReplenishment(context: Context, skuCode: String) {
        dealRemindReplenishmentClickStatistics()
        LoginJumpUtils.isLoginJump(context) {
            if (isSelectAllProperties) {
                shoppingCartViewModel.toastReplenishStock(skuCode, currentSpuCode)
                    .observe(viewLifecycleOwner) { response ->
                        response.response?.let {
                            if (it.data) {
                                context.toast("已订阅到货提醒")
                            } else {
                                context.toast("已订阅到货提醒")
                            }
                            onDismissDialog()
                        } ?: response.errorResponse?.let {
                            context.toast(it.errorMessage)
                        }
                    }
            } else {
                context.toast("请选择规格")
            }
        }
    }

    /**
     * 领取优惠券
     */
    private fun getCoupons(context: Context, presaleId: String? = null, goodsEntity: GoodsEntity?) {
        if (baseCouponCodes.isNotEmpty() && binding?.libMarketDialogProductDetailSureButton?.text.toString() == "领券购买") {
            val params = ReceiveCouponRequest(baseCouponCodes)
            orderViewModel.bastReceiveCoupon(params).observe(viewLifecycleOwner) {
                it.response?.let {
                    doPurchase(context = context, presaleId = presaleId, goodsEntity = goodsEntity)
                    context.toast("已成功为您领取优惠券")
                } ?: it.errorResponse?.let { response ->
                    context.toast(response.errorMessage)
                }
                baseCouponCodes.clear()
                binding?.libMarketDialogProductDetailSureButton?.text = "确定"
            }
        } else {
            doPurchase(context = context, goodsEntity = goodsEntity)
        }
    }

    /**
     * 购买
     */
    private fun doPurchase(context: Context, presaleId: String? = null, goodsEntity: GoodsEntity?) {
        LoginJumpUtils.isLoginJump(context) {
            if (isSelectAllProperties) {
                if (goodsEntity?.spuPublishStatus == 0) {
                    context.toast("商品已下架")
                    onDismissDialog()
                } else {
                    requestProductControlStatus(goodsEntity) { productList ->
                        requestProductPurchaseLimit(
                            count = if (0 == currentCount) 1 else currentCount,
                            skuCode = currentSkuCode,
                            presaleId = currentSkuEntity?.presaleId ?: ""
                        ) {
                            activityTimesCheck(productList, presaleId)
                        }
                    }
                }
            } else {
                context.toast("请选择规格")
            }
        }
    }

    /**
     * 检查活动次数
     */
    private fun activityTimesCheck(
        productBeans: ArrayList<ProductBean>,
        presaleId: String? = null,
    ) {
        val checkBean = goodsActivityListResponse?.data?.activityInfoCheckResponses?.find { entity ->
            entity.activityCode == selectGoodsActivityEntity?.activityCode
        }
        if (checkBean != null) {
            showActivityTimesCheck(mutableListOf(checkBean), productBeans, presaleId)
        } else {
            jumpConfirmOrder(productBeans, presaleId)
        }
    }

    /**
     * 显示活动不足内容
     */
    private fun showActivityTimesCheck(
        data: MutableList<GoodsActivityListResponse.ActivityInfoCheckBean>,
        productBeans: ArrayList<ProductBean>,
        presaleId: String? = null,
    ) {
        val hintList = mutableListOf<String>()
        data.forEach { dataBean ->
            hintList.add("“${dataBean.visibleName}”，还可参与${dataBean.userCanJoinAmount}次")
        }
        showActivityInsufficient(
            hintList = hintList,
            mFragmentManager = childFragmentManager,
        ) {
            if (it) {
                jumpConfirmOrder(productBeans, presaleId)
            }
        }
    }

    /**
     * 跳转订单确认
     */
    private fun jumpConfirmOrder(productBeans: ArrayList<ProductBean>, presaleId: String? = null) {
        val aRouter = ARouter.getInstance()
            .build(Router.ActivityScope.confirmOrderNewAct)
            .withParcelableArrayList(CommonConstant.BundleKey.PARCELABLE_JSON, productBeans)
        presaleId?.let { it1 ->
            aRouter.withString(CommonConstant.BundleKey.PRESALE_ID, it1)
        }
        if (dialogEntrance == IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE) {
            /* 去兑换 */
            selectGoodsActivityEntity?.let { it1 ->
                aRouter.withParcelable(CommonConstant.BundleKey.GOODS_ACTIVITY, it1)
            }
            aRouter.withInt(CommonConstant.BundleKey.CONFIRM_FROM, 3)
        }
        val address = Poseidon.getObject(CommonConstant.SpKey.SHIPPING_ADDRESS, UserAddressListResponseX.DataBean::class.java)
        address?.addressId?.let { it1 ->
            aRouter.withString(CommonConstant.BundleKey.ADDRESS_ID, it1)
        }
        aRouter.navigation()
        onDismissDialog()
    }

    /**
     * 请求商品管控状态
     */
    private inline fun requestProductControlStatus(
        goodsEntity: GoodsEntity?,
        crossinline block: (productList: ArrayList<ProductBean>) -> Unit
    ) {
        val productList = assembleSkuCodeList(goodsEntity)
        val productSkuCodeList = productList.filter { !it.isGift }.pick { it.skuId }
        shoppingCartViewModel.queryControlStatus2ShoppingCart(
            ShoppingCartControlStatusRequest(
                goodsSkuList = productSkuCodeList
            )
        ).observe(viewLifecycleOwner) { response ->
            response.response?.let {
                block(productList)
            } ?: response.errorResponse?.let {
                context?.toast(it.errorMessage)
            }
        }
    }

    /**
     * 拼接赠品
     */
    private fun assembleSkuCodeList(goodsEntity: GoodsEntity?): ArrayList<ProductBean> {
        val productList = arrayListOf<ProductBean>()
        val productBean = ProductBean(
            spuCode = currentSpuCode,
            appShowName = goodsEntity?.spuName ?: "",
            isAdvanceSale = currentSkuEntity?.advanceSale != 0,
            skuId = currentSkuEntity?.skuCode ?: "",
            skuName = currentSkuEntity?.aggregateName?.ifEmpty { currentSkuEntity?.skuName }
                ?: "",
            imgUrl = currentSkuEntity?.imgUrl ?: "",
            spuType = currentSkuEntity?.spuType,
            pressInfo = currentSkuEntity?.pressInfo?.pressName?.let {
                PressEntity(pressName = it)
            },
            quantity = if (0 == currentCount) 1 else currentCount,
            stockAmount = currentSkuEntity?.stockAmount ?: 0,
            authorAdapter = currentSkuEntity?.authorAdapter ?: arrayListOf(),
            activityCode = if (
                (selectGoodsActivityEntity?.conditionActivityType == "REACH_GIFT" ||
                        selectGoodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT") &&
                (selectGoodsActivityEntity?.selectedGoods?.size ?: 0) <= 0
            ) {
                /*如果选中活动为满赠或每满赠且未选择赠品，就移除活动code*/
                ""
            } else {
                selectGoodsActivityEntity?.activityCode ?: ""
            },
            giftsSkuCodes = selectGoodsActivityEntity?.selectedGoodsSkuIdsLocal,
            goodsType = 1,
        )
        productBean.skuProperty = currentSkuEntity?.primaryProperty
        productBean.price = currentSkuEntity?.salePrice.toString()
        productBean.standardPrice = currentSkuEntity?.standardPrice.toString()
        productList.add(productBean)
        selectGoodsActivityEntity?.selectedGoods?.forEach { gift ->
            val giftsBean = ProductBean(
                activityCode = selectGoodsActivityEntity?.activityCode ?: "",
                spuCode = gift.spuCode,
                appShowName = gift.appShowName,
                skuCode = gift.skuCode,
                skuId = gift.skuCode,
                skuName = gift.skuName ?: "",
                imgUrl = gift.imgUrl ?: "",
                recommendAmount = gift.recommendAmount,
                stockAmount = gift.stockAmount,
                authorAdapter = gift.authorAdapter,
                giftTypeEnum = gift.giftTypeEnum ?: "REAL_GIFT",
                goodsType = 3,
                isGift = true,
            )
            productList.add(giftsBean)
        }
        return productList
    }

    /**
     * 查询商品购买限制
     */
    private inline fun requestProductPurchaseLimit(
        count: Int,
        skuCode: String,
        presaleId: String,
        crossinline block: () -> Unit
    ) {
        if (isClose) {
            return
        }
        val goodsList = mutableListOf<PurchaseInspectRequest.Bean>()
        // 正常商品
        goodsList.add(
            PurchaseInspectRequest.Bean(
                amount = count,
                skuCode = skuCode,
                presaleId = presaleId,
                baseGoods = true,
            )
        )
        if (selectGoodsActivityEntity?.conditionActivityType == "REACH_GIFT" ||
            selectGoodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT"
        ) {
            selectGoodsActivityEntity?.selectedGoods?.forEach { entity ->
                if (entity.giftTypeEnum == "REAL_GIFT") {
                    goodsList.add(
                        PurchaseInspectRequest.Bean(
                            amount = entity.recommendAmount,
                            skuCode = entity.skuCode,
                            baseGoods = false,
                        )
                    )
                }
            }
        }
        productViewModel.purchaseInspect(PurchaseInspectRequest(orderGoodsDetailList = goodsList))
            .observe(viewLifecycleOwner) { response ->
                response.response?.let {
                    if (true == it.data?.quantityOutOfLimitList?.isEmpty() && true == it.data?.stockOutOfLimitList?.isEmpty()) {
                        block()
                    } else {
                        if (true == it.data?.quantityOutOfLimitList?.isNotEmpty()) {
                            context?.toast("已超过限购数量")
                        } else {
                            context?.toast("数量超过库存范围")
                        }
                    }
                } ?: response.errorResponse?.let {
                    when (it.errorType) {
                        200102 -> {
                            dismissAllowingStateLoss()
                        }

                        200103, 200104 -> {
                            loadData()
                        }

                        200106 -> {
                            dismissAllowingStateLoss()
                        }

                        else -> {

                        }
                    }
                    context?.toast(it.errorMessage)
                }
            }
    }

    private var isActive = true

    private fun onDismissDialog() {
        isActive = false
        dismiss()
        sendSwitchEvent()
    }

    override fun onDismiss(dialog: DialogInterface) {
        if (isActive) {
            sendSwitchEvent()
        }
        config.onCancelListener.invoke()
        super.onDismiss(dialog)
    }

    private fun sendSwitchEvent() {
        if (config.productUUID.isNotEmpty()) {
            EventBus.getDefault()
                .post(
                    ProductPropertiesSwitchEvent(
                        newSkuCode = currentSkuCode,
                        newSpuCode = currentSpuCode,
                        newSpuType = currentSpuType,
                        primaryProperty = "",
                        uuid = config.productUUID
                    )
                )
        }
    }

    /**********************************************所有优化后的逻辑*************************************************/

    private var presenter: Contract.Presenter? = null

    private fun initView() {
        // 普通规格选择器
        binding?.libMarketDialogProductDetailPropertiesSelectView?.apply {
            setOnItemSelectListener { s, s2, s3, i, skuEntity ->
                presenter?.propertiesSelectCallBack(s, s2, s3, i, skuEntity)
            }
        }
        // 组合商品选择器
        binding?.libMarketDialogProductDetailComboProductWidget?.apply {
            setOnItemCheckListener { isCheck, productGroupEntity ->
                presenter?.comboPropertiesSelectCallBack(isCheck, productGroupEntity)
            }
        }
        binding?.libMarketDialogProductDetailStepView?.apply {
            setOnCounterListener(
                onActiveEdit = { count, active ->
                    presenter?.productCounterCallBack(count, active)
                }
            )
        }
        // 普通商品立即购买按钮
        binding?.libMarketDialogProductDetailSureButton?.apply {
            setRepeatClickListener {
                presenter?.clickBuyNowButtonCallBack()
            }
        }
    }

    override fun setComboProductVisible(visible: Int) {
        binding?.libMarketDialogProductDetailComboProductInfo?.apply {
            visibility = visible
        }
    }

    override fun setComboProductData(productGroupEntity: ProductGroupResponse.ProductGroupEntity) {
        binding?.libMarketDialogProductDetailComboProductInfo?.apply {
            setData(productGroupEntity)
        }
    }

    override fun setNormalProductVisible(visible: Int) {
        binding?.libMarketDialogProductDetailProductInfo?.apply {
            visibility = visible
        }
    }

    override fun setNormalProductData(
        skuEntity: SkuEntity?,
        goodsEntity: GoodsEntity?,
        selectPropertyTips: String?,
        comboList: ArrayList<ProductGroupResponse.ProductGroupEntity>?
    ) {
        binding?.libMarketDialogProductDetailProductInfo?.apply {
            skuEntity?.let { setData(it, goodsEntity = goodsEntity) }
        }
    }

    override fun setPropertiesSelectData(goodsEntity: GoodsEntity, defaultSelectSkuCode: String) {
        binding?.libMarketDialogProductDetailPropertiesSelectView?.apply {
            setData(goodsEntity, defaultSelectSkuCode)
        }
    }

    override fun setComboSelectData(arrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>) {
        binding?.libMarketDialogProductDetailComboProductWidget?.apply {
            setData(arrayList)
        }
    }

    override fun resetComboSelectData(arrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>) {
        binding?.libMarketDialogProductDetailComboProductWidget?.apply {
            reset(arrayList)
        }
    }

    override fun setProductCounterData(minCount: Int?, maxCount: Int?, currentCount: Int?, visible: Int?) {
        binding?.libMarketDialogProductDetailStepView?.apply {
            minCount?.let { setMin(it) }
            maxCount?.let { setMax(it) }
            currentCount?.let { text(it) }
        }
    }

    override fun isProductCounterNotify(isNotify: Boolean) {
        binding?.libMarketDialogProductDetailStepView?.setNotify(isNotify)
    }

    override fun enableProductCounterEditor(enableEditor: Boolean) {
        binding?.libMarketDialogProductDetailStepView?.enableEditor(enableEditor)
    }

    override fun setComboCounterData(minCount: Int?, maxCount: Int?, currentCount: Int?) {
        binding?.libMarketDialogProductDetailComboStepView?.apply {
            minCount?.let { setMin(it) }
            maxCount?.let { setMax(it) }
            currentCount?.let { text(it) }
        }
    }

    override fun isComboCounterNotify(isNotify: Boolean) {
        binding?.libMarketDialogProductDetailComboStepView?.setNotify(isNotify)
    }

    override fun enableComboCounterEditor(enableEditor: Boolean) {
        binding?.libMarketDialogProductDetailComboStepView?.enableEditor(enableEditor)
    }

    override fun setProductTipStyleOneVisible(visible: Int) {
        binding?.libMarketDialogProductDetailTips?.visibility = visible
    }

    override fun setProductTipStyleTwoVisible(visible: Int, contentStr: String?) {
        binding?.libMarketDialogProductDetailTipsTwo?.visibility = visible
    }

    override fun setAddShoppingCartButtonVisible(visible: Int) {
        binding?.libMarketDialogProductDetailAddShoppingCartButton?.visibility = visible
    }

    override fun setBuyNowButtonVisible(visible: Int) {
        binding?.libMarketDialogProductDetailSureButton?.visibility = visible
    }

    override fun setBuyNowButtonStyle(textStr: String?, textColor: Int?, backGroundColor: Int?, isEnabled: Boolean?) {
        binding?.libMarketDialogProductDetailSureButton?.apply {
            textStr?.let { text = it }
            textColor?.let { setTextColor(it) }
            backGroundColor?.let { setBackgroundColor(it) }
            isEnabled?.let { setEnabled(it) }
        }
    }

    override fun setComboAddShoppingAndBuyButtonVisible(visible: Int) {
        binding?.libMarketDialogProductDetailComboButtons?.visibility = visible
    }

    override fun dismissDialog() {
        onDismissDialog()
    }

    override fun showToast(content: String) {
        context?.toast(content)
    }

    override fun judgmentLoginAndBack(isJumpLogin: Boolean): Boolean {
        return context?.let { LoginJumpUtils.isLoginJump(it, isJumpLogin) } == true
    }
}