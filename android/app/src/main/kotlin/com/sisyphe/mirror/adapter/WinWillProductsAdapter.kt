package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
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
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillProductsItemBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import javax.inject.Inject

/**
 * 问闻书店-商品列表
 */
class WinWillProductsAdapter @Inject constructor() : RecyclerView.Adapter<RecyclerView.ViewHolder>(), CoroutineScope by MainScope() {

    var sourceName: String = "镜像店商品列表页"

    private val arrayList: MutableList<GoodsEntity> by lazy { mutableListOf() }

    private var mContext: Context? = null

    private var storeType: Int = MirrorEnum.StoreTypeEnum.MIRROR.type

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

    fun setStoreType(type: Int) {
        storeType = type
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return Holder(LibMirrorActivityWinWillProductsItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.binding.libMirrorActivityWinWillProductsItemContent.apply {
                setIsShowPresale(false)
                //问闻书店分类商品列表 1、运营标签处理（标签已处理）2、特色标签处理（标签已处理）
                setIsShowOperateTag(true)
                setIsShowSpecialTag(true)
                setData(bean)
                sourceName = this@WinWillProductsAdapter.sourceName
                setClickBlock { clickType, goodsEntity ->
                    when (clickType) {
                        GoodsListVerticalItemView.ClickType.TYPE_ADD_CART -> {
                            if (LoginJumpUtils.isLoginJump(context, true)) {
                                if (goodsEntity.ifExpired == true) {
                                    context.toast("商品已下架")
                                } else {
                                    productViewModel?.let { productViewModel ->
                                        shoppingCartViewModel?.let { shoppingCartViewModel ->
                                            mirrorViewModel?.let { mirrorViewModel ->
                                                goodsEntity.spuCode.let { it1 ->
                                                    fragmentManager?.let { it3 ->
//                                                        iSkuBottomSheetGlue?.glue(
//                                                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                                            spuCode = it1,
//                                                            sourceName = this@WinWillProductsAdapter.sourceName,
//                                                            fm = it3
//                                                        ) {
//                                                            setStationCode(storeCurrentCode ?: "")
//                                                            setProductViewModel(productViewModel)
//                                                            setMirrorViewModel(mirrorViewModel)
//                                                            setShoppingCartViewModel(shoppingCartViewModel)
//                                                            setOnAddShoppingCartListener { isSuccess, count ->
//                                                                if (isSuccess) {
//                                                                    mContext?.toast("已加入购物车")
//                                                                } else {
//                                                                    mContext?.toast("加入购物车失败")
//                                                                }
//                                                            }
//                                                        }

                                                        GaugeSelectorDialog().open(
                                                            it3,
                                                            spuCode = it1,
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

                        GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL -> {
                            jumpGoodsDetails(
                                spuCode = goodsEntity.spuCode,
                                storeCode = storeCurrentCode ?: "",
                                sourceFrom = sourceName,
                                isGift = 1 == goodsEntity.openSearch
                            )
                            clickBlock?.invoke(CLICK_ITEM, position, goodsEntity)
                        }
                    }
                    false
                }
            }

            holder.binding.libMirrorActivityWinWillProductsItemArea.visibility = View.VISIBLE
            var areaStr = if (true == bean.stationsDTO?.zoneName?.isEmpty()) "暂无落位信息，请咨询店内工作人员" else bean.stationsDTO?.zoneName
            if (true == bean.stationsDTO?.zoneName?.isNotEmpty() && bean.stationsDTO?.zoneName != "暂无落位信息，请咨询店内工作人员" && (bean.stationsDTO?.displayProps?.size ?: 0) > 0) {
                areaStr = "$areaStr."
                bean.stationsDTO?.displayProps?.forEach {
                    areaStr = "$areaStr$it,"
                }
                areaStr = if (true == areaStr?.contains(",")) {
                    areaStr?.substring(0, areaStr?.lastIndex ?: 0)
                } else {
                    ""
                }
            }
            holder.binding.libMirrorActivityWinWillProductsItemAreaContent.text = areaStr

            if (storeType == MirrorEnum.StoreTypeEnum.WINWILL.type) {
                holder.binding.libMirrorActivityWinWillProductsItemArea.setRepeatClickListener {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.indoorMapShowActivity)
                        .withString(CommonConstant.BundleKey.SPU_CODE, bean.spuCode)
                        .withString(CommonConstant.BundleKey.STATION_CODE, storeCurrentCode)
                        .navigation()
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

    inner class Holder(var binding: LibMirrorActivityWinWillProductsItemBinding) : RecyclerView.ViewHolder(binding.root)

    companion object {
        const val CLICK_ITEM = 0
        const val CLICK_CART = 1
    }

}