package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.mobile.databinding.LibMirrorAdapterStoreDynamicDetailBinding
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import javax.inject.Inject

class StoreDynamicDetailAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    private val arrayList: MutableList<GoodsEntity> by lazy { mutableListOf() }

    var sourceName: String = ""

    var mContext: Context? = null

    @Autowired(name = Glue.productDetailDialog)
    @JvmField
    var iSkuBottomSheetGlue: IProductDetailDialogGlue? = null

    private var clickBlock: ((Int, Int, GoodsEntity) -> Unit)? = null

    var fragmentManager: FragmentManager? = null

    var productViewModel: ProductViewModel? = null

    var shoppingCartViewModel: ShoppingCartViewModel? = null

    var mirrorViewModel: MirrorViewModel? = null

    var storeCurrentCode: String? = null

    init {
        ARouter.getInstance().inject(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return Holder(LibMirrorAdapterStoreDynamicDetailBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.binding.libMirrorActivityWinWillProductsItemData.apply {
                setData(bean)
                sourceName = this@StoreDynamicDetailAdapter.sourceName
                setClickBlock { clickType, goodsEntity ->
                    when (clickType) {
                        GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL -> {
                            jumpGoodsDetails(
                                spuCode = goodsEntity.spuCode,
                                storeCode = storeCurrentCode ?: "",
                                sourceFrom = this@StoreDynamicDetailAdapter.sourceName,
                                isGift = 1 == goodsEntity.openSearch
                            )
                            clickBlock?.invoke(CLICK_ITEM, position, goodsEntity)
                        }

                        GoodsListVerticalItemView.ClickType.TYPE_ADD_CART -> {
                            if (LoginJumpUtils.isLoginJump(context, true)) {
                                if (goodsEntity.ifExpired == true) {
                                    context.toast("商品已下架")
                                } else {
                                    productViewModel?.let { productViewModel ->
                                        shoppingCartViewModel?.let { shoppingCartViewModel ->
                                            fragmentManager?.let { it3 ->
                                                mirrorViewModel?.let { mirrorViewModel ->
//                                                    iSkuBottomSheetGlue?.glue(
//                                                        dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                                        spuCode = goodsEntity.spuCode,
//                                                        sourceName = this@StoreDynamicDetailAdapter.sourceName,
//                                                        fm = it3
//                                                    ) {
//                                                        setStationCode(storeCurrentCode ?: "")
//                                                        setProductViewModel(productViewModel)
//                                                        setMirrorViewModel(mirrorViewModel)
//                                                        setShoppingCartViewModel(shoppingCartViewModel)
//                                                        setOnAddShoppingCartListener { aBoolean, count ->
//                                                            if (aBoolean) {
//                                                                mContext?.toast("已加入购物车")
//                                                            } else {
//                                                                mContext?.toast("加入购物车失败")
//                                                            }
//                                                        }
//                                                    }
                                                    GaugeSelectorDialog().open(
                                                        it3,
                                                        spuCode = goodsEntity.spuCode,
                                                        usageChannel = "CART",
                                                        onAddShoppingCartListener = object :
                                                            OnAddShoppingCartListenerCallback {
                                                            override fun onAddShoppingCartListener(
                                                                isSuccess: Boolean,
                                                                count: Int
                                                            ) {
                                                                if (isSuccess) {
                                                                    mContext?.toast("已加入购物车")
                                                                } else {
                                                                    mContext?.toast("加入购物车失败")
                                                                }
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    false
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insertData(arrayList: MutableList<GoodsEntity>) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    fun addData(arrayList: MutableList<GoodsEntity>) {
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: (Int, Int, GoodsEntity) -> Unit) {
        this.clickBlock = clickBlock
    }

    inner class Holder(var binding: LibMirrorAdapterStoreDynamicDetailBinding) : RecyclerView.ViewHolder(binding.root)

    companion object {
        const val CLICK_ITEM = 0
        const val CLICK_CART = 1
    }
}