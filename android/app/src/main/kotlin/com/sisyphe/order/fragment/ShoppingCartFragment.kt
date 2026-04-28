package com.sisyphe.order.fragment

import android.os.Bundle
import android.text.Html
import android.text.Html.FROM_HTML_MODE_LEGACY
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.core.text.buildSpannedString
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.ErrorResponse
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.viewModel.AddressViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnRefreshLoadMoreListener
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.ClickUnicornNavigatorItemSelfToRefreshShoppingCartEvent
import com.sisyphe.framework.event.LoginOutEvent
import com.sisyphe.framework.event.LoginUserSuccessEvent
import com.sisyphe.framework.event.RefreshShoppingCartCountEvent
import com.sisyphe.framework.event.ShoppingCartAdapterFinishEvent
import com.sisyphe.framework.event.ShoppingCartOfNewAddEvent
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.showActivityInsufficient
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.entity.shoppingcart.CalculatorBean
import com.sisyphe.gaea.entity.shoppingcart.GroupEntity
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.entity.shoppingcart.ShoppingCartEntity
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.PurchaseInspectRequest
import com.sisyphe.gaea.pojo.request.RecommendProductPagingRequest
import com.sisyphe.gaea.pojo.request.ShoppingCartControlStatusRequest
import com.sisyphe.gaea.pojo.response.ProductsToShoppingCartResponse
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnCancelListener
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnSwitchPropertiesListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentBinding
import com.sisyphe.order.activity.shopping.ActionType
import com.sisyphe.order.activity.shopping.bean.CombinationFootStyle
import com.sisyphe.order.activity.shopping.bean.CombinationHeadStyle
import com.sisyphe.order.activity.shopping.bean.GiftGoodsStyle
import com.sisyphe.order.activity.shopping.bean.GroupGoodsEntity
import com.sisyphe.order.activity.shopping.bean.NormalGoodsStyle
import com.sisyphe.order.activity.shopping.bean.ShopBean
import com.sisyphe.order.activity.shopping.communal.bean.CartItemBean
import com.sisyphe.order.activity.shopping.communal.bean.ICartItem
import com.sisyphe.order.activity.shopping.dialog.ShippingAddressDialog
import com.sisyphe.order.activity.shopping.listener.SimpleToShoppingCartItemListener
import com.sisyphe.order.activity.view.ActivityPreferentialDialog
import com.sisyphe.order.dialog.GiftSelectDialog
import com.sisyphe.order.dialog.ShoppingCart2StockDialog
import com.sisyphe.order.event.CancelDelDialogEvent
import com.sisyphe.order.event.PayResultEvent
import com.sisyphe.order.fragment.shopping.adapter.ShoppingCartAdapter
import com.sisyphe.read.event.AddShoppingCartSuccessEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.internal.managers.ViewComponentManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONArray
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Route(path = Router.FragmentScope.shoppingCartFragment, name = "购物车")
@AndroidEntryPoint
class ShoppingCartFragment : Fragment(), SimpleToShoppingCartItemListener {

    private var binding: LibOrderShoppingCartFragmentBinding? = null

    @Autowired(name = CommonConstant.FragmentKey.IS_IN_ACTIVITY)
    @JvmField
    var isInActivity: Boolean = false

    @Autowired(name = Glue.productDetailDialog)
    lateinit var skuBottomSheetGlue: IProductDetailDialogGlue

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private val addressViewModel: AddressViewModel by viewModels()

    private val shoppingCartAdapter by lazy {
        ShoppingCartAdapter(requireContext(), childFragmentManager)
    }

    private val shoppingCartDiscountViewModel: ShoppingCartDiscountViewModel by viewModels()

    /**
     * 是否处于编辑状态
     */
    private var isEditing = false

    /**
     * 是否新加入购物车
     */
    private var isNewAddShoppingCart = false

    /**
     * 是否删除购物车
     */
    private var isDelShoppingCart = false

    /**
     * 是否允许监听到adapter数据状态改变时作出允许事件响应动作
     */
    private var onlyAllowShoppingChangeData = true

    /**
     * 限制adapter数据切换时间
     */
    private var lastSystemTimeMillisToAdapterDataObserver = 0L

    /**
     * 推荐数据请求状态
     */
    private var recommendRequestStatus = false

    /**
     * 购物车数据请求状态
     */
    private var shoppingRequestStatus = false

    /**
     * 当前购物车数据
     */
    private var shoppingCartEntity: ShoppingCartEntity? = null


    /**************************************推荐位分页数据*********************************************/
    private var countPageNum = 1

    private val recommendRequest by lazy {
        RecommendProductPagingRequest(ranPageNum(), 12)
    }

    private fun ranPageNum(): Int {
        val max = 30
        val min = 1
        return (Math.random() * (max - min) + min).roundToInt()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderShoppingCartFragmentBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)

        shoppingCartAdapter.sourceName = "购物车页"

        initShoppingCartToProduct()
        judgeActivityOrFragment()
        setClickListener()

        initSmartRefresh()
        requestRefresh(false)
        initFailedStatus()
        setFailedStatus()
        getDefaultAddress()
        trackLambda("CartPageView")

        binding?.fragmentShoppingCartBottomSheetComposeView?.apply {
            setContent {
                ShoppingCartDiscountComponent(shoppingCartDiscountViewModel = shoppingCartDiscountViewModel) {
                    binding?.fragmentShoppingCartBottomSheetComposeView?.visibility = View.GONE
                    requireActivity().setStatusBarColor(android.R.color.white)
                    requireActivity().statusBarLightModeFullScreen()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
    }

    override fun onPause() {
        super.onPause()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    @Suppress("Unused")
    fun onEven(event: Any) {
        when (event) {
            is PayResultEvent -> {
                if (!event.isRun) {
                    event.isRun = true
                    // 支付完成，更新购物车列表（是否收到删除商品）
                    val productBeans = event.productBeans ?: mutableListOf()
                    requestShoppingCartDel(productBeans)
                }
            }

            is CancelDelDialogEvent -> {
                var mantle = false
                val productBeans = shoppingCartAdapter.getAllProducts()
                productBeans.forEach {
                    if (it.isMantle) {
                        mantle = true
                    }
                }
                if (mantle && !isTouchPointInView(event.x, event.y)) {
                    productBeans.forEach {
                        it.isMantle = false
                    }
                    shoppingCartAdapter.notifyDataSetChanged()
                }
            }

            is LoginUserSuccessEvent -> {
                requestRefresh(false)
            }

            is ShoppingCartAdapterFinishEvent -> {
                //锚点
                val pointCode = event.pointCode
                when {
                    isNewAddShoppingCart -> {
                        //新加入购物车，购物车置顶
                        rollBackTop()
                        //使用完数据后重置
                        addShoppingCartStatus(false)
                    }

                    shoppingCartAdapter.getShoppingItemCount() == 0 -> {
                        //删除全部需要滚动到顶部（有效无效数据均不存在）
                        rollBackTop()
                        //使用完数据后重置
                        delShoppingCartStatus(false)
                    }

                    shoppingCartAdapter.getAllValidProducts().size == 0 -> {
                        //删除全部需要滚动到顶部（所有有效数据被删除，但存在无效数据）
                        rollBackTop()
                        //使用完数据后重置
                        delShoppingCartStatus(false)
                    }

                    else -> {
                        // 锚点数据滚动,滚动到指定位置
                        pointCode?.let { code -> pointPosition(code) }
                    }
                }
            }

            is ShoppingCartOfNewAddEvent -> {
                addShoppingCartStatus(event.isNewAdd)
            }

            is ClickUnicornNavigatorItemSelfToRefreshShoppingCartEvent -> {
                binding?.libOrderFragmentShoppingCartSmartRefresh?.autoRefresh()
            }

            is AddShoppingCartSuccessEvent -> {
                requestRefresh(false)
            }
        }
    }

    private fun rollBackTop() {
        val recyclerView = binding?.libOrderActivityShoppingCartRecyclerView
        recyclerView?.post { recyclerView.scrollToPosition(0) }
    }

    private fun addShoppingCartStatus(status: Boolean) {
        isNewAddShoppingCart = status
        shoppingCartAdapter.setNewAddShoppingCart(status)
    }

    private fun delShoppingCartStatus(status: Boolean) {
        isDelShoppingCart = status
        shoppingCartAdapter.setDelShoppingCart(status)
    }

    /**
     * (x,y)是否在view的区域内
     */
    private fun isTouchPointInView(x: Int, y: Int): Boolean {
        var isTouchRange = false
        val mantleBeans = shoppingCartAdapter.mantleBeans
        if (mantleBeans.size == 0) {
            return false
        }
        mantleBeans.forEach {
            val mLeft = it.left
            val mTop = it.top
            val mRight = it.right
            val mBottom = it.bottom
            if (y in mTop..mBottom && x >= mLeft && x <= mRight) {
                isTouchRange = true
            }
        }
        return isTouchRange
    }

    override fun loading(isLoading: Boolean) {
        if (isLoading) {
            binding?.libOrderActivityLoading?.visibility = View.VISIBLE
            binding?.libOrderActivityLoading?.setAnimation("book_flipping_green.json")
            binding?.libOrderActivityLoading?.repeatCount = Animation.INFINITE
            binding?.libOrderActivityLoading?.playAnimation()
        } else if (!shoppingRequestStatus && !recommendRequestStatus) {
            binding?.libOrderActivityLoading?.pauseAnimation()
            binding?.libOrderActivityLoading?.visibility = View.GONE
        }
    }

    /**
     * 判断是Activity还是Fragment
     */
    private fun judgeActivityOrFragment() {
        when {
            isInActivity -> {
                binding?.libOrderActivityTitleBarBack?.visibility = View.VISIBLE
            }

            else -> {
                binding?.libOrderActivityTitleBarBack?.visibility = View.GONE
            }
        }
    }

    /**
     * 提示还有几件未选中的商品可选
     */
    private fun dealUnSelNotifyCount(): Int {
        val products = shoppingCartAdapter.getNormalProducts()
        var count = 0
        products.forEach {
            if ((it.available && it.isInvalid && it.spuType == 3) || (it.goodsAggAvailable && it.isInvalid && it.spuType == 1)) {
                count += 1
            }
        }
        return count
    }

    /**
     * 显示未选中可选商品提示
     */
    private fun showNotifyUnSelect(isAllSelect: Boolean, msg: String) {
        if (!isAllSelect || isEditing) {
            binding?.libOrderActivityUnSelectNotifyBar?.visibility = View.GONE
            return
        }

        binding?.libOrderActivityUnSelectNotifyBarClose?.setOnClickListener {
            binding?.libOrderActivityUnSelectNotifyBar?.visibility = View.GONE
        }
        binding?.libOrderActivityUnSelectNotifyBar?.visibility = View.VISIBLE

        binding?.libOrderActivityUnSelectNotifyBarContent?.text = msg
    }

    /**
     * 初始化购物车商品列表控件
     */
    private fun initShoppingCartToProduct() {
        binding?.libOrderActivityNotifyBar?.text = Html.fromHtml("商品满 <font color='#C50000'>99</font> 元包邮", FROM_HTML_MODE_LEGACY)
        val layoutManager = GridLayoutManager(context, 3)
        with(binding?.libOrderActivityShoppingCartRecyclerView) {
            this?.setHasFixedSize(true)
            this?.layoutManager = layoutManager
            this?.adapter = shoppingCartAdapter.apply {
                setOnGiftDialogClickListener { goodsType, skuCode, giftProductInfo ->
                    GiftSelectDialog().apply {
                        arguments = Bundle().apply {
                            putString("goodsType", goodsType)
                            putParcelable("giftProductInfo", giftProductInfo)
                            putString("skuCode", skuCode)
                        }
                    }.open(childFragmentManager)
                }
            }
            (this?.itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
        }
        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return shoppingCartAdapter.isFullRow(position = position)
            }
        }

        shoppingCartAdapter.setCanCollapsing(false)
        shoppingCartAdapter.setCanAutoCheck(false)

        shoppingCartAdapter.registerAdapterDataObserver(object : RecyclerView.AdapterDataObserver() {
            override fun onChanged() {
                super.onChanged()
                //去掉2秒内频繁刷新购物车，导致数据波动引起内部事件循环执行问题
                val currentTimeMillis = System.currentTimeMillis()
                val diffTime = currentTimeMillis - lastSystemTimeMillisToAdapterDataObserver
                if (diffTime < 2 * 1000) {
                    return
                }
                lastSystemTimeMillisToAdapterDataObserver = currentTimeMillis
                //是否开启允许加载完数据通知锚点行为（仅在购物车部分数据改变时被允许）
                if (onlyAllowShoppingChangeData) {
                    shoppingCartAdapter.setAllowLoadDataFinishEvent(true)
                }
                onlyAllowShoppingChangeData = true
            }
        })
    }

    //初始化刷新加载更多控件
    private fun initSmartRefresh() {
        binding?.libOrderFragmentShoppingCartSmartRefresh?.setOnRefreshLoadMoreListener(
            object : OnRefreshLoadMoreListener {
                override fun onRefresh(refreshLayout: RefreshLayout) {
                    binding?.libOrderFragmentShoppingCartSmartRefresh?.setEnableLoadMore(true)
                    recommendRequest.pageNum = ranPageNum()
                    countPageNum = 1
                    requestRefresh(true)
                }

                override fun onLoadMore(refreshLayout: RefreshLayout) {
                    onlyAllowShoppingChangeData = false
                    requestOtherToPagingProduct()
                }
            })
    }


    private fun initFailedStatus() {
        val drawable = ResourcesCompat.getDrawable(resources, R.mipmap.lib_order_shopping_cart_empty, null)
        binding?.libOrderFragmentShoppingCartFail?.setFailedNetIco(drawable)
        binding?.libOrderFragmentShoppingCartFail?.setFailedNetTips("网络不可用，请稍后再试")
        binding?.libOrderFragmentShoppingCartFail?.setFailedDataIco(drawable)
        binding?.libOrderFragmentShoppingCartFail?.setFailedDataTips("购物车是空的，再去逛逛吧")
        binding?.libOrderFragmentShoppingCartFail?.setRefreshShow(true)
        binding?.libOrderFragmentShoppingCartFail?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestRefresh(false)
            }
        })
    }

    private fun requestRefresh(isDropRefresh: Boolean) {
        if (requireContext().networkAvailable()) {
            requestShoppingCartProduct(null, isDropRefresh)
            doRecommendFixedProducts()
        } else {
            binding?.libOrderFragmentShoppingCartSmartRefresh?.finishRefresh()
            setFailedStatus()
            requireContext().toast("网络不可用，请稍后再试")
        }
    }

    /**
     * 设置页面状态
     */
    private fun setFailedStatus() {
        if (requireContext().networkAvailable()) {
            if (shoppingCartAdapter.itemCount == 0) {
                binding?.libOrderFragmentShoppingCartFail?.setFailedType(FailedView.FAILED_NORMAL)
                binding?.libOrderActivityTitleBarManager?.visibility = View.INVISIBLE
            } else {
                binding?.libOrderFragmentShoppingCartFail?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            binding?.libOrderFragmentShoppingCartFail?.setFailedType(FailedView.V2_NET_FAIL)
            binding?.libOrderActivityTitleBarManager?.visibility = View.VISIBLE
            requireContext().toast("网络不可用，请稍后再试")
        }
    }

    /**
     *  设置整个页面点击事件监听
     */
    private fun setClickListener() {
        binding?.libOrderActivityTitleBarBack?.setRepeatClickListener {
            //返回
            val mContext = context
            if (mContext is ViewComponentManager.FragmentContextWrapper) {
                ((mContext.baseContext) as AppCompatActivity).finish()
            } else {
                (context as AppCompatActivity).finish()
            }
        }

        binding?.libOrderActivityTitleBarManager?.setRepeatClickListener {
            //管理
            dealManager(false)
        }
        /* 配送地址 */
        binding?.libOrderFragmentShoppingCartAddressCl?.setRepeatClickListener {
            showChoiceAddress()
        }
        binding?.libOrderActivitySettlementBarSelectAll?.setRepeatClickListener {
            //全选
            val productBeans = shoppingCartAdapter.getNormalProducts()
            val chooseStatus = binding?.libOrderActivitySettlementBarSelectAll?.isSelected ?: false
            binding?.libOrderActivitySettlementBarSelectAll?.isSelected = !chooseStatus
            requestShoppingCartChooseStatus(productBeans, !chooseStatus)

            if (chooseStatus) {
                if (View.VISIBLE == binding?.fragmentShoppingCartBottomSheetComposeView?.visibility) {
                    showDiscountDialog()
                }
            }
        }
        binding?.libOrderActivitySettlementBarManagerDel?.setRepeatClickListener {
            // 删除勾选商品
            val delProductBeans = getSelectProducts()
            if (delProductBeans.size == 0) {
                Toast.makeText(context, "请勾选你要删除的商品", Toast.LENGTH_SHORT).show()
            } else {
                //删除
                delNotify(
                    productBeans = delProductBeans,
                    msg = "确认将${delProductBeans.size}个商品删除？"
                )
            }
        }
        binding?.libOrderActivitySettlementBarMoneyTotalSettlement?.setRepeatClickListener {
            //去结算
            requestShoppingCartProduct(null, isDropRefresh = false, isSettlement = true)
        }

        binding?.libOrderActivitySettlementBarMoneyTotalBar?.setRepeatClickListener {
            if (View.VISIBLE == binding?.libOrderActivitySettlementBarDiscount?.visibility) {
                showDiscountDialog()
            }
        }

        shoppingCartAdapter.setOnItemListener(this)
    }

    /**
     * 删除提示
     */
    private fun delNotify(productBeans: MutableList<ProductBean>, msg: String) {
        showNormalDialog(
            contentStr = msg,
            cancelStr = "再想想",
            confirmStr = "删除",
            mFragmentManager = childFragmentManager
        ) {
            if (it) {
                requestShoppingCartDel(productBeans)
            }
        }
    }

    /**
     * 处理管理逻辑
     */
    private fun dealManager(isUpdate: Boolean) {
        isEditing = when {
            shoppingCartAdapter.itemCount == 0 -> {
                false
            }

            isUpdate -> {
                return
            }

            else -> {
                !isEditing
            }
        }
        binding?.libOrderActivityTitleBarManager?.apply {
            text = getString(if (isEditing) R.string.lib_order_shopping_cart_title_manager_done else R.string.lib_order_shopping_cart_title_manager)
        }
        if (isEditing) {
            binding?.libOrderActivitySettlementBarMoneyTotalBar?.visibility = View.GONE
            binding?.libOrderActivitySettlementBarMoneyTotalSettlement?.visibility = View.GONE
            binding?.libOrderActivitySettlementBarManagerDel?.visibility = View.VISIBLE
        } else {
            binding?.libOrderActivitySettlementBarMoneyTotalBar?.visibility = View.VISIBLE
            binding?.libOrderActivitySettlementBarMoneyTotalSettlement?.visibility = View.VISIBLE
            binding?.libOrderActivitySettlementBarManagerDel?.visibility = View.GONE
        }
        showNotifySku()
    }

    /**
     * 选中地址
     */
    private var selAddressEntity: UserAddressListResponseX.DataBean? = null

    /**
     * 选择地址
     */
    private fun showChoiceAddress() {
        val dialog = ShippingAddressDialog(selAddressId = selAddressEntity?.addressId ?: "") {
            selAddressEntity = it
            binding?.libOrderFragmentShoppingCartAddress?.apply {
                text = buildSpannedString {
                    if (it.provinceName.isEmpty()
                        && it.cityName.isEmpty()
                        && it.areaName.isEmpty()
                        && it.address.isEmpty()
                    ) {
                        append("配送至：请点击选择地址")
                    } else {
                        append("配送至：")
                        append(it.provinceName + it.cityName + it.areaName + it.address)
                    }
                }
            }
            requestRefresh(false)
        }
        dialog.show(childFragmentManager, ShippingAddressDialog::class.simpleName)
    }

    /**
     * 获取默认地址
     */
    private fun getDefaultAddress() {
        addressViewModel.userAddress().observe(this.viewLifecycleOwner) {
            it.response?.let { response ->
                selAddressEntity = response.data
                binding?.libOrderFragmentShoppingCartAddress?.apply {
                    text = buildSpannedString {
                        if (selAddressEntity?.provinceName.isNullOrEmpty()
                            && selAddressEntity?.cityName.isNullOrEmpty()
                            && selAddressEntity?.areaName.isNullOrEmpty()
                            && selAddressEntity?.address.isNullOrEmpty()
                        ) {
                            append("配送至：请点击选择地址")
                        } else {
                            append("配送至：")
                            append((selAddressEntity?.provinceName ?: "") + (selAddressEntity?.cityName ?: "") + (selAddressEntity?.areaName ?: "") + (selAddressEntity?.address ?: ""))
                        }
                    }
                }
            }
        }
    }

    /**
     * SKU无库存，单其他SKU有库存是提示（注意在编辑管理状态下不展示）
     */
    private fun showNotifySku() {
        val isAllSelect = binding?.libOrderActivitySettlementBarSelectAll?.isSelected ?: false
        if (dealUnSelNotifyCount() > 0) {
            showNotifyUnSelect(isAllSelect, "有" + dealUnSelNotifyCount().toString() + "件商品尚未选中，请选择商品规格")
        } else {
            binding?.libOrderActivityUnSelectNotifyBar?.visibility = View.GONE
        }
    }

    /**
     * 正常显示数据
     */
    private fun showNormalProducts(response: ProductsToShoppingCartResponse, pointCode: String?) {
        val cartItemBeans = convertShoppingGroup(response)
        shoppingCartAdapter.setPointCode(pointCode)
        //判断是刷新数据还是只更新购物车数据
        shoppingCartAdapter.setShoppingData(cartItemBeans)

        //以下代码临时解决显示问题
        if (shoppingCartAdapter.getNormalProducts().size == 0) {
            binding?.libOrderActivityTitleBarManager?.visibility = View.GONE
            binding?.libOrderActivitySettlementBarSelectAll?.isEnabled = false

            isEditing = false
            binding?.libOrderActivitySettlementBarMoneyTotalBar?.visibility = View.VISIBLE
            binding?.libOrderActivitySettlementBarMoneyTotalSettlement?.visibility = View.VISIBLE
            binding?.libOrderActivitySettlementBarManagerDel?.visibility = View.GONE
            binding?.libOrderActivityTitleBarManager?.text = getString(if (isEditing) R.string.lib_order_shopping_cart_title_manager_done else R.string.lib_order_shopping_cart_title_manager)
        } else {
            binding?.libOrderActivityTitleBarManager?.visibility = View.VISIBLE
            binding?.libOrderActivitySettlementBarSelectAll?.isEnabled = true
        }
    }

    /**
     * 统计非重复有效商品数量
     * 注意：同一个商品数量无论多少只统计为1
     */
    @Deprecated("使用后端提供的接口，不单独做本地计算")
    private fun nonRepeatValidProductCount(productEntities: MutableList<GroupEntity?>): Int {
        var count = 0
        productEntities.forEach { productEntity ->
            val productBeans = productEntity?.cartSkuDTOS ?: mutableListOf()
            val giftProductBeans = productEntity?.giftGoods
            val redeemProductBeans = productEntity?.redeemCartSkuDTOS
            count += productBeans.size
            if (giftProductBeans != null) {
                count += giftProductBeans.size
            }
            if (redeemProductBeans != null) {
                count += redeemProductBeans.size
            }
        }
        return count
    }

    /**
     * 获取选中正常商品
     * 注意:排除无效（下架和缺货和赠品）
     */
    private fun getSelectProducts(): MutableList<ProductBean> {
        val selectProductBeans = mutableListOf<ProductBean>()
        val productBeans = shoppingCartAdapter.getAllProducts()
        productBeans.forEach { productBean ->
            if (!productBean.isInvalid && productBean.chooseStatus == 1 && productBean.goodsType != 3) {
                selectProductBeans.add(productBean)
            }
        }
        return selectProductBeans
    }

    /**
     * 判断是否全选
     * 注意:排除无效（下架和缺货）
     */
    private fun isAllSelectToValidProduct(productEntities: List<GroupEntity>): Boolean {
        val validProductEntities = screenValidProduct(productEntities)
        var count = 0
        validProductEntities.forEach { productEntity ->
            count += productEntity.cartSkuDTOS.size
        }
        var isAll = count != 0
        validProductEntities.forEach { productEntity ->
            val productBeans = productEntity.cartSkuDTOS
            productBeans.forEach { productBean ->
                if (!productBean.isInvalid && productBean.chooseStatus == 0) {
                    isAll = false
                }
            }
        }
        return isAll
    }

    /**
     * 筛选有效的商品
     */
    private fun screenValidProduct(productEntities: List<GroupEntity>): MutableList<GroupEntity> {
        val validProductEntities = mutableListOf<GroupEntity>()
        productEntities.forEach { productEntity ->
            val mGroupEntity = GroupEntity()
            val productBeans = productEntity.cartSkuDTOS
            productBeans.forEach { productBean ->
                if (!productBean.isInvalid) {
                    mGroupEntity.cartSkuDTOS = productBeans
                }
            }
            validProductEntities.add(mGroupEntity)
        }
        return validProductEntities
    }

    private var mCalculatorBean: CalculatorBean? = null

    /**
     * 显示计算价格
     */
    private fun showCalculateAmount(res: ProductsToShoppingCartResponse) {
        val entity = res.data
        val calculatorBean = entity?.cartCalculatorDTO
        mCalculatorBean = calculatorBean
        val products = entity?.skuCodeActivityGroupMobileDTOList ?: mutableListOf()

        val tradeAmount = calculatorBean?.afterDiscountPrice ?: 0.00//应付金额（合计）
        val discountAmount = calculatorBean?.totalDiscountPrice ?: 0.00//优惠金额
        binding?.libOrderActivitySettlementBarMoneyTotalSettlement?.text = "去结算"

        //是否全选
        val isAllSelect = isAllSelectToValidProduct(products)
        binding?.libOrderActivitySettlementBarSelectAll?.isSelected = isAllSelect

        binding?.libOrderActivitySettlementBarMoneyTotal?.text = String.format(Locale.CHINA, "%.2f", tradeAmount)
        binding?.libOrderActivitySettlementBarMoneyTotalDiscountMoney?.text = String.format(Locale.CHINA, "%.2f", discountAmount)
        binding?.libOrderActivitySettlementBarDiscount?.tag = calculatorBean

        // 购物车结算栏优化
//        calculatorBean?.let { mDiscountDialog?.update(it, isAllSelect) }

//        shoppingCartDiscountViewModel.updateCalculatorBean(calculatorBean = calculatorBean)
//        shoppingCartDiscountViewModel.isSelectAll(selectAll = isAllSelect)

        if (discountAmount == 0.00) {
            binding?.libOrderActivitySettlementBarDiscount?.visibility = View.GONE
        } else {
            binding?.libOrderActivitySettlementBarDiscount?.visibility = View.VISIBLE
        }
        if (entity?.freightTips.isNullOrEmpty()) {
            binding?.libOrderActivityNotifyBar?.visibility = View.GONE
        } else {
            binding?.libOrderActivityNotifyBar?.apply {
                visibility = View.VISIBLE
                text = entity?.freightTips
            }
        }
        showNotifySku()
    }

    /**
     * 优惠信息弹窗
     */
    private fun showDiscountDialog() {
        if (View.VISIBLE == binding?.fragmentShoppingCartBottomSheetComposeView?.visibility) {
            shoppingCartDiscountViewModel.isDiscountDialogVisible.value = false

            lifecycleScope.launch(Dispatchers.IO) {
                delay(150)
                withContext(Dispatchers.Main) {
                    requireActivity().setStatusBarColor(android.R.color.white)
                    requireActivity().statusBarLightModeFullScreen()
                    binding?.fragmentShoppingCartBottomSheetComposeView?.visibility = View.GONE
                }
            }
        } else {
            /* 打开弹窗 */
            requireActivity().setStatusBarColor(R.color.color_000000_45)
            requireActivity().statusBarDarkModeFullScreen()
            binding?.fragmentShoppingCartBottomSheetComposeView?.visibility = View.VISIBLE

            var calculatorBean = CalculatorBean()
            binding?.libOrderActivitySettlementBarDiscount?.tag?.let {
                calculatorBean = it as CalculatorBean
            }

            shoppingCartDiscountViewModel.updateCalculatorBean(calculatorBean = calculatorBean)

            shoppingCartDiscountViewModel.isDiscountDialogVisible.value = true
        }
    }

    /**
     * 去结算
     */
    private fun commitOrder() {
        val chooseBeans = shoppingCartAdapter.getAllProducts().filter { entity ->
            (3 != entity.goodsType && 4 != entity.goodsType && !entity.isInvalid && 1 == entity.chooseStatus)
                    || ((3 == entity.goodsType || 4 == entity.goodsType) && 1 == entity.chooseStatus)
        }
        // 过滤正常商品
        val normalBeans = chooseBeans.filter { entity ->
            !entity.isInvalid && 1 == entity.chooseStatus && (1 == entity.goodsType || 5 == entity.goodsType)
        }
        // 移除未勾选正常商品的赠品
        val commitBeans = chooseBeans.toMutableList()
        commitBeans.removeAll { entity -> normalBeans.none { entity1 -> entity1.activityCode == entity.activityCode } }
        // 如果选中活动为满赠或每满赠且未选择赠品，就移除活动code
        commitBeans.forEach {
            if (
                (it.currentGoodsActivityDTO?.conditionActivityType == "REACH_GIFT" || it.currentGoodsActivityDTO?.conditionActivityType == "EACH_REACH_GIFT")
                && ((commitBeans.filter { entity -> entity.goodsType != 1 && entity.activityCode == it.activityCode }.size) <= 0)
            ) {
                /*如果选中活动为满赠或每满赠且未选择赠品，就移除活动code*/
                it.activityCode = ""
            }
        }
        val productBeans = arrayListOf(*commitBeans.toTypedArray())
        if (productBeans.size == 0) {
            requireContext().toast("你还没有选择任何商品")
        } else {
            checkGoodsCount(productBeans)

            try {
                val goodsSkuCode = commitBeans.map { it.skuId }
                val goodsSkuName = commitBeans.map { it.skuName }
                var goodsSkuQty = 0
                commitBeans.forEach {
                    goodsSkuQty += it.quantity
                }
                trackLambda("CartPageToBuyButtonClick") {
                    buildJsonObject {
                        put("GoodsSkuCode", JSONArray(goodsSkuCode.toTypedArray().asList()).toString())
                        put("GoodsSkuName", JSONArray(goodsSkuName.toTypedArray().asList()).toString())
                        put("GoodsSkuQty", goodsSkuQty)
                        put("GoodsTotalAmt", mCalculatorBean?.totalPrice ?: 0.00)
                        put("GoodsDiscountedAmt", mCalculatorBean?.totalDiscountPrice ?: 0.00)
                        put("GoodsToPayAmt", mCalculatorBean?.afterDiscountPrice ?: 0.00)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * 检查商品数量是否超库存或超限购
     */
    private fun checkGoodsCount(productBeans: List<ProductBean>) {
        /* 普通商品（不包含 组合商品、激励商品）检查限购&超库存 */
        val orderGoodsProduct = productBeans.filter { entity ->
            entity.goodsType != 5 && entity.giftTypeEnum != "COUPON" && entity.giftTypeEnum != "GIVE_AWAY" && entity.giftTypeEnum != "QUALIFICATION_CODE"
        }
        /* 组合商品 检查限购&超库存 */
        val comboGoodsProduct = productBeans.filter { entity ->
            entity.goodsType == 5
        }
        if (orderGoodsProduct.isNotEmpty() || comboGoodsProduct.isNotEmpty()) {
            val orderGoodsDetailList = mutableListOf<PurchaseInspectRequest.Bean>()
            orderGoodsProduct.forEach {
                orderGoodsDetailList.add(
                    PurchaseInspectRequest.Bean(
                        amount = if (it.quantity > 0) {
                            it.quantity
                        } else {
                            it.recommendAmount
                        },
                        skuCode = it.skuId.ifEmpty {
                            it.skuCode
                        },
                        baseGoods = it.goodsType == 1
                    )
                )
            }
            val comboDetailDTOS = mutableListOf<PurchaseInspectRequest.ComboBean>()
            comboGoodsProduct.forEach {
                comboDetailDTOS.add(
                    PurchaseInspectRequest.ComboBean(
                        amount = if (it.quantity > 0) {
                            it.quantity
                        } else {
                            it.recommendAmount
                        },
                        comboCode = it.skuId.ifEmpty {
                            it.skuCode
                        }
                    )
                )
            }

            val params = PurchaseInspectRequest(
                comboDetailDTOS = comboDetailDTOS,
                orderGoodsDetailList = orderGoodsDetailList
            )
            productViewModel.purchaseInspect(params).observe(viewLifecycleOwner) {
                it.response?.let { response ->
                    if (response.data?.stockOutOfLimitList.isNullOrEmpty() && response.data?.quantityOutOfLimitList.isNullOrEmpty()) {
                        // 先判断商品是否被人为限制不可购买（请求接口）
                        requestQueryAllowSubmit(productBeans)
                    } else {
                        commitStockVerification(response.data?.stockOutOfLimitList, response.data?.quantityOutOfLimitList)
                    }
                } ?: it.errorResponse?.let { errorResponse ->
                    context?.toast(errorResponse.errorMessage)
                }
            }
        } else {
            requestQueryAllowSubmit(productBeans)
        }
    }

    /**
     * 提交商品skuCode到服务器查询销售管控，如果被限制提示暂不可购买，否则直接跳转订单提交页
     */
    private fun requestQueryAllowSubmit(productBeans: List<ProductBean>) {
        /* 组合商品不查询管控 */
        val checkProduct = productBeans.filter { entity -> entity.goodsType == 1 }
        if (checkProduct.isNotEmpty()) {
            val skuCodes = mutableListOf<String>()
            for (productBean in productBeans) {
                if (productBean.goodsType == 1) {
                    val skuCode = if (productBean.skuCode == "") {
                        productBean.skuId
                    } else {
                        productBean.skuCode
                    }
                    skuCodes.add(skuCode)
                }
            }

            // 查询销售管控（请求接口）
            shoppingCartViewModel.queryControlStatus2ShoppingCart(ShoppingCartControlStatusRequest(goodsSkuList = skuCodes)).observe(viewLifecycleOwner) {
                val errorResponse = it.errorResponse
                if (errorResponse != null) {
                    requireContext().toast(errorResponse.errorMessage)
                } else {
                    // 订单确认
                    activityTimesCheck(productBeans)
                }
            }
        } else {
            // 订单确认
            activityTimesCheck(productBeans)
        }
    }

    /**
     * 检查活动次数
     */
    private fun activityTimesCheck(productBeans: List<ProductBean>) {
        if (shoppingCartEntity?.cartCalculatorDTO?.activityInfoCheckResponses?.isNotEmpty() == true) {
            shoppingCartEntity?.cartCalculatorDTO?.activityInfoCheckResponses?.let {
                showActivityTimesCheck(it, productBeans)
            }
        } else {
            jumpConfirmOrder(productBeans)
        }
    }

    /**
     * 显示活动不足内容
     */
    private fun showActivityTimesCheck(
        data: List<CalculatorBean.ActivityInfoCheckBean>,
        productBeans: List<ProductBean>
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
                jumpConfirmOrder(productBeans)
            }
        }
    }

    /**
     * 跳转订单确认
     */
    private fun jumpConfirmOrder(productBeans: List<ProductBean>) {
        ARouter.getInstance()
            .build(Router.ActivityScope.confirmOrderNewAct)
            .withParcelableArrayList(CommonConstant.BundleKey.PARCELABLE_JSON, arrayListOf(*productBeans.toTypedArray()))
            .withString(CommonConstant.BundleKey.ADDRESS_ID, selAddressEntity?.addressId)
            .withInt(CommonConstant.BundleKey.CONFIRM_FROM, 1)
            .navigation()
    }

    /**
     * 商品分组转换
     */
    private fun convertShoppingGroup(res: ProductsToShoppingCartResponse): MutableList<CartItemBean> {
        // 购物车展示数据集合
        val cartItemBeans: MutableList<CartItemBean> = mutableListOf()
        // 失效区商品集合
        val invalidBeans = mutableListOf<CartItemBean>()
        // 售罄商品集合
        val soldOutBeans = mutableListOf<CartItemBean>()
        // 下架商品集合
        val expireBeans = mutableListOf<CartItemBean>()

        val skuCodeActivityGroupMobileDTOList = res.data?.skuCodeActivityGroupMobileDTOList

        skuCodeActivityGroupMobileDTOList?.forEachIndexed { _, groupEntity ->
            convertInvalid(
                entity = groupEntity,
                soldOutBeans = soldOutBeans,
                expireBeans = expireBeans
            )
            // 由于convertInvalid过滤掉失效和过期，可能导致productEntity中无ProductBean数据
            if (groupEntity.cartSkuDTOS.isNotEmpty()) {
                // 处理分组
                dealGroupToData(groupEntity, cartItemBeans)
            }
        }
        // 如果该组商品为空则删除该组
        skuCodeActivityGroupMobileDTOList?.removeIf { groupEntity -> groupEntity.cartSkuDTOS.size == 0 }
        convertInvalidNew(
            res = res,
            soldOutBeans = soldOutBeans,
            expireBeans = expireBeans,
            invalidBeans = invalidBeans
        )
        dealGroupTInvalid(invalidBeans, cartItemBeans)
        return cartItemBeans
    }

    /**
     * 分拣失效和过期商品
     */
    private fun convertInvalid(
        entity: GroupEntity,
        soldOutBeans: MutableList<CartItemBean>,
        expireBeans: MutableList<CartItemBean>
    ) {
        val normalBeans = arrayListOf<ProductBean>()
        entity.cartSkuDTOS.forEach { productBean ->
            when {
                productBean.isSoldOutShopBean -> {
                    soldOutBeans.add(formatInvalidBean(productBean, entity))
                }

                productBean.isExpireShopBean -> {
                    expireBeans.add(formatInvalidBean(productBean, entity))
                }

                else -> {
                    normalBeans.add(productBean)
                }
            }
        }
        //替换原数据中失效的去掉
        entity.cartSkuDTOS = normalBeans
    }

    /**
     * 分拣失效和过期商品(新结构)
     */
    private fun convertInvalidNew(
        res: ProductsToShoppingCartResponse,
        soldOutBeans: MutableList<CartItemBean>,
        expireBeans: MutableList<CartItemBean>,
        invalidBeans: MutableList<CartItemBean>,
    ) {
        res.data?.soldOutGoodsList?.forEach { goodsEntity ->
            soldOutBeans.add(formatInvalidBean(goodsEntity))
        }
        res.data?.invalidGoodsList?.forEach { goodsEntity ->
            expireBeans.add(formatInvalidBean(goodsEntity))
        }
        invalidBeans.addAll(soldOutBeans)
        invalidBeans.addAll(expireBeans)
    }

    private fun formatInvalidBean(productBean: ProductBean, entity: GroupEntity? = null): ShopBean {
        return covertShop(
            productBean = productBean,
            actionStatus = entity?.activityStatus ?: "",
            activityCategory = entity?.conditionActivityType ?: "",
            isNormal = true,
            isFailureZone = true
        )
    }

    /**
     * 处理过期分组
     */
    private fun dealGroupTInvalid(
        invalidBeans: MutableList<CartItemBean>,
        cartItemBeans: MutableList<CartItemBean>
    ) {
        if (invalidBeans.size == 0) {
            return
        }
        //失效标签分组
        val otherBean = GroupGoodsEntity()
        otherBean.itemType = ICartItem.TYPE_INVALID_TITLE
        otherBean.isInvalid = true
        otherBean.invalidCount = invalidBeans.size
        cartItemBeans.add(otherBean)

        invalidBeans.forEach { invalidBean ->
            if (invalidBean is ShopBean && invalidBean.product?.goodsType == 5) {
                /* 组合商品 */
                invalidBean.product?.let { covertCombinationShop(productBean = it, cartBeans = cartItemBeans, isFailureZone = true) }
            } else {
                /* 其它商品 */
                //处理分组
                val groupGoodsEntity = GroupGoodsEntity()
                groupGoodsEntity.itemType = ICartItem.TYPE_GROUP
                groupGoodsEntity.isAction = false
                cartItemBeans.add(groupGoodsEntity)
                //添加失效或者过期商品
                cartItemBeans.add(invalidBean)
            }
        }
    }

    /**
     * 推荐商品
     */
    private fun dealGroupRecommend(
        recommendBeans: MutableList<GoodsEntity>,
        cartItemBeans: MutableList<CartItemBean>
    ) {
        if (recommendBeans.size == 0) {
            return
        }
        //推荐标签分组
        val recommendTitleBean = GroupGoodsEntity()
        recommendTitleBean.itemType = ICartItem.TYPE_GRID_TITLE
        cartItemBeans.add(recommendTitleBean)

        dealAddRecommend(recommendBeans, cartItemBeans)
    }

    /**
     * 添加推荐商品
     */
    private fun dealAddRecommend(
        recommendBeans: MutableList<GoodsEntity>,
        cartItemBeans: MutableList<CartItemBean>
    ) {
        if (recommendBeans.size == 0) {
            return
        }
        recommendBeans.forEach { recommendBean ->
            //处理分组
            val shopBean = ShopBean()
            shopBean.itemType = ICartItem.TYPE_GRID
            shopBean.goodsEntity = recommendBean
            cartItemBeans.add(shopBean)
        }
    }

    /**
     * 处理分组
     */
    private fun dealGroupToData(
        entity: GroupEntity,
        beans: MutableList<CartItemBean>,
    ) {
        val groupGoodsEntity = GroupGoodsEntity()
        groupGoodsEntity.itemType = ICartItem.TYPE_GROUP

        //处理分组
        createGroup(groupGoodsEntity, entity, beans)
        //处理分组正常商品
        convertProduct(
            entity.conditionActivityType ?: "",
            entity.activityStatus,
            entity.cartSkuDTOS,
            beans,
            true,
            entity
        )
        //处理分组下活动商品
        convertActionProduct(entity, beans)
    }

    /**
     * 创建分组
     */
    private fun createGroup(
        groupGoodsEntity: GroupGoodsEntity,
        entity: GroupEntity,
        beans: MutableList<CartItemBean>
    ) {
        val isAction = entity.isActivity

        if (isAction) {
            groupGoodsEntity.appShowName = entity.visibleName
            groupGoodsEntity.activityCode = entity.activityCode
            groupGoodsEntity.activityType = entity.activityType
            groupGoodsEntity.conditionActivityType = entity.conditionActivityType
            groupGoodsEntity.activityStatus = entity.activityStatus
            groupGoodsEntity.activityRuleCode = entity.activityRuleCode
            groupGoodsEntity.startDate = entity.startDate
            groupGoodsEntity.visibleName = entity.visibleName
            groupGoodsEntity.endDate = entity.endDate

            groupGoodsEntity.categoryAmountMaxLimit = entity.categoryAmountMaxLimit
            groupGoodsEntity.categoryAmountMinLimit = entity.categoryAmountMinLimit
            groupGoodsEntity.singleCategoryAmountMaxLimit = entity.singleCategoryAmountMaxLimit
            groupGoodsEntity.singleCategoryAmountMinLimit = entity.singleCategoryAmountMinLimit
            groupGoodsEntity.giftStatus = entity.giftStatus
            groupGoodsEntity.chooseStatus = if (entity.cartSkuDTOS.any { bean -> bean.chooseStatus == 0 }) {
                0
            } else {
                1
            }
            // 设置赠品
            if (entity.giftGoods.size > 0) {
                entity.giftGoods.forEach {
                    it.goodsType = 3
                    it.activityCode = entity.activityCode
                }
                groupGoodsEntity.isGift = true
            }
            // 设置换购
            if (entity.redeemCartSkuDTOS.size > 0) {
                entity.redeemCartSkuDTOS.forEach {
                    it.goodsType = 2
                    it.activityCode = entity.activityCode
                }
                groupGoodsEntity.isRedeem = true
            }
        }
        /* 分组中不包含组合商品 */
        groupGoodsEntity.isAction = isAction
        //处理分组
        beans.add(groupGoodsEntity)
    }

    /**
     * 转换活动商品
     */
    private fun convertActionProduct(
        entity: GroupEntity,
        cartBeans: MutableList<CartItemBean>
    ) {
        when (entity.conditionActivityType) {
            ActionType.TYPE_GIFT.type, ActionType.TYPE_EACH_GIFT.type -> {
                //满赠
                convertProduct(
                    entity.conditionActivityType ?: "",
                    entity.activityStatus,
                    entity.giftGoods,
                    cartBeans,
                    false
                )
            }

            ActionType.TYPE_SWAP.type -> {
                //换购
                convertProduct(
                    entity.conditionActivityType ?: "",
                    entity.activityStatus,
                    entity.redeemCartSkuDTOS,
                    cartBeans,
                    false
                )
            }
        }
    }

    /**
     * 转换商品（正常商品/活动商品）
     * @param productBeans 来源服务器数据解析， cartBeans 购物车显示使用
     */
    private fun convertProduct(
        activityCategory: String,
        actionStatus: String,
        productBeans: MutableList<ProductBean>,
        cartBeans: MutableList<CartItemBean>,
        isNormal: Boolean,
        groupEntity: GroupEntity? = null
    ) {
        productBeans.forEachIndexed { index, productBean ->
            if (productBean.goodsType == 5) {
                /* 组合商品 */
                covertCombinationShop(
                    productBean = productBean,
                    cartBeans = cartBeans,
                    groupEntity = groupEntity,
                    productBeanIndex = index,
                    productBeans = productBeans,
                )
            } else {
                /* 其它商品 */
                cartBeans.add(
                    covertShop(
                        productBean = productBean,
                        actionStatus = actionStatus,
                        activityCategory = activityCategory,
                        isNormal = isNormal,
                        groupEntity = groupEntity,
                        productBeanIndex = index,
                        productBeans = productBeans,
                    )
                )
            }
        }
    }

    private fun covertShop(
        productBean: ProductBean,
        actionStatus: String,
        activityCategory: String,
        isNormal: Boolean,
        groupEntity: GroupEntity? = null,
        productBeans: MutableList<ProductBean>? = null,
        productBeanIndex: Int? = null,
        isFailureZone: Boolean = false
    ): ShopBean {
        return ShopBean().apply {
            product = productBean
            activityStatus = actionStatus
            conditionActivityType = activityCategory
            this.isNormal = isNormal
            itemType = if (isNormal) {
                ICartItem.TYPE_CHILD
            } else {
                ICartItem.TYPE_GIFT
            }
            if (isNormal) {
                normalGoodsStyle = if (!isFailureZone) {
                    if (groupEntity?.isActivity == false) {
                        NormalGoodsStyle.HAS_NOT_ACTIVITY
                    } else {
                        if (productBeanIndex == 0) {
                            NormalGoodsStyle.HAS_ACTIVITY_FIRST
                        } else if (productBeans?.getOrNull((productBeanIndex ?: 0) - 1)?.goodsType == 5) {
                            NormalGoodsStyle.BEHIND_COMBINATION
                        } else {
                            NormalGoodsStyle.HAS_ACTIVITY_OTHER
                        }
                    }
                } else {
                    NormalGoodsStyle.FAILURE_ZONE
                }
            } else {
                giftGoodsStyle = GiftGoodsStyle.GIFT
            }
        }
    }

    /**
     * 处理组合商品
     */
    private fun covertCombinationShop(
        productBean: ProductBean,
        cartBeans: MutableList<CartItemBean>,
        groupEntity: GroupEntity? = null,
        productBeans: MutableList<ProductBean>? = null,
        productBeanIndex: Int? = null,
        isFailureZone: Boolean = false
    ) {
        if (productBean.comboDetail.isNotEmpty()) {
            cartBeans.add(ShopBean().apply {
                product = productBean
                activityStatus = groupEntity?.activityStatus ?: ""
                itemType = ICartItem.TYPE_COMBINATION_HEAD
                combinationHeadStyle = if (!isFailureZone) {
                    if (groupEntity?.isActivity == false) {
                        CombinationHeadStyle.HAS_NOT_ACTIVITY
                    } else {
                        if (productBeanIndex == 0) {
                            CombinationHeadStyle.HAS_ACTIVITY_FIRST
                        } else {
                            CombinationHeadStyle.HAS_ACTIVITY_OTHER
                        }
                    }
                } else {
                    CombinationHeadStyle.FAILURE_ZONE
                }
            })
            productBean.comboDetail.forEach { comProductBean ->
                cartBeans.add(ShopBean().apply {
                    product = comProductBean
                    combinationProduct = productBean
                    itemType = ICartItem.TYPE_COMBINATION_BODY
                })
            }
            cartBeans.add(ShopBean().apply {
                product = productBean
                itemType = ICartItem.TYPE_COMBINATION_FOOT
                (if (isNormal) {
                    if ((productBeans?.size ?: 0) - 1 > (productBeanIndex ?: 0)) {
                        CombinationFootStyle.LONG_LINE
                    } else if ((groupEntity?.giftGoods?.size ?: 0) > 0 || (groupEntity?.redeemCartSkuDTOS?.size ?: 0) > 0) {
                        CombinationFootStyle.SHORT_LINE
                    } else null
                } else null)?.let {
                    combinationFootStyle = it
                }
            })
        }
    }

    /**
     * 跳转活动详情
     */
    private fun jumpActionDetail(
        groupGoodsEntity: GroupGoodsEntity,
        actionStatusType: String
    ) {
        //活动的SKU列表
        val actionBeans = shoppingCartAdapter.getActionProductsToGroup(groupGoodsEntity)
        val skusProperty = ArrayList<String>()
        actionBeans.forEach { productBean ->
            skusProperty.add("${productBean.skuCode},${productBean.quantity}")
        }
        //limit列表
        val limitList = ArrayList<String>()
        limitList.add(groupGoodsEntity.categoryAmountMaxLimit)
        limitList.add(groupGoodsEntity.categoryAmountMinLimit)
        limitList.add(groupGoodsEntity.singleCategoryAmountMaxLimit)
        limitList.add(groupGoodsEntity.singleCategoryAmountMinLimit)
        val goodsActivityEntity = GoodsActivityEntity(
            activityCode = groupGoodsEntity.activityCode,
            conditionActivityType = groupGoodsEntity.conditionActivityType,
            activityRuleCode = groupGoodsEntity.activityRuleCode,
            activityStatus = groupGoodsEntity.activityStatus,
            startDate = groupGoodsEntity.startDate,
            visibleName = groupGoodsEntity.visibleName,
            endDate = groupGoodsEntity.endDate,
        )
        //跳转Activity
        ARouter.getInstance().build(Router.ActivityScope.goodsPreferentialDetailActivity)
            .withString(CommonConstant.BundleKey.GOODS_ACTIVITY_CODE, groupGoodsEntity.activityCode)
            .withParcelable(CommonConstant.BundleKey.GOODS_ACTIVITY, goodsActivityEntity)
            .withString(
                CommonConstant.BundleKey.GOODS_ACTIVITY_RULE_CODE,
                groupGoodsEntity.activityRuleCode
            )
            .withStringArrayList(CommonConstant.BundleKey.ACTIVITY_GIFT_GOODS_NUM_AMOUNT, limitList)
            .withStringArrayList(CommonConstant.BundleKey.ACTION_SKUS, skusProperty)
            .withString(CommonConstant.BundleKey.GOODS_ACTIVITY_STATUS_TYPE, actionStatusType)
            .withString(
                CommonConstant.BundleKey.SOURCE_FROM,
                Router.FragmentScope.shoppingCartFragment
            )
            .navigation()
    }

    override fun onActionProductSelect(
        groupGoodsEntity: GroupGoodsEntity,
        position: Int,
        isRequest: Boolean,
        actionStatusType: String
    ) {
        jumpActionDetail(groupGoodsEntity = groupGoodsEntity, actionStatusType = actionStatusType)
    }

    override fun onSKUSelect(
        cartId: String,
        activityCode: String,
        spuCode: String,
        skuCode: String,
        skuCount: Int,
        spuType: Int
    ) {
        // 调用弹框
//        skuBottomSheetGlue.glue(
//            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES,
//            spuCode = spuCode,
//            sourceName = "购物车页",
//            fm = childFragmentManager,
//        ) {
//            setProductViewModel(productViewModel)
//            setShoppingCartViewModel(shoppingCartViewModel)
//            setSkuCode(skuCode)
//            setCount(skuCount.toUInt())
//            setOnSwitchPropertiesListener { skuEntity, currentCount, comboEntity ->
//                loading(true)
//                // 设置新增的sku
//                shoppingCartViewModel.cartExecuteCommand(
//                    CartExecuteCommandRequest(
//                        buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.CHANGE_SKU_CODE_COMMAND,
//                        goodsList = mutableListOf(
//                            CartExecuteCommandRequest.CartExecuteCommandGoods(
//                                skuCode = comboEntity?.comboCode ?: skuEntity.skuCode,
//                                spuCode = comboEntity?.comboCode ?: skuEntity.spuCode,
//                                cartId = cartId,
//                                quantity = max(currentCount, 1),
//                                skuActivityTypeEnum = if (comboEntity != null) {
//                                    CartExecuteCommandRequest.SkuActivityTypeEnum.COMBO_GOODS
//                                } else {
//                                    CartExecuteCommandRequest.SkuActivityTypeEnum.NORMAL_GOODS
//                                },
//                                comboDetail = comboEntity?.let {
//                                    val cartEntityList = arrayListOf<CartExecuteCommandRequest.CartExecuteCommandGoods.ComboDetail>()
//                                    comboEntity.comboGroupList.forEach {
//                                        val targetEntity = it.comboGroupDetails.find { goodsEntity -> goodsEntity.isCheck } ?: it.comboGroupDetails.getOrNull(0)
//                                        val cartEntity = CartExecuteCommandRequest.CartExecuteCommandGoods.ComboDetail(
//                                            comboName = comboEntity.comboName,
//                                            optionalNum = it.optionalNum,
//                                            spuCode = targetEntity?.spuCode ?: "",
//                                            comboGroupName = it.comboGroupName,
//                                            comboCode = it.comboCode,
//                                            skuCode = targetEntity?.skuCode ?: "",
//                                            comboGroupCode = it.comboGroupCode
//                                        )
//                                        cartEntityList.add(cartEntity)
//                                    }
//                                    cartEntityList
//                                }
//                            )
//                        ),
//                        responseResult = true,
//                        addressId = selAddressEntity?.addressId.toString(),
//                    )
//                ).observe(viewLifecycleOwner) { wrap ->
//                    wrap.response?.let { response ->
//                        refreshShoppingCartProductList(response.data?.id, response.data)
//                    }
//                    errorNotify(wrap.response, wrap.errorResponse)
//                    loading(false)
//                }
//            }
//        }


        GaugeSelectorDialog().open(
            childFragmentManager,
            spuCode =spuCode,
            skuCode = skuCode,
            usageChannel = "CART_CHANGE_SPEC",
            onSwitchPropertiesListener = object : OnSwitchPropertiesListener {
                override fun setOnSwitchPropertiesListener(
                    skuEntity: SkuEntity,
                    currentCount: Int,
                    comboEntity: ProductGroupResponse.ProductGroupEntity?
                ) {
                    loading(true)
                    // 设置新增的sku
                    shoppingCartViewModel.cartExecuteCommand(
                        CartExecuteCommandRequest(
                            buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.CHANGE_SKU_CODE_COMMAND,
                            goodsList = mutableListOf(
                                CartExecuteCommandRequest.CartExecuteCommandGoods(
                                    skuCode = comboEntity?.comboCode ?: skuEntity.skuCode,
                                    spuCode = comboEntity?.comboCode ?: skuEntity.spuCode,
                                    cartId = cartId,
                                    quantity = max(currentCount, 1),
                                    skuActivityTypeEnum = if (comboEntity != null) {
                                        CartExecuteCommandRequest.SkuActivityTypeEnum.COMBO_GOODS
                                    } else {
                                        CartExecuteCommandRequest.SkuActivityTypeEnum.NORMAL_GOODS
                                    },
                                    comboDetail = comboEntity?.let {
                                        val cartEntityList = arrayListOf<CartExecuteCommandRequest.CartExecuteCommandGoods.ComboDetail>()
                                        comboEntity.comboGroupList.forEach {
                                            val targetEntity = it.comboGroupDetails.find { goodsEntity -> goodsEntity.isCheck } ?: it.comboGroupDetails.getOrNull(0)
                                            val cartEntity = CartExecuteCommandRequest.CartExecuteCommandGoods.ComboDetail(
                                                comboName = comboEntity.comboName,
                                                optionalNum = it.optionalNum,
                                                spuCode = targetEntity?.spuCode ?: "",
                                                comboGroupName = it.comboGroupName,
                                                comboCode = it.comboCode,
                                                skuCode = targetEntity?.skuCode ?: "",
                                                comboGroupCode = it.comboGroupCode
                                            )
                                            cartEntityList.add(cartEntity)
                                        }
                                        cartEntityList
                                    }
                                )
                            ),
                            responseResult = true,
                            addressId = selAddressEntity?.addressId.toString(),
                        )
                    ).observe(viewLifecycleOwner) { wrap ->
                        wrap.response?.let { response ->
                            refreshShoppingCartProductList(response.data?.id, response.data)
                        }
                        errorNotify(wrap.response, wrap.errorResponse)
                        loading(false)
                    }
                }
            },
        )


    }

    override fun onCountChange(count: Int, productBean: ProductBean, position: Int) {
        requestShoppingCartEditor(
            cartId = productBean.id,
            activityCode = productBean.activityCode,
            skuId = productBean.skuId,
            spuId = productBean.spuCode,
            count = count
        )
    }

    override fun onActionSwitch(productBean: ProductBean) {
        //换活动
        ActivityPreferentialDialog(
            spuCode = productBean.spuCode,
            _id = productBean.id,
            _skuId = productBean.skuId,
            _quantity = productBean.quantity,
            _activityCode = productBean.activityCode,
            isCombo = productBean.goodsType == 5,
            addressId = selAddressEntity?.addressId.toString(),
            switchActionListener = this
        ).show(this.parentFragmentManager, ActivityPreferentialDialog::class.simpleName)
    }

    override fun onCollectionOrDel(
        isCollection: Boolean,
        productBean: ProductBean,
        isNormal: Boolean
    ) {
        //收藏货删除
        if (isCollection) {
            //收藏
            requestShoppingCartCollection(productBean, isNormal)
        } else {
            //删除
            val productBeans: MutableList<ProductBean> = mutableListOf()
            productBeans.add(productBean)
            requestShoppingCartDel(productBeans)
        }
    }

    override fun onCheckStatus(isCheck: Boolean, productBean: ProductBean?, groupGoodsEntity: GroupGoodsEntity?) {
        val productBeans = mutableListOf<ProductBean>()
        productBean?.let {
            productBeans.add(it)
        }
        groupGoodsEntity?.let {
            val groupEntity = this.shoppingCartEntity?.skuCodeActivityGroupMobileDTOList?.find { entity ->
                entity.activityCode == it.activityCode
            }
            groupEntity?.cartSkuDTOS?.let { beans ->
                productBeans.addAll(beans)
            }
        }
        if (productBeans.isNotEmpty()) {
            requestShoppingCartChooseStatus(productBeans, isCheck)
        }
    }

    override fun onCollectionToInvalid(productBeans: MutableList<ProductBean>) {
        requestShoppingCartCollections(productBeans)
    }

    override fun onDelToToInvalid(productBeans: MutableList<ProductBean>) {
        delNotify(productBeans = productBeans, msg = "是否删除所有不可购买商品？")
    }

    /**
     * 获取锚点位置
     */
    private fun pointPosition(pointCode: String) {
        val position = shoppingCartAdapter.getAppointProduct(pointCode)
        //使用完数据后重置
        shoppingCartAdapter.setPointCode(null)
        if (position == -1) {
            return
        }
        binding?.libOrderActivityShoppingCartRecyclerView?.smoothScrollToPosition(position)
    }

    /**
     * 推荐位数据（1、固定推荐位数据；2、分页推荐位数据）
     */
    private fun doRecommendFixedProducts() {
        requestOtherToDisposableProduct()
    }

    /**
     * 推荐位数据-固定推荐数据
     */
    private fun requestOtherToDisposableProduct() {
        recommendRequestStatus = true
        shoppingCartViewModel.getFixedRecommendProductList("1").observe(viewLifecycleOwner) {
            val response = it.response
            if (null != response) {
                val productBeans = response.data.records
                val recommendBeans: MutableList<CartItemBean> = mutableListOf()

                dealGroupRecommend(productBeans, recommendBeans)
                shoppingCartAdapter.setRecommendData(recommendBeans)
            }
            requestOtherToPagingProduct()

            recommendRequestStatus = false
            loading(false)
        }
    }

    /**
     * 推荐位数据-分页推荐数据
     */
    private fun requestOtherToPagingProduct() {
        shoppingCartViewModel.getRecommendProductList(recommendRequest).observe(viewLifecycleOwner) {
            val response = it.response
            binding?.libOrderFragmentShoppingCartSmartRefresh?.finishRefresh()
            binding?.libOrderFragmentShoppingCartSmartRefresh?.finishLoadMore()
            if (null != response) {
                if (response.data.pages > countPageNum) {
                    //用于请求数据分页
                    recommendRequest.pageNum = ++recommendRequest.pageNum
                    //真实的数据分页，用于判断是否到最后一页，同时记录真实请求数据的页码
                    countPageNum = ++countPageNum
                } else {
                    binding?.libOrderFragmentShoppingCartSmartRefresh?.setNoMoreData(true)
                    binding?.libOrderFragmentShoppingCartSmartRefresh?.setEnableLoadMore(false)
                }
                val recommendBeans: MutableList<CartItemBean> = mutableListOf()

                if (shoppingCartAdapter.getRecommendItemCount() == 0) {
                    //需要添加推荐商品标签
                    dealGroupRecommend(response.data.records, recommendBeans)
                } else {
                    //已经有推荐商品标签，无需重复添加
                    dealAddRecommend(response.data.records, recommendBeans)
                }
                shoppingCartAdapter.addRecommendData(recommendBeans)
            }
        }
    }

    /**
     * 获取购物车商品列表
     */
    private fun requestShoppingCartProduct(pointCode: String?, isDropRefresh: Boolean, isSettlement: Boolean? = false) {
        shoppingRequestStatus = true
        if (!isDropRefresh) {
            loading(true)
        }

        if (LoginJumpUtils.isLoginJump(requireContext(), false)) {
            shoppingCartViewModel.cartExecuteCommand(
                CartExecuteCommandRequest(
                    buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.REFRESH_SHOPPING_CART_LIST_COMMAND,
                    responseResult = true,
                    addressId = selAddressEntity?.addressId.toString(),
                )
            ).observe(viewLifecycleOwner) {
                val response = it.response
                val errorResponse = it.errorResponse

                if (errorResponse?.errorType == 401) {
                    EventBus.getDefault().post(LoginOutEvent())
                }

                refreshShoppingCartProductList(pointCode, response?.data)
                it.response?.let {
                    setFailedStatus()
                }
                shoppingCartError(response, errorResponse)
                shoppingRequestStatus = false
                loading(false)
                if (isSettlement == true) {
                    commitOrder()
                }
                binding?.libOrderShoppingCartFragmentLoading?.visibility = View.GONE
            }
        }
    }

    /**
     * 获取购物车列表商品成功，处理数据
     */
    override fun refreshShoppingCartProductList(pointCode: String?, shoppingCartEntity: ShoppingCartEntity?) {
        this.shoppingCartEntity = shoppingCartEntity
        val response = ProductsToShoppingCartResponse(shoppingCartEntity)
        //注意：未开售，需要处理未开售信息后才能显示
        dealPresaleProducts(response)
        showNormalProducts(response, pointCode)
        when {
            shoppingCartAdapter.getShoppingItemCount() == 0 -> {
                binding?.libOrderActivitySettlementBarDiscount?.visibility = View.GONE
                binding?.libOrderActivitySettlementBarMoneyTotalSettlement?.setBackgroundResource(R.drawable.lib_order_shopping_cart_shape_commit_disable)
                binding?.libOrderActivitySettlementBarMoneyTotalSettlement?.isEnabled = false
            }

            shoppingCartAdapter.getProduct2InvalidSelected().size == 0 -> {
                binding?.libOrderActivitySettlementBarMoneyTotalSettlement?.setBackgroundResource(R.drawable.lib_order_shopping_cart_shape_commit_disable)
            }

            else -> {
                binding?.libOrderActivitySettlementBarDiscount?.visibility = View.VISIBLE
                binding?.libOrderActivitySettlementBarMoneyTotalSettlement?.setBackgroundResource(R.drawable.lib_order_shopping_cart_shape_corner_green)
                binding?.libOrderActivitySettlementBarMoneyTotalSettlement?.isEnabled = true
            }
        }
        showCalculateAmount(response)
        dealManager(true)

        binding?.libOrderActivityTitleBarTitle?.text = getString(R.string.lib_order_shopping_cart_title_cart, shoppingCartEntity?.productAmount ?: 0)
        EventBus.getDefault().post(RefreshShoppingCartCountEvent(shoppingCartCount = shoppingCartEntity?.productAmount ?: 0))
    }

    /**
     * 处理普通商品（组合商品）未开售商品。将正常商品列表中的未开售商品设置为售罄状态
     */
    private fun dealPresaleProducts(response: ProductsToShoppingCartResponse) {
        val shoppingCartProducts = response.data?.skuCodeActivityGroupMobileDTOList ?: mutableListOf()
        for (shoppingCartProduct in shoppingCartProducts) {
            val cartProducts = shoppingCartProduct.cartSkuDTOS
            val cartGiftProducts = shoppingCartProduct.giftGoods
            val cartActProducts = shoppingCartProduct.redeemCartSkuDTOS
            for (cartProduct in cartProducts) {
                /* 正常商品 */
                if (!cartProduct.isSoldOut) {
                    cartProduct.isSoldOut = cartProduct.onSale == 0
                }
            }
            for (cartGiftProduct in cartGiftProducts) {
                /* 赠品商品 */
                if (!cartGiftProduct.isSoldOut) {
                    cartGiftProduct.isSoldOut = cartGiftProduct.onSale == 0
                }
            }
            for (cartActProduct in cartActProducts) {
                /* 换购商品 */
                if (!cartActProduct.isSoldOut) {
                    cartActProduct.isSoldOut = cartActProduct.onSale == 0
                }
            }
        }
    }

    /**
     * 收藏购物车商品
     */
    private fun requestShoppingCartCollection(productBean: ProductBean, isNormal: Boolean) {
        productViewModel.doCollect(productBean.spuCode).observe(viewLifecycleOwner) {
            val response = it.response
            val errorResponse = it.errorResponse
            if (null != response) {
                //删除
                var productBeans: MutableList<ProductBean> = mutableListOf()
                if (isNormal) {
                    productBeans = shoppingCartAdapter.getProductActionProducts(
                        cartId = productBean.id,
                        activityCode = productBean.activityCode
                    )
                } else {
                    productBeans.add(productBean)
                }
                requestShoppingCartDel(productBeans)
                context?.toast("收藏成功")
            }
            errorNotify(response, errorResponse)
        }
    }


    /**
     * 收藏购物车商品(批量)
     */
    private fun requestShoppingCartCollections(productBeans: MutableList<ProductBean>) {
        //要收藏和删除的批量数据组合
        val spuCodes = arrayListOf<String>()
        productBeans.forEach { productBean ->
            // 排除组合商品
            if (productBean.goodsType != 5) {
                spuCodes.add(productBean.spuCode)
            }
        }
        if (spuCodes.isNotEmpty()) {
            productViewModel.doCollects(spuCodes).observeForever {
                val response = it.response
                val errorResponse = it.errorResponse
                if (null != response) {
                    //删除
                    requestShoppingCartDel(productBeans.filter { productBean -> productBean.goodsType != 5 } as MutableList<ProductBean>)
                    context?.toast("收藏成功")
                }
                errorNotify(response, errorResponse)
            }
        }
    }

    /**
     * 修改商品数量
     */
    private fun requestShoppingCartEditor(
        cartId: String,
        activityCode: String,
        skuId: String,
        spuId: String,
        count: Int
    ) {
        loading(true)
        shoppingCartViewModel.cartExecuteCommand(
            CartExecuteCommandRequest(
                buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.CHANGE_GOODS_QUANTITY_COMMAND,
                goodsList = mutableListOf(
                    CartExecuteCommandRequest.CartExecuteCommandGoods(
                        cartId = cartId,
                        activityCode = activityCode,
                        skuCode = skuId,
                        spuCode = spuId,
                        quantity = max(count, 1),
                    )
                ),
                responseResult = true,
                addressId = selAddressEntity?.addressId.toString(),
            )
        ).observe(viewLifecycleOwner) {
            val response = it.response
            val errorResponse = it.errorResponse
            if (null != response) {
                refreshShoppingCartProductList(response.data?.id, response.data)
            }
            errorNotify(response, errorResponse)
            loading(false)
        }
    }

    /**
     * 删除购物车商品
     */
    private fun requestShoppingCartDel(productBeans: MutableList<ProductBean>) {
        val cartBeans: MutableList<CartExecuteCommandRequest.CartExecuteCommandGoods> = mutableListOf()
        productBeans.forEach {
            if ((it.goodsType == 1 || it.goodsType == 5) && it.id.isNotEmpty()) {
                cartBeans.add(
                    CartExecuteCommandRequest.CartExecuteCommandGoods(
                        cartId = it.id,
                        skuCode = it.skuId,
                        spuCode = it.spuCode,
                        status = CartExecuteCommandRequest.SkuDeleteEnum.DELETED
                    )
                )
            }
        }
        loading(true)

        doDeleteShoppingCart(cartBeans)
    }

    /**
     * 删除购物车
     */
    private fun doDeleteShoppingCart(cartBeans: MutableList<CartExecuteCommandRequest.CartExecuteCommandGoods>) {
        shoppingCartViewModel.cartExecuteCommand(
            CartExecuteCommandRequest(
                buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.DELETE_GOODS_COMMAND,
                goodsList = cartBeans,
                responseResult = true,
                addressId = selAddressEntity?.addressId.toString(),
            )
        ).observe(viewLifecycleOwner) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    errorNotify(response.response, response.errorResponse)
                }

                is RemoteWrapResponse.Success -> {
                    delShoppingCartStatus(true)
                    refreshShoppingCartProductList(null, response.response?.data)
                }
            }

            loading(false)
        }
    }

    /**
     * 购物车商品勾选状态设置
     */
    private fun requestShoppingCartChooseStatus(
        productBeans: MutableList<ProductBean>,
        isCheck: Boolean
    ) {
        val goodsList = mutableListOf<CartExecuteCommandRequest.CartExecuteCommandGoods>()
        productBeans.forEach {
            goodsList.add(
                CartExecuteCommandRequest.CartExecuteCommandGoods(
                    cartId = it.id,
                    skuCode = it.skuId,
                    spuCode = it.spuCode,
                    chooseStatus = if (isCheck) {
                        "1"
                    } else {
                        "0"
                    }
                )
            )
        }
        loading(true)
        shoppingCartViewModel.cartExecuteCommand(
            CartExecuteCommandRequest(
                buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.SELECTED_COMMAND,
                goodsList = goodsList,
                responseResult = true,
                addressId = selAddressEntity?.addressId.toString(),
            )
        ).observeForever {
            val response = it.response
            val errorResponse = it.errorResponse
            errorNotify(response, errorResponse)
            refreshShoppingCartProductList(response?.data?.id, response?.data)
            loading(false)
        }
    }

    /**
     * 购物车错误提示处理
     */
    private fun shoppingCartError(res: ProductsToShoppingCartResponse?, errorResponse: ErrorResponse?) {
        errorNotify(res, errorResponse)
        if ((res == null || res.code != "000") && shoppingCartAdapter.itemCount == 0) {
            val message = if (res == null && errorResponse != null) {
                errorResponse.errorMessage
            } else {
                res?.message
            }
            val notifyMessage = if (message?.trim() == null) {
                "系统错误，请稍后重试"
            } else {
                message
            }
            shoppingCartAdapter.setEmptyData(R.mipmap.lib_framework_v2_no_data, notifyMessage)
        } else if (shoppingCartAdapter.itemCount == 0) {
            shoppingCartAdapter.setEmptyData(R.mipmap.lib_framework_v2_no_data, "购物车是空的，再去逛逛吧")
        }
    }

    /**
     * 营销服务失败提示
     */
    private fun errorNotify(response: SuperResponse?, errorResponse: ErrorResponse?) {
        val message = if (response == null && errorResponse != null) {
            errorResponse.errorMessage
        } else if (response?.code != "000") {
            response?.message
        } else {
            ""
        }
        if (message != null && message.trim() != "") {
            context?.toast(message)
        }
    }

    /**
     * 提交校验商品库存提示
     *
     * @param stockOutOfLimitList 库存超限商品列表
     * @param quantityOutOfLimitList 购买数量超限商品列表
     */
    private fun commitStockVerification(
        stockOutOfLimitList: MutableList<ProductBean>?,
        quantityOutOfLimitList: MutableList<ProductBean>?
    ) {
        //用于弹窗，可以参考ProtocolDialogFragment
        val dialog = ShoppingCart2StockDialog.instance()
        dialog.updateData(stockOutOfLimitList, quantityOutOfLimitList)
        dialog.show(this.parentFragmentManager, object : ShoppingCart2StockDialog.OnDialogListener {
            override fun onSure() {
            }
        })
    }
}