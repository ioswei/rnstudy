package com.sisyphe.market.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.FocusViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.IOneKeyAddCartDialogGlue
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.AddShoppingCartEvent
import com.sisyphe.framework.event.RefreshShoppingCartCountEvent
import com.sisyphe.framework.event.ShoppingCartOfNewAddEvent
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.gaea.entity.SkuEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.read.request.ProductInfoListRequest
import com.sisyphe.gaea.pojo.request.CartExecuteCommandRequest
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnCancelListener
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnSwitchPropertiesListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketDialogCustomWebOneKeyPurchaseBinding
import com.sisyphe.market.dialog.adapter.OneKeyAddCartDialogAdapter
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import java.util.Locale
import javax.inject.Inject

/**
 * 一键加购弹窗
 */
@AndroidEntryPoint
class OneKeyAddCartDialog(
    private val productSpuCodeList: ArrayList<String> = arrayListOf(),
    private val comeFromType: IOneKeyAddCartDialogGlue.ComeFromType = IOneKeyAddCartDialogGlue.ComeFromType.CUSTOM_PAGE
) : BaseDialogFragment() {

    @Inject
    lateinit var dialogAdapter: OneKeyAddCartDialogAdapter

    private var binding: LibMarketDialogCustomWebOneKeyPurchaseBinding? = null

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val focusViewModel: FocusViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    @Autowired(name = Glue.productDetailDialog)
    @JvmField
    var skuBottomSheetGlue: IProductDetailDialogGlue? = null

    /**
     * 是否选中全部
     */
    private var isSelectAll = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibMarketDialogCustomWebOneKeyPurchaseBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //lib_market_dialog_custom
        binding?.libMarketDialogCustomOneKeyPurchaseSelectAllCheckButton?.apply {
            setRepeatClickListener {
                if (isSelectAll) {
                    isSelectAll = false
                    setCompoundDrawables(
                        AppCompatResources.getDrawable(
                            context,
                            R.drawable.lib_market_ic_selected_n
                        )?.apply {
                            setBounds(0, 0, minimumWidth, minimumHeight)
                        }, null, null, null
                    )
                    dialogAdapter.isHighAllLegallyItem(false)
                } else {
                    isSelectAll = true
                    setCompoundDrawables(
                        AppCompatResources.getDrawable(
                            context,
                            R.drawable.lib_market_ic_selected_s
                        )?.apply {
                            setBounds(0, 0, minimumWidth, minimumHeight)
                        }, null, null, null
                    )
                    dialogAdapter.isHighAllLegallyItem(true)
                }
            }

            setCompoundDrawables(
                AppCompatResources.getDrawable(
                    context,
                    R.drawable.lib_market_ic_selected_s
                )?.apply {
                    setBounds(0, 0, minimumWidth, minimumHeight)
                }, null, null, null
            )
        }

        binding?.libMarketDialogCustomOneKeyPurchaseProductRecyclerView?.apply {
            dialogAdapter.comeFromType = comeFromType
            layoutManager = LinearLayoutManager(context)
            adapter = dialogAdapter.apply {
                setOnPropertiesClickListener { goodsEntity, currentSkuCode, count, block ->
//                    openModalProgress()
//                    skuBottomSheetGlue?.glue(
//                        dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_ARTICLE_DETAIL_SWITCH_PROPERTIES,
//                        spuCode = goodsEntity.spuCode,
//                        sourceName = "文章页",
//                        fm = childFragmentManager
//                    ) {
//                        setCount(count)
//                        setSkuCode(currentSkuCode ?: "")
//                        setProductViewModel(productViewModel)
//                        setShoppingCartViewModel(shoppingCartViewModel)
//                        setOnSwitchPropertiesListener { skuEntity, currentCount, _ ->
//                            closeModalProgress()
//                            block.invoke(skuEntity, currentCount)
//                        }
//                        setOnCancelListener {
//                            closeModalProgress()
//                        }
//                    }


                    GaugeSelectorDialog().open(
                        childFragmentManager,
                        spuCode = goodsEntity.spuCode,
                        skuCode = currentSkuCode ?: "",
                        usageChannel = "CART_CHANGE_SPEC",
                        onSwitchPropertiesListener = object : OnSwitchPropertiesListener {
                            override fun setOnSwitchPropertiesListener(
                                skuEntity: SkuEntity,
                                currentCount: Int,
                                comboEntity: ProductGroupResponse.ProductGroupEntity?
                            ) {
                                closeModalProgress()
                                block.invoke(skuEntity, currentCount)
                            }
                        },

                        onCancelListener = object : OnCancelListener {
                            override fun isCancel() {
                                closeModalProgress()
                            }
                        }
                    )

                }
                setOnItemDataChangeListener { arrayList ->
                    var totalNumber = 0u
                    var totalMoney = 0.0
                    arrayList.filter { GoodsEntity.CheckButtonStatus.CHECKED == it.oneKeyPurchaseEntity.checkButtonStatus }
                        .forEach {
                            totalNumber += it.oneKeyPurchaseEntity.currentNumber
                            totalMoney += it.salePrice * it.oneKeyPurchaseEntity.currentNumber.toInt()
                        }
                    binding?.libMarketDialogCustomOneKeyPurchaseTotalNumber?.text =
                        String.format(Locale.CHINA, "小计（%d件）", totalNumber.toInt())
                    binding?.libMarketDialogCustomOneKeyPurchaseTotalMoney?.text =
                        String.format(Locale.CHINA, "%.2f", totalMoney)


                    if (arrayList.any { GoodsEntity.CheckButtonStatus.UNCHECKED == it.oneKeyPurchaseEntity.checkButtonStatus }) {
                        isSelectAll = false
                        binding?.libMarketDialogCustomOneKeyPurchaseSelectAllCheckButton?.setCompoundDrawables(
                            AppCompatResources.getDrawable(
                                context,
                                R.drawable.lib_market_ic_selected_n
                            )?.apply {
                                setBounds(0, 0, minimumWidth, minimumHeight)
                            }, null, null, null
                        )
                    } else {
                        isSelectAll = true
                        binding?.libMarketDialogCustomOneKeyPurchaseSelectAllCheckButton?.setCompoundDrawables(
                            AppCompatResources.getDrawable(
                                context,
                                R.drawable.lib_market_ic_selected_s
                            )?.apply {
                                setBounds(0, 0, minimumWidth, minimumHeight)
                            }, null, null, null
                        )
                    }
                }
                setOnRenderCallbackListener { arrayList ->
                    val uncheckedNumber =
                        arrayList.filter { GoodsEntity.CheckButtonStatus.UNCHECKED_WITHOUT_PROPERTIES == it.oneKeyPurchaseEntity.checkButtonStatus }.size
                    if (uncheckedNumber > 0) {
                        binding?.libMarketDialogCustomOneKeyPurchaseTips?.apply {
                            text = String.format(
                                Locale.CHINA,
                                "有%d件商品尚未选中，请选择商品规格",
                                uncheckedNumber
                            )
                            visibility = View.VISIBLE
                        }
                    } else {
                        binding?.libMarketDialogCustomOneKeyPurchaseTips?.visibility = View.GONE
                    }
                }
            }
            setOnTouchListener { v, _ ->
                if (true == binding?.libMarketDialogCustomOneKeyPurchaseTips?.isShown) {
                    binding?.libMarketDialogCustomOneKeyPurchaseTips?.visibility = View.GONE
                }
                v.performClick()
            }

            binding?.libMarketDialogCustomOneKeyPurchaseAddToShoppingCartButton?.setRepeatClickListener {
                val purchasingList =
                    mutableListOf<CartExecuteCommandRequest.CartExecuteCommandGoods>()
                dialogAdapter.getArrayList()
                    .filter { GoodsEntity.CheckButtonStatus.CHECKED == it.oneKeyPurchaseEntity.checkButtonStatus }
                    .forEach {
                        purchasingList.add(
                            CartExecuteCommandRequest.CartExecuteCommandGoods(
                                quantity = it.oneKeyPurchaseEntity.currentNumber.toInt(),
                                skuCode = it.exts[it.oneKeyPurchaseEntity.currentSelectIndex].skuCode,
                                spuCode = it.spuCode,
                            )
                        )
                    }

                if (0 < purchasingList.size) {
                    var skuCodes = ""
                    purchasingList.forEach { skuCodes += it.skuCode + "," }
                    purchasingList.reverse()
                    openModalProgress()
                    shoppingCartViewModel.cartExecuteCommand(CartExecuteCommandRequest(goodsList = purchasingList))
                        .observe(viewLifecycleOwner) {
                            val response = it.response
                            if (null != response) {
                                EventBus.getDefault().post(AddShoppingCartEvent())
                                EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
                                context?.toast("已加入购物车")
                            } else {
                                context?.toast(
                                    it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage
                                )
                            }
                            closeModalProgress()
                            dismiss()
                        }
                } else {
                    context?.toast("还没有选择商品哦")
                }
            }

            requestProductList()
        }

    }

    override fun getHeight(): Int {
        return if ((screenHeight - 96.px()).toInt() > 650.roundPx()) {
            650.roundPx()
        } else {
            (screenHeight - 96.px()).toInt()
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    /**
     * 请求商品列表数据
     */
    private fun requestProductList() {
        focusViewModel.getProductInfoWithSpu(ProductInfoListRequest(spuList = productSpuCodeList))
            .observe(viewLifecycleOwner) { response ->
                response.response?.let {
                    dialogAdapter.insert(it.data)
                } ?: response.errorResponse?.let {
                    context?.toast(it.errorMessage)
                }
            }
    }

    fun open(fm: FragmentManager) {
        show(fm, OneKeyAddCartDialog::class.simpleName)
    }
}