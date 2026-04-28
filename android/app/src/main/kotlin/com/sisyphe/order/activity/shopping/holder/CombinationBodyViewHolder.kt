package com.sisyphe.order.activity.shopping.holder

import android.text.Spanned
import android.text.style.LeadingMarginSpan
import android.view.View
import androidx.core.text.buildSpannedString
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.setDrawableRes
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemChildBinding
import com.sisyphe.order.activity.shopping.bean.MantleBean
import com.sisyphe.order.activity.shopping.bean.ShopBean
import com.sisyphe.order.activity.shopping.communal.holder.CartViewHolder
import com.sisyphe.order.activity.shopping.listener.SimpleToShoppingCartItemListener
import com.sisyphe.order.event.CancelDelDialogEvent
import com.sisyphe.order.fragment.shopping.adapter.ShoppingCartAdapter
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import org.greenrobot.eventbus.EventBus

/**
 * 组合商品底部
 */
class CombinationBodyViewHolder(val binding: LibOrderShoppingCartFragmentItemChildBinding) :
    CartViewHolder(binding.root) {
    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = "购物车页"

    private var itemListener: SimpleToShoppingCartItemListener? = null

    private var shoppingCartAdapter: ShoppingCartAdapter? = null

    init {
        binding.libOrderFragmentShoppingCartItemMantleCollection.visibility = View.GONE
        binding.libOrderFragmentShoppingCartCheckbox.visibility = View.INVISIBLE
        binding.libOrderFragmentShoppingCartSwitchActionValidModel.visibility = View.GONE
        binding.libOrderFragmentShoppingCartCounter.visibility = View.GONE
        binding.libOrderFragmentShoppingCartAgain.visibility = View.GONE
        binding.libOrderFragmentShoppingCartItemPriceLayout.visibility = View.GONE
        binding.libOrderFragmentShoppingCartNum.visibility = View.VISIBLE
        binding.shoppingCartGiftView.visibility = View.GONE
    }

    fun refreshData(shopBean: ShopBean, listener: SimpleToShoppingCartItemListener?, fragmentManager: FragmentManager, shoppingCartAdapter: ShoppingCartAdapter) {
        this.itemListener = listener
        this.shoppingCartAdapter = shoppingCartAdapter
        binding.libOrderFragmentShoppingCartItemMantle.visibility = View.GONE
        shopBean.product?.let { productBean ->

            // 是否失效
            val isInvalid = productBean.isExpire || productBean.unSale == 1
            //加载商品封面
            binding.libOrderFragmentShoppingCartCoverImage.apply {
                setImageUrl(
                    url = if (isInvalid) "" else productBean.imgUrl,
                    localDrawableRes = null,
                    spuType = if (isInvalid) 1 else (productBean.spuType ?: 1)
                )
                setShowStyleTwo(if (isInvalid) 1 else (productBean.spuType ?: 1))
                // 预售
                setShowPresale(productBean.isAdvanceSale && !isInvalid && productBean.onSale != 2)
            }
            //包邮
            binding.libOrderFragmentShoppingCartPostLabel.apply {
                visibility = if (productBean.isSingletonFreeShipping) View.VISIBLE else View.GONE
            }
            // 加载商品名称
            binding.libOrderFragmentShoppingCartTitle.apply {
                text = buildSpannedString {
                    if (productBean.isSingletonFreeShipping) {
                        append("", LeadingMarginSpan.Standard(28f.roundPx(), 0), Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                    }
                    append(productBean.appShowName)
                }
            }
            // 作者名称
            binding.libOrderFragmentShoppingCartAuthor.apply {
                text = productBean.authorAdapter.appendAuthorName()
                visibility = if (productBean.spuType == 3 || productBean.authorAdapter.appendAuthorName().isEmpty() || isInvalid) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
            // 出版社
            binding.libOrderFragmentShoppingCartPress.apply {
                val press = if (productBean.pressInfo != null) {
                    productBean.pressInfo?.pressName ?: ""
                } else {
                    ""
                }
                text = press
                visibility = if (productBean.spuType == 3 || press.isEmpty() || isInvalid) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
            // 规格
            binding.libOrderFragmentShoppingCartSelectCategory.apply {
                visibility = if (productBean.skuPropertyLocal.isNullOrEmpty() || isInvalid) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
                setDrawableRes()
                setPadding(8f.roundPx(), 0, 8f.roundPx(), 0)
                text = productBean.skuPropertyLocal ?: ""
            }
            // 数量
            binding.libOrderFragmentShoppingCartNum.apply {
                text = "x${productBean.optionalNum}"
                visibility = if (isInvalid) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
            // 预售/下架
            if (productBean.onSale == 0 && !isInvalid) {
                /* 未开售 */
                binding.libOrderFragmentShoppingCartStatusTag.visibility = View.GONE
                binding.libOrderFragmentShoppingCartPresale.apply {
                    visibility = View.VISIBLE
                    setFrom(Router.FragmentScope.shoppingCartFragment)
                    setData(productBean)
                    setClickBlock { true }
                }
            } else {
                binding.libOrderFragmentShoppingCartStatusTag.apply {
                    text = if (isInvalid) {
                        "已失效"
                    } else if (productBean.onSale == 2 || productBean.appChannelOpen == 0) {
                        "停售"
                    } else if (productBean.isSoldOut || (productBean.isAdvanceSale && productBean.cartAdvanceSaleState == 3)) {
                        "缺货"
                    } else {
                        ""
                    }
                    visibility = if (text.toString().isNotEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
                binding.libOrderFragmentShoppingCartPresale.visibility = View.GONE
            }
            itemView.setOnLongClickListener {
                if (shopBean.combinationProduct?.isSoldOut != true && shopBean.combinationProduct?.isExpire != true) {
                    val productBeans = shoppingCartAdapter.getAllProducts()
                    productBeans.forEach {
                        it.isMantle = false
                    }
                    shopBean.combinationProduct?.isMantle = true
                    binding.libOrderFragmentShoppingCartItemMantle.visibility = View.VISIBLE
                    binding.libOrderFragmentShoppingCartItemMantle.viewTreeObserver.addOnGlobalLayoutListener {
                        createMantleBean(
                            null,
                            binding.libOrderFragmentShoppingCartItemMantleDel
                        )
                    }
                }
                true
            }
            binding.libOrderFragmentShoppingCartItemMantleDel.setRepeatClickListener {
                binding.libOrderFragmentShoppingCartItemMantle.visibility = View.GONE
                showNormalDialog(
                    contentStr = "是否删除该组合？",
                    cancelStr = "取消",
                    confirmStr = "删除",
                    mFragmentManager = fragmentManager
                ) {
                    if (it) {
                        itemListener?.onCollectionOrDel(false, shopBean.combinationProduct ?: productBean, true)
                        bindingAdapter?.notifyItemChanged(bindingAdapterPosition)
                    } else {
                        EventBus.getDefault().post(CancelDelDialogEvent(10, 10))
                    }
                }
            }
            /**
             * 跳转对应商品详情
             */
            itemView.setRepeatClickListener {
                val currentTimeMillis = System.currentTimeMillis()
                if (currentTimeMillis - (shoppingCartAdapter.lastSystemTimeMillisToItem) < 800) {
                    return@setRepeatClickListener
                }
                shoppingCartAdapter.lastSystemTimeMillisToItem = currentTimeMillis
                jumpGoodsDetails(
                    spuCode = productBean.spuCode,
                    skuCode = productBean.skuId.ifEmpty { productBean.skuCode },
                    sourceFrom = sourceName,
                    isGift = 1 == productBean.openSearch
                )
            }
        }
    }

    private fun createMantleBean(collectionView: View?, delView: View?) {
        shoppingCartAdapter?.mantleBeans?.clear()
        if (collectionView != null) {
            val location = IntArray(2)
            collectionView.getLocationOnScreen(location)
            val left = location[0]
            val top = location[1]
            val right = left + collectionView.measuredWidth
            val bottom = top + collectionView.measuredHeight
            val collectBean = MantleBean(left = left, top = top, right = right, bottom = bottom)
            shoppingCartAdapter?.mantleBeans?.add(collectBean)
        }
        if (delView != null) {
            val location = IntArray(2)
            delView.getLocationOnScreen(location)
            val left = location[0]
            val top = location[1]
            val right = left + delView.measuredWidth
            val bottom = top + delView.measuredHeight
            val delBean = MantleBean(left = left, top = top, right = right, bottom = bottom)
            shoppingCartAdapter?.mantleBeans?.add(delBean)
        }
    }

}
