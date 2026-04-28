package com.sisyphe.market.dialog

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MarketViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.gaea.pojo.market.request.PresaleInspectRequest
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.market.fragment.adapter.ProductGroupListAdapter
import com.sisyphe.mobile.databinding.LibMarketDialogProductGroupListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ProductGroupListDialog(private val arrayList: List<ProductGroupResponse.ProductGroupEntity>, private val skuCode: String) : BaseDialogFragment() {

    private var binding: LibMarketDialogProductGroupListBinding? = null

    @Inject
    lateinit var productGroupListAdapter: ProductGroupListAdapter

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val marketViewModel: MarketViewModel by viewModels()

    private var block: () -> Unit = {}

    fun setOnAddShoppingCartListener(block: () -> Unit) {
        this.block = block
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketDialogProductGroupListBinding.inflate(layoutInflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding?.libMarketDialogProductGroupListRoot?.layoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, 8 * screenWidth / 5).apply {
            leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
            topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
            bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
        }

        binding?.libMarketDialogProductGroupListRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = productGroupListAdapter.apply {
                setOnItemClickListener { itemClickType, productGroupPurchaseEntity, productGroupEntity ->
                    LoginJumpUtils.isLoginJump(context) {
                        when (itemClickType) {
                            ProductGroupListAdapter.ItemClickType.CLICK_ADD_TO_SHOPPING_CART -> {
                                shoppingCartViewModel.cartExecuteCommand(
                                    CartExecuteCommandRequest(
                                        goodsList = arrayListOf(
                                            CartExecuteCommandRequest.CartExecuteCommandGoods(
                                                skuCode = productGroupEntity.comboCode,
                                                spuCode = productGroupEntity.comboCode,
                                                quantity = 1,
                                                skuActivityTypeEnum = CartExecuteCommandRequest.SkuActivityTypeEnum.COMBO_GOODS,
                                                comboDetail = productGroupPurchaseEntity.pick {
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
                                    response.response?.let {
                                        context.toast("加入购物车成功")
                                        block.invoke()
                                        dismiss()
                                    } ?: response.errorResponse?.let {
                                        context.toast(it.errorMessage)
                                    }
                                }
                            }

                            ProductGroupListAdapter.ItemClickType.CLICK_PRESALE_PURCHASE -> {
                                comboPresalePurchase(context, productGroupEntity)
                            }
                        }
                    }
                }
            }
        }

        productGroupListAdapter.setData(arrayList, skuCode, childFragmentManager)

        binding?.libMarketDialogProductGroupListCloseButton?.setOnClickListener {
            dismiss()
        }
    }

    private fun comboPresalePurchase(context: Context, productGroupEntity: ProductGroupResponse.ProductGroupEntity) {
        LoginJumpUtils.isLoginJump(context) {
            marketViewModel.presaleInspect(PresaleInspectRequest(amount = 1, skuCode = productGroupEntity.comboCode, goodsTypeEnum = "COMBO", id = productGroupEntity.presaleId))
                .observe(viewLifecycleOwner) { response ->
                    response?.response?.let {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.confirmOrderNewAct)
                            .withParcelableArrayList(CommonConstant.BundleKey.PARCELABLE_JSON, assembleComboData(productGroupEntity))
                            .withString(CommonConstant.BundleKey.PRESALE_ID, productGroupEntity.presaleId)
                            .navigation()
                    } ?: response?.errorResponse?.let {
                        context.toast(it.errorMessage)
                    }
                }
        }
    }

    private fun assembleComboData(productGroupEntity: ProductGroupResponse.ProductGroupEntity): ArrayList<ProductBean> {
        val selectEntityList = productGroupEntity.comboGroupList.pick {
            val targetEntity = it.comboGroupDetails.find { goodsEntity -> goodsEntity.isCheck } ?: it.comboGroupDetails[0]
            ProductBean(
                comboName = productGroupEntity.comboName,
                optionalNum = it.optionalNum,
                spuCode = targetEntity.spuCode,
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
            )
        }

        val productList = arrayListOf<ProductBean>()
        val productBean = ProductBean(
            comboName = productGroupEntity.comboName,
            comboPrice = productGroupEntity.comboPrice,
            goodsTypeEnum = "COMBO",
            quantity = 1,
            skuCode = productGroupEntity.comboCode,
            skuId = productGroupEntity.comboCode,
            comboDetail = selectEntityList,
        )
        productList.add(productBean)
        return productList
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    fun open(fm: FragmentManager) {
        show(fm, ProductGroupListDialog::class.simpleName)
    }

}