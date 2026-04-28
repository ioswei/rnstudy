package com.sisyphe.market.dialog.specSelector.view

import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.RelativeSizeSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.OrderViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.ProductDetailDialogConfig
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.pojo.response.QueryPurchaseLimitBySkuResponse
import com.sisyphe.gauge.selector.viewmodel.GaugeSelectorViewModel
import com.sisyphe.gauge.selector.viewmodel.SpecGiftsListEvent
import com.sisyphe.mobile.databinding.LibMarketDialogSpecSelectorBinding
import com.sisyphe.market.dialog.specSelector.Contract
import com.sisyphe.market.dialog.specSelector.common.ButtonStyleTools
import com.sisyphe.market.dialog.specSelector.common.ComProperty
import com.sisyphe.market.dialog.specSelector.common.GoodsType
import com.sisyphe.market.dialog.specSelector.presenter.ArticleDetailChoicePresenter
import com.sisyphe.market.dialog.specSelector.presenter.CouponDetailAddCartPresenter
import com.sisyphe.market.dialog.specSelector.presenter.CouponDetailBuyPresenter
import com.sisyphe.market.dialog.specSelector.presenter.NewcomerPresenter
import com.sisyphe.market.dialog.specSelector.presenter.ProductDetailAddCartPresenter
import com.sisyphe.market.dialog.specSelector.presenter.ProductDetailBuyPresenter
import com.sisyphe.market.dialog.specSelector.presenter.ProductDetailChoicePresenter
import com.sisyphe.market.dialog.specSelector.presenter.ShoppingCartChoicePresenter
import com.sisyphe.framework.event.GiftsListEvent
import com.sisyphe.toolkit.toast
import com.troy.Trojan
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 规格选择弹框
 * 4个参数必传，不能为null,否则会有cache
 */
class SpecSelectorDialog(
    private val dialogEntrance: IProductDetailDialogGlue.DialogEntrance?,
    private val spuCode: String?,
    private val config: ProductDetailDialogConfig?,
    private var sourceName: String?,
) : BaseDialogFragment(), Contract.View {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    constructor() : this(null, null, null, null)

    private var binding: LibMarketDialogSpecSelectorBinding? = null
    private var presenter: Contract.Presenter? = null

    private val productViewModel: ProductViewModel by viewModels()
    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()
    private val gaugeSelectorViewModel: GaugeSelectorViewModel by viewModels()
    private val marketViewModel: MarketViewModel by viewModels()
    private val orderViewModel: OrderViewModel by viewModels()
    private val mirrorViewModel: MirrorViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibMarketDialogSpecSelectorBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        binding?.libMarketDialogProductDetailMainView?.layoutParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.MATCH_PARENT,
            screenHeight / 8 * 6
        ).apply {
            leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
            topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
            bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
        }

        when (dialogEntrance) {
            // 新人专区
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NEWCOMER_ZONE -> {
                presenter = NewcomerPresenter(this)
            }
            // 商品详情页赠送按钮、立即购买
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_GIVE_BUTTON,
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PURCHASE -> {
                presenter = ProductDetailBuyPresenter(this)
            }
            // 商品详情页选择规格
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_PROPERTIES_SELECT -> {
                presenter = ProductDetailChoicePresenter(this)
            }
            // 商品列表、商品详情页加入购物车（有组合商品）, 商品详情页加入购物车（无组合商品）
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART_WITH_COMBO,
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_DETAIL_ADD_SHOPPING_CART -> {
                presenter = ProductDetailAddCartPresenter(this)
            }
            // 购物车切换规格
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_SHOPPING_CART_LIST_SWITCH_PROPERTIES -> {
                presenter = ShoppingCartChoicePresenter(this)
            }
            // 文章详情-一件加购-切换规格
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES -> {
                presenter = ArticleDetailChoicePresenter(this)
            }
            // 券详情-去兑换
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_EXCHANGE -> {
                presenter = CouponDetailBuyPresenter(this)
            }
            // 活动详情、券详情-加入购物车
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_NORMAL_ACTIVITY_DETAIL_ADD_SHOPPING_CART,
            IProductDetailDialogGlue.DialogEntrance.ENTRANCE_COUPON_ACTIVITY_DETAIL_ADD_SHOPPING_CART -> {
                presenter = CouponDetailAddCartPresenter(this)
            }

            else -> {}
        }
        initView()
        presenter?.initData(
            mutableMapOf(
                "productViewModel" to productViewModel,
                "shoppingCartViewModel" to shoppingCartViewModel,
                "marketViewModel" to marketViewModel,
                "orderViewModel" to orderViewModel,
                "mirrorViewModel" to mirrorViewModel,
                "spuCode" to spuCode!!,
                "config" to config!!,
                "actualEntrance" to dialogEntrance!!,
                "sourceName" to sourceName!!,
                "lifecycleOwner" to viewLifecycleOwner,
            )
        )
    }


    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        presenter?.onDismissCallBack()
    }

    private fun initView() {
        // 普通规格选择器回调
        binding?.libMarketDialogProductDetailPropertiesSelectView?.apply {
            setOnItemSelectListener { selectTip, skuState, priceRange, inventory, skuEntity ->
                presenter?.propertiesSelectCallBack(
                    selectTip,
                    skuState,
                    priceRange,
                    inventory,
                    skuEntity
                )
            }
        }
        // 普通商品计步器回调
        binding?.libMarketDialogProductDetailStepView?.apply {
            setOnCounterListener(
                onActiveEdit = { count, active ->
                    presenter?.productCounterCallBack(count, active)
                }
            )
        }
        // 普通商品加入购物车按钮
        binding?.libMarketDialogProductDetailAddShoppingCartButton?.apply {
            setRepeatClickListener {
                LoginJumpUtils.isLoginJump(context) {
                    presenter?.clickAddShoppingCartCallBack()
                }
            }
        }
        // 普通商品立即购买按钮
        binding?.libMarketDialogProductDetailSureButton?.apply {
            setRepeatClickListener {
                LoginJumpUtils.isLoginJump(context) {
                    presenter?.clickBuyNowButtonCallBack()
                }
            }
        }
        // 组合商品选择器
        binding?.libMarketDialogProductDetailComboProductWidget?.apply {
            setOnItemCheckListener { isCheck, productGroupEntity ->
                presenter?.comboPropertiesSelectCallBack(isCheck, productGroupEntity)
            }
        }
        // 组合商品计步器
        binding?.libMarketDialogProductDetailComboStepView?.apply {
            setNotify(true)
            enableEditor(false)
            setOnCounterListener(
                onActiveEdit = { count, active ->
                    presenter?.comboCounterCallBack(count, active)
                }
            )
        }
        // 组合商品立即购买按钮
        binding?.libMarketDialogProductDetailComboSureButton?.apply {
            setRepeatClickListener {
                LoginJumpUtils.isLoginJump(context) {
                    presenter?.clickComboBuyNowButtonCallBack()
                }
            }
        }
        // 组合商品加入购物车按钮
        binding?.libMarketDialogProductDetailComboAddShoppingCartButton?.apply {
            setRepeatClickListener {
                LoginJumpUtils.isLoginJump(context) {
                    presenter?.clickComboAddShoppingCartCallBack()
                }
            }
        }
        // 活动信息回调
        binding?.libMarketDialogProductDetailActivitySelectView?.apply {
            setBackBlock { activityEntity, isHandChoice ->
                activityEntity?.let { presenter?.activitySelectedCallBack(it, isHandChoice) }
                presenter?.resetBottomStyle()
                if (LoginJumpUtils.isLoginJump(requireContext(), false)) {
                    presenter?.requestCalcPrice()
                }
            }
        }

        //正品活动名称
        binding?.libMarketDialogProductDetailGift?.setContent {
            GaugeSelectorGiveaway()
        }


    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {

            //活动赠品
            is GiftsListEvent -> {
                presenter?.setGiftListEventCallBack(any)
            }

            //规格顶部活动赠品选择回调
            is SpecGiftsListEvent -> {
                gaugeSelectorViewModel.setGiftsListSkuCodes(any)
                gaugeSelectorViewModel.singleReachGiftActivityList[0].selectedGoods =
                    any.goodsList as ArrayList<ActivityGiftGoodsEntity>
                presenter?.setItemGiftListEventCallBack(any)
                presenter?.setItemGiftListBuyNowEventCallBack(any)
            }

        }
    }

    fun open(fm: FragmentManager) {
        try {
            super.show(fm, SpecSelectorDialog::class.simpleName)
        } catch (ignore: Exception) {
            val ft = fm.beginTransaction()
            ft.add(this, SpecSelectorDialog::class.simpleName)
            ft.commitAllowingStateLoss()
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
        binding?.libMarketDialogProductDetailProductInfo?.visibility = visible
    }

    /**
     * 设置顶部商品数据
     */
    override fun setNormalProductData(
        skuEntity: SkuEntity?,
        goodsEntity: GoodsEntity?,
        selectPropertyTips: String?,
        comboList: ArrayList<ProductGroupResponse.ProductGroupEntity>?
    ) {
        binding?.libMarketDialogProductDetailProductInfo?.apply {
            skuEntity?.let { setData(it, goodsEntity = goodsEntity) }
            selectPropertyTips?.let {
                setSelectProperty(it)
            }
            comboList?.let {
                setComboGoodsInfo(it)
            }
        }
    }

    /**
     * 设置规格选择器数据
     */
    override fun setPropertiesSelectData(goodsEntity: GoodsEntity, defaultSelectSkuCode: String) {
        binding?.libMarketDialogProductDetailPropertiesSelectView?.apply {
            setData(goodsEntity, defaultSelectSkuCode)
        }
    }

    /**
     * 设置组合商品组件数据
     */
    override fun setComboSelectData(arrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>) {
        binding?.libMarketDialogProductDetailComboProductWidget?.apply {
            setData(arrayList)
        }
    }

    /**
     * 重置组合商品数据组件
     */
    override fun resetComboSelectData(arrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>) {
        binding?.libMarketDialogProductDetailComboProductWidget?.apply {
            reset(arrayList)
        }
    }


    override fun getPerFullSkuList(list: ArrayList<String>) {
        super.getPerFullSkuList(list)
        gaugeSelectorViewModel.updateFullSkuList(list)
    }


    /**
     * 设置计步器
     */
    override fun setProductCounterData(
        minCount: Int?,
        maxCount: Int?,
        currentCount: Int?,
        visible: Int?
    ) {
        binding?.libMarketDialogProductDetailStepView?.apply {
            minCount?.let { setMin(it) }
            maxCount?.let { setMax(it) }
            currentCount?.let { text(it) }
            visible?.let { visibility = it }
        }
    }

    override fun isProductCounterNotify(isNotify: Boolean) {
        binding?.libMarketDialogProductDetailStepView?.setNotify(isNotify)
    }

    override fun enableProductCounterEditor(enableEditor: Boolean) {
        binding?.libMarketDialogProductDetailStepView?.enableEditor(enableEditor)
    }


    /**
     * 设置组合商品计步器
     */
    override fun setComboCounterData(minCount: Int?, maxCount: Int?, currentCount: Int?) {
        binding?.libMarketDialogProductDetailComboStepView?.apply {
            minCount?.let { setMin(it) }
            maxCount?.let { setMax(it) }
            currentCount?.let { text(it) }
        }
    }

    /**
     * 是否提示
     */
    override fun isComboCounterNotify(isNotify: Boolean) {
        binding?.libMarketDialogProductDetailComboStepView?.setNotify(isNotify)
    }

    override fun enableComboCounterEditor(enableEditor: Boolean) {
        binding?.libMarketDialogProductDetailComboStepView?.enableEditor(enableEditor)
    }

    /**
     * 限购提示组件
     */
    override fun setPurchaseLimitVisible(
        visible: Int?,
        data: QueryPurchaseLimitBySkuResponse.DataBean?
    ) {
        binding?.libMarketDialogProductDetailLimitPurchaseView?.apply {
            visible?.let { visibility = it }
            data?.let { setDataNew(it) }
        }
    }

    /**
     * 显示活动信息
     */
    override fun setProductActivityVisible(
        visible: Int?,
        data: MutableList<GoodsActivityEntity>?,
        quantity: Int,
        skuCode: String,
        isCombo: Boolean,
        giftsListEvent: GiftsListEvent?,
        activityCode: String?
    ) {
        binding?.libMarketDialogProductDetailActivitySelectView?.apply {
            visible?.let { visibility = it }
            data?.let {
                gaugeSelectorViewModel.refresh(it, quantity, skuCode, isCombo)
                refresh(it, quantity, skuCode, isCombo)
            }
            giftsListEvent?.let {
                setGiftsListSkuCodes(it)
            }
            activityCode?.let { setSelected(it) }
            //没有活动直接计价，如果有活动，选择活动后再计价
            if (visible == View.GONE && quantity != 0) {
                if (LoginJumpUtils.isLoginJump(requireContext(), false)) {
                    presenter?.requestCalcPrice()
                }
            }
        }
    }

    /**
     * 规格顶部活动赠品选择
     */
    override fun isShowChangeGift(singleReachGiftActivityList: MutableList<GoodsActivityEntity>?) {
        super.isShowChangeGift(singleReachGiftActivityList)
        if (singleReachGiftActivityList?.let { it.size > 0 } == true) {
            binding?.libMarketDialogProductDetailGift?.visibility = View.VISIBLE
            gaugeSelectorViewModel.updateSingleReachGift(singleReachGiftActivityList)
        } else {
            binding?.libMarketDialogProductDetailGift?.visibility = View.GONE
        }
    }

    override fun setProductTipStyleOneVisible(visible: Int) {
        binding?.libMarketDialogProductDetailTips?.visibility = visible
    }

    override fun setProductTipStyleTwoVisible(visible: Int, contentStr: String?) {
        binding?.libMarketDialogProductDetailTipsTwo?.apply {
            visibility = visible
            text = contentStr
        }
    }

    override fun setProductPreferentialTip(
        visible: Int?,
        isRefreshData: Boolean?,
        hintStr: String?,
        moneyNum: String?,
        clickBlock: (() -> Unit)?
    ) {
        binding?.libMarketDialogProductDetailMoreFavorable?.apply {
            visible?.let { visibility = it }
            isRefreshData?.let { if (it) refreshData(hintStr, moneyNum, clickBlock) }
        }
    }

    override fun setAddShoppingCartButtonVisible(visible: Int) {
        binding?.libMarketDialogProductDetailAddShoppingCartButton?.visibility = visible
    }

    /**
     * 普通商品加入购物车
     */
    override fun setAddShoppingCartButtonStyle(
        textStr: String?,
        textColor: Int?,
        backGroundColor: Int?,
        isEnabled: Boolean?,
        visible: Int?
    ) {
        binding?.libMarketDialogProductDetailAddShoppingCartButton?.apply {
            textStr?.let { text = it }
            textColor?.let {
                if (binding?.libMarketDialogProductDetailSureButton?.visibility == View.GONE) {
                    setTextColor(Color.parseColor("#FFFFFF"))
                } else {
                    setTextColor(Color.parseColor("#C50000"))
                }
            }
            backGroundColor?.let {
                setBackgroundDrawable(
                    ButtonStyleTools.ColorCorrection(
                        context,
                        it,
                        binding?.libMarketDialogProductDetailSureButton?.visibility == View.GONE
                    )
                )
            }
            setEnabled(isEnabled == true)
            visible?.let {
                setAddShoppingCartButtonVisible(it)
            }
        }
    }


    override fun setBuyNowButtonVisible(visible: Int) {
        binding?.libMarketDialogProductDetailSureButton?.visibility = visible
    }

    /**
     * 普通样式确定按钮
     */
    override fun setBuyNowButtonStyle(
        textStr: String?,
        textColor: Int?,
        backGroundColor: Int?,
        isEnabled: Boolean?
    ) {
        binding?.libMarketDialogProductDetailSureButton?.apply {
            textStr?.let { text = it }
            setEnabled(isEnabled == true)
            textColor?.let { setTextColor(it) }
            backGroundColor?.let {
                setBackgroundDrawable(
                    ButtonStyleTools.ColorCorrection(
                        context,
                        it,
                        binding?.libMarketDialogProductDetailAddShoppingCartButton?.visibility == View.GONE
                    )
                )
            }
        }
    }


    /**
     * 没有活动情况下回调
     */
    override fun noActivity(comProperty: ComProperty) {
        super.noActivity(comProperty)
        if (LoginJumpUtils.isLoginJump(requireContext(), false)) {
            presenter?.requestCalcPrice()
        }
        gaugeSelectorViewModel.refresh(
            data = comProperty.activityListData?.activityList ?: mutableListOf(),
            quantity = comProperty.currentSelectGoodsCount,
            skuCode = comProperty.currentSelectGoodsCode,
            isCombo = comProperty.currentGoodsType == GoodsType.COMBO_GOODS
        )
    }


    /**
     * 设置计价
     */
    override fun setCalcPrice(count: String) {
        binding?.libMarketDialogProductDetailComboSureButton?.apply {
            setAmountText(this, getAmountData(this.text.toString()), count)
        }

        binding?.libMarketDialogProductDetailSureButton?.apply {
            setAmountText(this, getAmountData(this.text.toString()), count)
        }
    }


    private fun getAmountData(lastText: String): String {
        if (lastText.contains("￥")) {
            val indexOfYuan = lastText.indexOf("￥")
            val result2 = if (indexOfYuan != -1) {
                lastText.substring(0, indexOfYuan)
            } else {
                lastText
            }
            return result2
        } else {
            return lastText
        }
    }


    /**
     * 金额设置
     */
    private fun setAmountText(textView: TextView, text: String, count: String) {
        if (text.contains("开售时间")) {
            return
        }
        if (text.contains("库存不足")) {
            return
        }
        if (text.contains("商品暂不可购买")) {
            return
        }
        val parts = count.split(".")
        val integerPart = parts[0]
        val decimalPart = if (parts.size > 1) parts[1] else "0" // 处理没有小数部分的情况
        val spannable = SpannableStringBuilder()
        spannable.append(text)
        val startIndex0 = spannable.length
        spannable.append("￥")
        val endIndex0 = spannable.length
        spannable.setSpan(
            RelativeSizeSpan(0.833f),
            startIndex0,
            endIndex0,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        val startIndex = spannable.length
        spannable.append(integerPart)
        val endIndex = spannable.length
        spannable.setSpan(
            RelativeSizeSpan(1.2f),
            startIndex,
            endIndex,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        ) // 12sp
        spannable.append(".")
        val startCentsIndex = spannable.length
        spannable.append(decimalPart)
        val endCentsIndex = spannable.length
        spannable.setSpan(
            RelativeSizeSpan(0.833f),
            startCentsIndex,
            endCentsIndex,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        ) // 10sp 相对于12sp的比例
        textView.text = spannable
    }

    /**
     * 组合商品确定
     */
    override fun setComboBuyNowButtonStyle(
        textStr: String?,
        textColor: Int?,
        backGroundColor: Int?,
        isEnabled: Boolean?
    ) {
        binding?.libMarketDialogProductDetailComboSureButton?.apply {
            textStr?.let { text = it }
            isEnabled?.let { setEnabled(it) }
            backGroundColor?.let {
                setBackgroundDrawable(
                    ButtonStyleTools.ColorCorrection(
                        context,
                        it,
                        binding?.libMarketDialogProductDetailComboAddShoppingCartButton?.visibility == View.GONE
                    )
                )
            }
        }
    }

    /**
     * 组合商品加入购物车
     */
    override fun setComboAddShoppingCartButtonStyle(
        textStr: String?,
        textColor: Int?,
        backGroundColor: Int?,
        isEnabled: Boolean?
    ) {
        binding?.libMarketDialogProductDetailComboAddShoppingCartButton?.apply {
            textStr?.let { text = it }
            isEnabled?.let { setEnabled(it) }
            val isFull =
                binding?.libMarketDialogProductDetailComboSureButton?.visibility == View.GONE
            backGroundColor?.let {
                setBackgroundDrawable(ButtonStyleTools.ColorCorrection(context, it, isFull))
            }
            textColor?.let {
                if (isFull) {
                    Color.WHITE
                } else {
                    textColor
                }
            }
        }
    }

    /**
     * 组合商品是否可见
     */
    override fun setComboAddShoppingAndBuyButtonVisible(visible: Int) {
        binding?.libMarketDialogProductDetailComboButtons?.visibility = visible
    }

    override fun dismissDialog() {
        try {
            dismiss()
        } catch (e: Exception) {
            trojan.exception(e)
        }
    }

    override fun showToast(content: String) {
        context?.toast(content)
    }

    override fun judgmentLoginAndBack(isJumpLogin: Boolean): Boolean {
        return context?.let { LoginJumpUtils.isLoginJump(it, isJumpLogin) } == true
    }

    override fun showLoading() {
        openModalProgress()
    }

    override fun dismissLoading() {
        closeModalProgress()
    }

    override fun showActivityInsufficient(hintList: MutableList<String>) {
        com.sisyphe.framework.view.showActivityInsufficient(
            hintList = hintList,
            mFragmentManager = childFragmentManager,
        ) {
            presenter?.showActivityInsufficientBack(it)
        }
    }

    override fun setComboAddShoppingCartButtonVisible(visible: Int) {
        binding?.libMarketDialogProductDetailComboAddShoppingCartButton?.visibility = visible
    }


    override fun setComboBuyNowButtonVisible(visible: Int) {
        binding?.libMarketDialogProductDetailComboSureButton?.visibility = visible
    }

    override fun setComboStepVisible(visible: Int) {
        binding?.libMarketDialogProductDetailComboStepView?.visibility = visible
    }

    override fun setNormalAddShoppingAndBuyButtonVisible(visible: Int) {
        binding?.libMarketDialogProductDetailButtons?.visibility = visible
    }

    override fun setProductActivityViewTag(tag: Any?) {
        binding?.libMarketDialogProductDetailActivitySelectView?.tag = tag
    }

    override fun getProductActivityViewTag(): Any? {
        return binding?.libMarketDialogProductDetailActivitySelectView?.tag
    }

    override fun getProductActivityViewVisible(): Int? {
        return binding?.libMarketDialogProductDetailActivitySelectView?.visibility
    }

    override fun setProductLimitViewTag(tag: Any?) {
        binding?.libMarketDialogProductDetailLimitPurchaseView?.tag = tag
    }

    override fun getProductLimitViewTag(): Any? {
        return binding?.libMarketDialogProductDetailLimitPurchaseView?.tag
    }

    override fun getProductLimitViewVisible(): Int? {
        return binding?.libMarketDialogProductDetailLimitPurchaseView?.visibility
    }

    override fun setNormalProductSelectProperty(content: String) {
        binding?.libMarketDialogProductDetailProductInfo?.setSelectProperty(content)
    }
}