package com.sisyphe.user.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.databinding.LibFrameworkAdapterNoMoreDataBinding
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.mobile.databinding.LibAccountAdapterAuthorDetailGoodsOnlyBinding
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 作者图书列表页
 */
class AuthorGoodsAdapter @Inject constructor(
    @ActivityContext private val context: Context,
    private val fragmentManager: FragmentManager? = null,
    var productViewModel: ProductViewModel,
    var shoppingCartViewModel: ShoppingCartViewModel,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "作者商品列表页"

    private val items = mutableListOf<GoodsEntity>()

    @Autowired(name = Glue.productDetailDialog)
    @JvmField
    var iSkuBottomSheetGlue: IProductDetailDialogGlue? = null

    var authorInfo: AuthorBean? = null

    var isNoMoreData: Boolean = false

    init {
        ARouter.getInstance().inject(this)
    }

    override fun getItemViewType(position: Int): Int {
        return if (items.size != 0 && items.size == position) {
            ITEM_NO_MORE_DATA
        } else {
            ITEM_TYPE_GOODS
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ITEM_TYPE_GOODS -> MyViewHolder(
                LibAccountAdapterAuthorDetailGoodsOnlyBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            else -> NoMoreDataViewHolder(
                LibFrameworkAdapterNoMoreDataBinding.inflate(
                    LayoutInflater.from(
                        parent.context
                    ), parent, false
                )
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item = items[position]
            holder.binding.libAccountAdapterAuthorDetailGoodsOnlyContent.apply {
                setIsShowOperateTag(true)
                setIsShowSpecialTag(true)
                setData(item)
                sourceName = this@AuthorGoodsAdapter.sourceName
                setClickBlock { clickType, goodsEntity ->
                    when (clickType) {
                        GoodsListVerticalItemView.ClickType.TYPE_ADD_CART -> {
                            if (LoginJumpUtils.isLoginJump(context, true)) {
                                if (goodsEntity.ifExpired == true) {
                                    context.toast("商品已下架")
                                } else {
                                    fragmentManager?.let { it3 ->
//                                        iSkuBottomSheetGlue?.glue(
//                                            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                            spuCode = goodsEntity.spuCode,
//                                            sourceName = this@AuthorGoodsAdapter.sourceName,
//                                            fm = it3
//                                        ) {
//                                            setProductViewModel(productViewModel)
//                                            setShoppingCartViewModel(shoppingCartViewModel)
//                                            setOnAddShoppingCartListener { isSuccess, count ->
//                                                if (isSuccess) {
//                                                    context.toast("已加入购物车")
//                                                } else {
//                                                    context.toast("加入购物车失败")
//                                                }
//                                            }
//                                        }

                                        GaugeSelectorDialog().open(
                                            fragmentManager,
                                            spuCode = goodsEntity.spuCode,
                                            usageChannel = "CART",
                                            onAddShoppingCartListener = object :
                                                OnAddShoppingCartListenerCallback {
                                                override fun onAddShoppingCartListener(
                                                    isSuccess: Boolean,
                                                    count: Int
                                                ) {
                                                    if (isSuccess) {
                                                        context.toast("已加入购物车")
                                                    } else {
                                                        context.toast("加入购物车失败")
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL -> {
                            jumpGoodsDetails(
                                spuCode = goodsEntity.spuCode,
                                sourceFrom = sourceName,
                            )
                        }
                    }
                    false
                }
            }

            // 是否显示译者提示
            when (item.goodsRelatedAuthorType) {
                2 -> {
                    holder.binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.text =
                        String.format("%s", "参与翻译")
                    holder.binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.visibility =
                        View.VISIBLE
                }

                7 -> {
                    holder.binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.text =
                        String.format("%s", "参与校注")
                    holder.binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.visibility =
                        View.VISIBLE
                }

                8 -> {
                    holder.binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.text =
                        String.format("%s", "参与注释")
                    holder.binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.visibility =
                        View.VISIBLE
                }

                else -> {
                    holder.binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.visibility =
                        View.GONE
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return if (isNoMoreData && items.size > 0) {
            items.size + 1
        } else {
            items.size
        }
    }

    private inner class MyViewHolder(val binding: LibAccountAdapterAuthorDetailGoodsOnlyBinding) :
        RecyclerView.ViewHolder(binding.root)

    private inner class NoMoreDataViewHolder(binding: LibFrameworkAdapterNoMoreDataBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun setData(data: MutableList<GoodsEntity>? = null) {
        items.clear()
        data?.let { items.addAll(data) }
        notifyDataSetChanged()
    }

    fun addData(data: MutableList<GoodsEntity>? = null) {
        data?.let { items.addAll(data) }
        notifyDataSetChanged()
    }

    companion object {
        const val ITEM_TYPE_GOODS = 0
        const val ITEM_NO_MORE_DATA = 1
    }

}