package com.sisyphe.market.fragment

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.ActivityGiftGoodsEntity
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gaea.pojo.request.MarketActivityGiftRequest
import com.sisyphe.gaea.pojo.response.MarketActivityGiftsResponse
import com.sisyphe.market.dialog.adapter.GoodsPreferentialDetailGoodsAdapter
import com.sisyphe.mobile.databinding.LibMarketFragmentGiftsListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 赠品列表
 */
@AndroidEntryPoint
class GiftsListFragment(
    val block: (MutableMap<String, Any>?, selectedGoodsSkuIds: MutableList<String>?, selectedGoods: ArrayList<ActivityGiftGoodsEntity>?) -> Unit = { _, _, _ -> }
) : Fragment() {

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private lateinit var binding: LibMarketFragmentGiftsListBinding

    private var goodsActivityEntity: GoodsActivityEntity? = null

    private var isOnlyLook: Boolean = false

    @Inject
    lateinit var goodsPreferentialDetailGoodsAdapter: GoodsPreferentialDetailGoodsAdapter

    private var skuCode: String = ""

    /**
     * 是否是组合商品
     */
    private var isCombo: Boolean = false
    private var quantity: Int = 0
    private var from: String = ""
    private var selectedGoodsSkuIds: ArrayList<String> = arrayListOf()
    private var selectedGoods: ArrayList<ActivityGiftGoodsEntity> = arrayListOf()

    private var pageIndex = 0

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = LibMarketFragmentGiftsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        getGoodsList(true)
    }

    private fun initView() {
        goodsActivityEntity = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable("entity", GoodsActivityEntity::class.java)
        } else {
            arguments?.getParcelable("entity")
        }

        isOnlyLook = arguments?.getBoolean("onlyLook", false) ?: false

        skuCode = arguments?.getString("skuCode", "") ?: ""
        isCombo = arguments?.getBoolean(CommonConstant.BundleKey.GOODS_IS_COMBO, false) ?: false
        from = arguments?.getString(CommonConstant.BundleKey.SOURCE_FROM) ?: ""
        quantity = arguments?.getInt("quantity", 0) ?: 0
        selectedGoodsSkuIds = arguments?.getStringArrayList("selectedGoodsSkuIds") ?: arrayListOf()

        binding.libMarketFragmentGiftsListTitle.apply {
            setTitleContent(
                contentStr = if (isOnlyLook) {
                    "查看赠品"
                } else {
                    when (goodsActivityEntity?.conditionActivityType) {
                        "EXCHANGE_PURCHASE" -> "换购商品"
                        "REACH_GIFT", "EACH_REACH_GIFT" -> "选择赠品"
                        else -> "选择赠品"
                    }
                },
                fontSize = 16f
            )

            setClickBlock {
                block.invoke(null, null, null)
            }

            if (from != Router.ActivityScope.giftsListActivity) {
                setLeftIconShow(View.INVISIBLE)
                setBgColor(Color.TRANSPARENT)
            } else {
                setStateBarVisible(View.GONE)
            }
        }

        if (from == Router.ActivityScope.giftsListActivity) {
            val confirmParams = binding.libMarketFragmentGiftsListConfirm.layoutParams
            confirmParams.height = ConstraintLayout.LayoutParams.WRAP_CONTENT
            confirmParams.width = ConstraintLayout.LayoutParams.MATCH_PARENT
            binding.libMarketFragmentGiftsListConfirm.layoutParams = confirmParams
        }

        binding.libMarketFragmentGiftsListConfirm.apply {
            isSelected = true
            isEnabled = true
        }

        binding.libMarketFragmentGiftsListNum.visibility = if (isOnlyLook) {
            View.GONE
        } else {
            View.VISIBLE
        }

        binding.libMarketFragmentGiftsListContent.apply {
            adapter = goodsPreferentialDetailGoodsAdapter.apply {
                setSourceName(from)
                isOnlyLook(isOnlyLook)
                isProductDetailPage(Router.ActivityScope.giftsListActivity == from)
                setBlock { num ->
                    val allowCount =
                        if ((goodsActivityEntity?.categoryAmountMaxLimit ?: 0) - num > 0) {
                            (goodsActivityEntity?.categoryAmountMaxLimit ?: 0) - num
                        } else {
                            0
                        }
//                    val allNumStr = if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT") {
//                        "已领取${num}件，还可以领取${allowCount}件"
//                    } else {
//                        "可领取以下所有商品"
//                    }
                    val allNumStr = "已领取${num}件，还可以领取${allowCount}件"

                    binding.libMarketFragmentGiftsListNum.text = allNumStr

                    // 如果是每满赠且选中数量不等于必须数量就将提交按钮置灰
                    if (!isOnlyLook && num != 0 && goodsActivityEntity?.conditionActivityType == "EACH_REACH_GIFT" && num != goodsActivityEntity?.categoryAmountMaxLimit) {
                        binding.libMarketFragmentGiftsListConfirm.apply {
                            isSelected = false
                            isEnabled = false
                        }
                    } else {
                        binding.libMarketFragmentGiftsListConfirm.apply {
                            isSelected = true
                            isEnabled = true
                        }
                    }
                }
            }
            layoutManager = LinearLayoutManager(context)
        }
        binding.libMarketFragmentGiftsListRefresh.apply {
            setEnableRefresh(false)
            setEnableLoadMore(false)
            setOnRefreshListener {
                getGoodsList(true)
            }
            setOnLoadMoreListener {
                getGoodsList()
            }
        }
        binding.libMarketFragmentGiftsListConfirm.setRepeatClickListener {
            if (isOnlyLook) {
                block.invoke(null, null, null)
            } else {
                confirm()
            }
        }
        initFailed()
    }

    /**
     * 获取商品列表
     */
    private fun getGoodsList(isFirst: Boolean = false) {
        if (isFirst) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        val params = MarketActivityGiftRequest(
            activityCode = goodsActivityEntity?.activityCode ?: "",
            productInfoList = arrayListOf(
                MarketActivityGiftRequest.ProductEntity(
                    amount = quantity,
                    productCode = skuCode,
                    productType = if (isCombo) {
                        MarketActivityGiftRequest.ProductType.MEAL_PACKAGE
                    } else {
                        MarketActivityGiftRequest.ProductType.SKU
                    },
                )
            ),
        )

        if (isOnlyLook) {
            productViewModel.queryGiftsRegular(params).observe(viewLifecycleOwner) {
                getGoodsListOk(it)
                binding.libMarketFragmentGiftsListRefresh.apply {
                    finishRefresh()
                    finishLoadMore()
                }
            }
        } else {
            when (from) {
                Router.ActivityScope.giftsListActivity, Router.ActivityScope.COMMODITY_MATERIAL_ACTIVITY -> {
                    val giftList = mutableListOf<MarketActivityGiftRequest.GiftEntity>()
                    goodsActivityEntity?.selectedGoods?.forEach {
                        giftList.add(MarketActivityGiftRequest.GiftEntity(skuCode = it.skuCode))
                    }
                    // 是否用户放弃赠品(第一次选中活动，赠品列表默认为空，后期放弃赠品中列表不为空，但长度为0)

                    val goods = goodsActivityEntity?.selectedGoods
                    val cancelAll = if (!goods.isNullOrEmpty() && giftList.isEmpty()) 1 else 0

                    params.gifts = giftList
                    params.cancelAll = cancelAll

                    productViewModel.queryActivityGiftsBuyImmediately(params)
                        .observe(viewLifecycleOwner) {
                            getGoodsListOk(it)
                            binding.libMarketFragmentGiftsListRefresh.apply {
                                finishRefresh()
                                finishLoadMore()
                            }
                        }
                }

                else -> {
                    productViewModel.queryActivityGiftsCart(params).observe(viewLifecycleOwner) {
                        getGoodsListOk(it)
                        binding.libMarketFragmentGiftsListRefresh.apply {
                            finishRefresh()
                            finishLoadMore()
                        }
                    }
                }
            }
        }
    }

    /**
     * 获取商品成功
     */
    private fun getGoodsListOk(wrapResponse: RemoteWrapResponse<MarketActivityGiftsResponse>) {
        when (wrapResponse) {
            is RemoteWrapResponse.Error -> {
                context?.toast(wrapResponse.errorResponse?.errorMessage)
                onFailed(FailedView.V2_FAILED_FAIL)
            }

            is RemoteWrapResponse.Success -> {
                wrapResponse.response?.data?.let {
                    if (isOnlyLook) {
                        it.gifts.forEach { entity ->
                            entity.disable = true
                            entity.selected = false
                        }
                    } else {
                        it.gifts.forEach { entity ->
                            if (selectedGoodsSkuIds.isNotEmpty()) {
                                entity.selected = false
                            }
                            selectedGoodsSkuIds.forEach { skuId ->
                                val skuIdAndNum = skuId.split(",")
                                if (skuIdAndNum.isNotEmpty() && entity.skuCode == skuIdAndNum[0]) {
                                    entity.selected = true
                                    if (skuIdAndNum.size > 1 && skuIdAndNum[1].isNotEmpty()) {
                                        if (skuIdAndNum[1].toInt() > 0) {
                                            entity.currentNumberLocal = skuIdAndNum[1].toInt()
                                        }
                                    }
                                }
                            }
                        }
                    }

                    goodsActivityEntity?.categoryAmountMaxLimit = it.categoryAmount
                    setSelectedNum()
                    goodsPreferentialDetailGoodsAdapter.setData(it.gifts)
                    goodsPreferentialDetailGoodsAdapter.goodsActivityEntity = goodsActivityEntity
                }
                onFailed(FailedView.FAILED_NORMAL)
            }
        }
    }

    /**
     * 点击确定
     */
    private fun confirm() {
        val goodsList = mutableListOf<CartExecuteCommandRequest.CartExecuteCommandGoods>()
        selectedGoodsSkuIds.clear()
        selectedGoods.clear()
        val hasSelected = goodsPreferentialDetailGoodsAdapter.getNormalGoodsBeans().any {
            it.selected
        }

        if (!hasSelected) {
            Toast.makeText(activity, "请至少选择1个赠品", Toast.LENGTH_SHORT).show()
            return
        }


        goodsPreferentialDetailGoodsAdapter.getNormalGoodsBeans().forEach {
            if (it.selected) {
                goodsList.add(
                    CartExecuteCommandRequest.CartExecuteCommandGoods(
                        activityCode = goodsActivityEntity?.activityCode ?: "",
                        quantity = it.currentNumberLocal,
                        skuActivityTypeEnum = when (goodsActivityEntity?.conditionActivityType) {
                            "EXCHANGE_PURCHASE" -> {
                                /*换购*/
                                CartExecuteCommandRequest.SkuActivityTypeEnum.REDEMPTION_GOODS
                            }

                            "REACH_GIFT", "EACH_REACH_GIFT" -> {
                                /*满赠*/
                                CartExecuteCommandRequest.SkuActivityTypeEnum.GIFT_GOODS
                            }

                            else -> {
                                /*正常*/
                                CartExecuteCommandRequest.SkuActivityTypeEnum.NORMAL_GOODS
                            }
                        },
                        skuCode = it.skuCode ?: "",
                        spuCode = it.spuCode,
                    )
                )

            }
        }
        goodsPreferentialDetailGoodsAdapter.items.forEach {
            if (it.selected == true) {
                it.quantity = it.currentNumberLocal
                selectedGoods.add(it)
                it.skuCode?.let { it1 -> selectedGoodsSkuIds.add("$it1,${it.currentNumberLocal}") }
            }
        }
        if (Router.ActivityScope.giftsListActivity != from) {
            shoppingCartViewModel.cartExecuteCommand(
                CartExecuteCommandRequest(
                    giftActivityCode = goodsActivityEntity?.activityCode ?: "",
                    buggyExecuteCommandEnum = CartExecuteCommandRequest.BuggyExecuteCommand.CHANGE_GIFT_COMMAND,
                    goodsList = goodsList
                )
            ).observe(viewLifecycleOwner) {
                it.response?.let {
                    if (goodsList.isNotEmpty()) {
                        context?.toast("已加入购物车")
                    }
                    block.invoke(null, selectedGoodsSkuIds, selectedGoods)
                } ?: it.errorResponse?.let { response ->
                    if (response.errorType == ErrorType.ACTIVITY_INVALID.code) {
                        block.invoke(
                            mutableMapOf("errorCode" to ErrorType.ACTIVITY_INVALID.code),
                            null,
                            null
                        )
                    } else {
                        context?.toast(response.errorMessage)
                    }
                }
            }
        } else {
            block.invoke(null, selectedGoodsSkuIds, selectedGoods)
        }
    }

    /**
     * 设置选项数量
     */
    private fun setSelectedNum() {
//        val numStr = if (goodsActivityEntity?.conditionActivityType == "REACH_GIFT") {
//            "已领取0件，还可以领取${goodsActivityEntity?.categoryAmountMaxLimit ?: 0}件"
//        } else {
//            "可领取以下所有商品"
//        }

        val numStr = "已领取0件，还可以领取${goodsActivityEntity?.categoryAmountMaxLimit ?: 0}件"
        binding.libMarketFragmentGiftsListNum.text = numStr
    }

    private fun initFailed() {
        binding.libMarketFragmentGiftsListFailed.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding.libMarketFragmentGiftsListFailed.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libMarketFragmentGiftsListRefresh.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            //有网络
            if (goodsPreferentialDetailGoodsAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libMarketFragmentGiftsListFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libMarketFragmentGiftsListFailed.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libMarketFragmentGiftsListFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            //没有网络
            if (goodsPreferentialDetailGoodsAdapter.itemCount == 0) {
                binding.libMarketFragmentGiftsListFailed.setFailedType(FailedView.V2_NET_FAIL)
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }
}