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
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.GoodsListVerticalItemView
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibAccountAdapterAuthorDetailGoodsMoreBinding
import com.sisyphe.mobile.databinding.LibAccountAdapterAuthorDetailGoodsOnlyBinding
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class AuthorDetailsGoodsAdapter @Inject constructor(
    @ActivityContext private val context: Context,
    private val fragmentManager: FragmentManager,
    val productViewModel: ProductViewModel,
    val shoppingCartViewModel: ShoppingCartViewModel
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "作者页"

    private val items = mutableListOf<GoodsEntity>()

    @Autowired(name = Glue.productDetailDialog)
    @JvmField
    var iSkuBottomSheetGlue: IProductDetailDialogGlue? = null

    var authorInfo: AuthorBean? = null

    init {
        ARouter.getInstance().inject(this)
    }

    override fun getItemViewType(position: Int): Int {
        return if (items.size > 1) {
            ITEM_TYPE_MORE
        } else {
            ITEM_TYPE_ONLY
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ITEM_TYPE_MORE -> MoreViewHolder(
                LibAccountAdapterAuthorDetailGoodsMoreBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            else -> OnlyViewHolder(LibAccountAdapterAuthorDetailGoodsOnlyBinding.inflate(LayoutInflater.from(parent.context), parent, false), sourceName)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (getItemViewType(position)) {
            ITEM_TYPE_MORE -> {
                (holder as MoreViewHolder).setData(items[position])
            }

            ITEM_TYPE_ONLY -> {
                (holder as OnlyViewHolder).setData(items[position])
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    private inner class OnlyViewHolder(val binding: LibAccountAdapterAuthorDetailGoodsOnlyBinding, val sourceNameX: String) : RecyclerView.ViewHolder(binding.root) {
        fun setData(item: GoodsEntity) {
            binding.root.setPadding(0f.roundPx(), 0f.roundPx(), 16f.roundPx(), 0f.roundPx())
            binding.libAccountAdapterAuthorDetailGoodsOnlyContent.apply {
                setIsShowActivity(false)
                setIsShowOperateTag(true)
                setIsShowSpecialTag(true)
                setData(item)
                sourceName = sourceNameX
                setClickBlock { clickType, goodsEntity ->
                    when (clickType) {
                        GoodsListVerticalItemView.ClickType.TYPE_ADD_CART -> {
                            if (LoginJumpUtils.isLoginJump(context, true)) {
                                if (goodsEntity.ifExpired == true) {
                                    context.toast("商品已下架")
                                } else {
//                                    iSkuBottomSheetGlue?.glue(
//                                        dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                        spuCode = goodsEntity.spuCode,
//                                        sourceName = sourceNameX,
//                                        fm = fragmentManager
//                                    ) {
//                                        setProductViewModel(productViewModel)
//                                        setShoppingCartViewModel(shoppingCartViewModel)
//                                        setOnAddShoppingCartListener { isSuccess, count ->
//                                            if (isSuccess) {
//                                                context.toast("已加入购物车")
//                                            } else {
//                                                context.toast("加入购物车失败")
//                                            }
//                                        }
//                                    }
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

                        GoodsListVerticalItemView.ClickType.TYPE_GO_DETAIL -> {
                            jumpGoodsDetails(
                                spuCode = goodsEntity.spuCode,
                                sourceFrom = sourceName
                            )
                        }
                    }
                    false
                }
            }

            // 是否显示译者提示
            when (item.goodsRelatedAuthorType) {
                2 -> {
                    binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.text = String.format("%s", "参与翻译")
                    binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.visibility = View.VISIBLE
                }

                7 -> {
                    binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.text = String.format("%s", "参与校注")
                    binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.visibility = View.VISIBLE
                }

                8 -> {
                    binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.text = String.format("%s", "参与注释")
                    binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.visibility = View.VISIBLE
                }

                else -> {
                    binding.libAccountAdapterAuthorDetailGoodsOnlyDescribe.visibility = View.GONE
                }
            }
        }
    }

    private inner class MoreViewHolder(val binding: LibAccountAdapterAuthorDetailGoodsMoreBinding) : RecyclerView.ViewHolder(binding.root) {
        fun setData(item: GoodsEntity) {
            binding.libAccountAdapterAuthorDetailGoodsMoreCoverImage.setShowPresale(item.spuAdvanceSale > 0)
            binding.libAccountAdapterAuthorDetailGoodsMoreCoverImage.setImageUrl(url = item.appImgUrl, localDrawableRes = R.mipmap.lib_framework_pld_product, spuType = item.spuType)

            binding.libAccountAdapterAuthorDetailGoodsMoreTitle.text = item.spuName

            // 是否显示译者提示
            when (item.goodsRelatedAuthorType) {
                2 -> {
                    binding.libAccountAdapterAuthorDetailGoodsMoreHint.text = String.format("%s", "参与翻译")
                    binding.libAccountAdapterAuthorDetailGoodsMoreHint.visibility = View.VISIBLE
                }

                7 -> {
                    binding.libAccountAdapterAuthorDetailGoodsMoreHint.text = String.format("%s", "参与校注")
                    binding.libAccountAdapterAuthorDetailGoodsMoreHint.visibility = View.VISIBLE
                }

                8 -> {
                    binding.libAccountAdapterAuthorDetailGoodsMoreHint.text = String.format("%s", "参与注释")
                    binding.libAccountAdapterAuthorDetailGoodsMoreHint.visibility = View.VISIBLE
                }

                else -> {
                    binding.libAccountAdapterAuthorDetailGoodsMoreHint.visibility = View.GONE
                }
            }

            binding.libAccountAdapterAuthorDetailGoodsMoreView.setRepeatClickListener {
                jumpGoodsDetails(spuCode = item.spuCode, sourceFrom = sourceName)
            }
        }
    }

    fun setData(data: MutableList<GoodsEntity>? = null) {
        items.clear()
        data?.let {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    companion object {
        const val ITEM_TYPE_ONLY = 0
        const val ITEM_TYPE_MORE = 1
    }
}