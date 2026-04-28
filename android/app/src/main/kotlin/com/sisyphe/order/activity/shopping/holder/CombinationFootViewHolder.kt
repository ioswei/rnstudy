package com.sisyphe.order.activity.shopping.holder

import android.graphics.Color
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderShoppingCartFragmentItemCombinationBottomBinding
import com.sisyphe.order.activity.shopping.bean.CombinationFootStyle
import com.sisyphe.order.activity.shopping.bean.ShopBean
import com.sisyphe.order.activity.shopping.communal.holder.CartViewHolder
import com.sisyphe.order.activity.shopping.listener.SimpleToShoppingCartItemListener
import com.sisyphe.order.fragment.shopping.adapter.ShoppingCartAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.mContext
import com.sisyphe.toolkit.toast
import dagger.hilt.android.internal.managers.FragmentComponentManager

/**
 * 组合商品尾部
 */
class CombinationFootViewHolder(val binding: LibOrderShoppingCartFragmentItemCombinationBottomBinding) : CartViewHolder(binding.root) {

    private var itemListener: SimpleToShoppingCartItemListener? = null

    private var shoppingCartAdapter: ShoppingCartAdapter? = null

    fun refreshData(shopBean: ShopBean, listener: SimpleToShoppingCartItemListener?) {
        shoppingCartAdapter = bindingAdapter as ShoppingCartAdapter?
        this.itemListener = listener

        shopBean.product?.let { productBean ->
            binding.libOrderShoppingCartFragmentItemCombinationBottomPriceLabel.visibility = View.GONE
            binding.libOrderShoppingCartFragmentItemCombinationBottomPriceSymbol.visibility = View.GONE
            binding.libOrderShoppingCartFragmentItemCombinationBottomPrice.visibility = View.GONE
            binding.libOrderShoppingCartFragmentItemCombinationBottomCount.visibility = View.GONE
            binding.libOrderShoppingCartFragmentItemCombinationBottomHint.visibility = View.GONE
            if (productBean.isExpire) {
                /* 组合已失效 */
                binding.libOrderShoppingCartFragmentItemCombinationBottomHint.apply {
                    visibility = View.VISIBLE
                    text = "组合已失效"
                }
            } else if (productBean.isComboUpdate) {
                /* 组合中商品已变更 */
                binding.libOrderShoppingCartFragmentItemCombinationBottomHint.apply {
                    visibility = View.VISIBLE
                    text = "组合中商品已变更，不支持购买"
                }
            } else if (productBean.comboDetail?.any { entity -> entity.isExpire } == true ||
                productBean.comboDetail?.any { entity -> entity.unSale == 1 } == true) {
                /* 组合中含失效商品||组合中含只送不卖 */
                binding.libOrderShoppingCartFragmentItemCombinationBottomHint.apply {
                    visibility = View.VISIBLE
                    text = "组合中含失效商品，不支持成组购买"
                }
            } else if (productBean.comboDetail?.any { entity -> entity.onSale == 0 } == true) {
                /* 组合中含未开售商品 */
                binding.libOrderShoppingCartFragmentItemCombinationBottomHint.apply {
                    visibility = View.VISIBLE
                    text = "组合中含未开售商品，不支持成组购买"
                }
            } else if ((productBean.comboDetail?.any { entity -> entity.onSale == 2 } == true) ||
                (productBean.comboDetail?.any { entity -> entity.appChannelOpen == 0 } == true)) {
                /* 组合中含已停售商品 || 组合中含app没有售卖渠道商品 */
                binding.libOrderShoppingCartFragmentItemCombinationBottomHint.apply {
                    visibility = View.VISIBLE
                    text = "组合中含未开售商品，不支持成组购买"
                }
            } else if (productBean.comboDetail?.any { entity -> entity.isAdvanceSale && entity.cartAdvanceSaleState != 0 } == true) {
                /* 组合中含预售商品 */
                if (productBean.comboDetail?.any { entity -> entity.isAdvanceSale && entity.cartAdvanceSaleState == 1 } == true) {
                    /* 预售商品未开始 */
                    binding.libOrderShoppingCartFragmentItemCombinationBottomHint.apply {
                        visibility = View.VISIBLE
                        text = "组合中含预售未开始商品，不支持成组购买"
                    }
                } else if (productBean.comboDetail?.any { entity -> entity.isAdvanceSale && entity.cartAdvanceSaleState == 2 } == true) {
                    /* 预售商品已结束 */
                    binding.libOrderShoppingCartFragmentItemCombinationBottomHint.apply {
                        visibility = View.VISIBLE
                        text = "组合中含预售已结束商品，不支持成组购买"
                    }
                } else if (productBean.comboDetail?.any { entity -> entity.isAdvanceSale && entity.cartAdvanceSaleState == 3 } == true) {
                    /* 预售商品缺货 */
                    binding.libOrderShoppingCartFragmentItemCombinationBottomHint.apply {
                        visibility = View.VISIBLE
                        text = "组合中包含缺货商品，不支持成组购买"
                    }
                } else {
                    binding.libOrderShoppingCartFragmentItemCombinationBottomHint.apply {
                        visibility = View.VISIBLE
                        text = "组合中包含预售商品，不支持成组购买"
                    }
                }
            } else if (productBean.comboDetail?.any { entity -> entity.isSoldOut } == true || productBean.isSoldOut) {
                /* 组合中含缺货商品 */
                binding.libOrderShoppingCartFragmentItemCombinationBottomHint.apply {
                    visibility = View.VISIBLE
                    text = "组合中含缺货商品，不支持成组购买"
                }
            } else {
                setBgStyle(shopBean.combinationFootStyle)
                binding.libOrderShoppingCartFragmentItemCombinationBottomPriceLabel.visibility = View.VISIBLE
                binding.libOrderShoppingCartFragmentItemCombinationBottomPriceSymbol.visibility = View.VISIBLE
                binding.libOrderShoppingCartFragmentItemCombinationBottomPrice.visibility = View.VISIBLE
                binding.libOrderShoppingCartFragmentItemCombinationBottomCount.apply {
                    visibility = View.VISIBLE
                    //加载商品数量
                    setNotify(true)
                    if (productBean.stockAmount == 0) {
                        setMin(0)
                        setMax(0)
                    } else {
                        setMin(1)
                        setMax(
                            if (productBean.stockAmount > CommonConstant.BUY_LIMIT_COUNT) {
                                CommonConstant.BUY_LIMIT_COUNT
                            } else {
                                productBean.stockAmount
                            }
                        )
                    }

                    setAllowExceedMax(true)
                    text(productBean.quantity)
                    setOnCounterListener(
                        onSub = {
                            //拦截超库存
                            val countVal = interceptMax(it, productBean)
                            itemListener?.onCountChange(
                                countVal,
                                productBean,
                                bindingAdapterPosition
                            )
                        },
                        onAdd = {
                            //拦截超库存
                            val countVal = interceptMax(it, productBean)
                            itemListener?.onCountChange(
                                countVal,
                                productBean,
                                bindingAdapterPosition
                            )
                        },
                        doEdit = {
                            dialogEditor(it, productBean, bindingAdapterPosition)
                        }
                    )
                }
                binding.libOrderShoppingCartFragmentItemCombinationBottomPrice.text = productBean.showPrice ?: "0.00"
            }

            val giftBean = productBean.giftInfo
            if (null != giftBean) {
                setGiftBean(giftBean)
                binding.shoppingCartGiftView.visibility = View.VISIBLE
            } else {
                binding.shoppingCartGiftView.visibility = View.GONE
            }
        }
    }

    /**
     * 设置赠品
     */
    private fun setGiftBean(giftBean: ProductBean.GiftBean) {
        binding.shoppingCartGiftView.insertGiftBean(giftBean)
    }

    //拦截超库存
    private fun interceptMax(count: Int, productBean: ProductBean): Int {
        val maxVal = productBean.stockAmount
        return if (count > maxVal) {
            maxVal
        } else {
            count
        }
    }

    /**
     * 修改商品数量
     */
    private fun dialogEditor(count: Int, productBean: ProductBean, position: Int) {
        val countMax = productBean.stockAmount
        val manager =
            (FragmentComponentManager.findActivity(itemView.context) as AppCompatActivity).supportFragmentManager
        SisypheFragmentDialog<Unit>(
            layoutRes = R.layout.lib_order_dialog_shoppingcart_editor,
            isCanceledOnTouchOutside = true
        ) { _, view, mDialog ->
            val content =
                view.findViewById<EditText>(R.id.lib_order_dialog_shoppingcart_editor_content)
            val sub = view.findViewById<ImageView>(R.id.lib_order_dialog_shoppingcart_editor_sub)
            val add = view.findViewById<ImageView>(R.id.lib_order_dialog_shoppingcart_editor_add)
            content?.setText("$count")
            if (count <= 1) {
                sub.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_sub)
            } else {
                sub.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_sub_enable)
            }
            if (count >= countMax) {
                add.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_add)
            } else {
                add.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_add_enable)
            }

            content.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    if ("" == s.toString()) {
                        sub.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_sub)
                        add.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_add)
                        return
                    }
                    val currentCount = s.toString().toInt()
                    if (currentCount <= 1) {
                        sub.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_sub)
                    } else {
                        sub.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_sub_enable)
                    }
                    if (currentCount >= countMax) {
                        add.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_add)
                    } else {
                        add.setImageResource(R.drawable.lib_order_dialog_shoppingcart_editor_ic_add_enable)
                    }
                    if (currentCount <= 0 || currentCount > countMax) {
                        if (System.currentTimeMillis() - (shoppingCartAdapter?.lastSystemTimeMillisToCount ?: 0) > 800) {
                            binding.root.context.toast("数量超出范围")
                        }
                        shoppingCartAdapter?.lastSystemTimeMillisToCount =
                            System.currentTimeMillis()
                        if (currentCount <= 0) {
                            content.setText("1")
                        } else {
                            content.setText("$countMax")
                        }
                    }
                    var index = s.toString().length
                    if (index == 0) {
                        index = 1
                    }

                    try {
                        content.setSelection(index)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            })

            var clickTime = 0L
            view.findViewById<TextView>(R.id.lib_order_dialog_shoppingcart_editor_btn_commit)
                ?.apply {
                    setOnClickListener {
                        if (content.text.toString().isEmpty()) {
                            val currentTimeMillis = System.currentTimeMillis()
                            if (currentTimeMillis - clickTime > 600) {
                                Toast.makeText(mContext, "请输入购买数量", Toast.LENGTH_SHORT).show()
                                clickTime = currentTimeMillis
                            }
                        } else {
                            val editCount = content.text.toString().toInt()
                            itemListener?.onCountChange(editCount, productBean, position)
                            mDialog.dismiss()
                        }
                    }
                }
            view.findViewById<TextView>(R.id.lib_order_dialog_shoppingcart_editor_btn_cancel)
                ?.apply {
                    setOnClickListener {
                        mDialog.dismiss()
                    }
                }
            sub.setRepeatClickListener {
                if (content.text.toString().trim() == "") {
                    return@setRepeatClickListener
                }
                val editCount = content.text.toString().toInt()
                if (editCount <= 1) {
                    Toast.makeText(mContext, "数量不能再少啦", Toast.LENGTH_SHORT).show()
                    return@setRepeatClickListener
                }
                content.setText((editCount - 1).toString())
            }
            add.setRepeatClickListener {
                if (content.text.toString().trim() == "") {
                    return@setRepeatClickListener
                }
                val editCount = (content.text.toString().toInt()) + 1
                content.setText(editCount.toString())

            }

        }.open(manager)
    }

    private fun setBgStyle(combinationFootStyle: CombinationFootStyle) {
        when (combinationFootStyle) {
            CombinationFootStyle.ROUNDED_CORNERS -> {
                binding.libOrderFragmentShoppingCartItemChildCl.apply {
                    setBackgroundResource(R.drawable.lib_order_shopping_cart_item_ic_corner_shape_white_bottom)
                }
                binding.libOrderFragmentShoppingCartItemChildDivide.visibility = View.GONE
            }

            CombinationFootStyle.LONG_LINE -> {
                binding.libOrderFragmentShoppingCartItemChildCl.apply {
                    setBackgroundColor(Color.parseColor("#FFFFFF"))
                }
                binding.libOrderFragmentShoppingCartItemChildDivide.apply {
                    visibility = View.VISIBLE
                    (layoutParams as ConstraintLayout.LayoutParams).apply {
                        marginStart = 0
                        marginEnd = 0
                    }
                }
            }

            CombinationFootStyle.SHORT_LINE -> {
                binding.libOrderFragmentShoppingCartItemChildCl.apply {
                    setBackgroundColor(Color.parseColor("#FFFFFF"))
                }
                binding.libOrderFragmentShoppingCartItemChildDivide.apply {
                    visibility = View.GONE
                }
            }
        }
    }
}
