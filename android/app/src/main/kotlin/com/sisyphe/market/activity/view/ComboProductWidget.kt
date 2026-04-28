package com.sisyphe.market.activity.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.entity.ProductGroupResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketLayoutComboProductWidgetBinding
import com.sisyphe.mobile.databinding.LibMarketLayoutComboProductWidgetItemBinding
import com.zhy.view.flowlayout.FlowLayout
import com.zhy.view.flowlayout.TagAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ComboProductWidget @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMarketLayoutComboProductWidgetBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        visibility = View.GONE
    }

    private var block: (isCheck: Boolean, productGroupEntity: ProductGroupResponse.ProductGroupEntity) -> Unit = { _, _ -> }

    fun setOnItemCheckListener(block: (isCheck: Boolean, productGroupEntity: ProductGroupResponse.ProductGroupEntity) -> Unit) {
        this.block = block
    }

    fun setData(arrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>) {
        visibility = if (arrayList.isEmpty()) {
            View.GONE
        } else {
            render(arrayList)
            View.VISIBLE
        }
    }

    fun reset(arrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>) {
        arrayList.filter { it.isSelected }.forEach { it.isSelected = false }
        render(arrayList)
    }

    private fun render(arrayList: ArrayList<ProductGroupResponse.ProductGroupEntity>) {
        binding.libMarketLayoutComboProductWidgetFlowView.apply {
            setMaxSelectCount(1)
            adapter = object : TagAdapter<ProductGroupResponse.ProductGroupEntity>(arrayList) {

                override fun getView(flowLayout: FlowLayout?, position: Int, t: ProductGroupResponse.ProductGroupEntity): View {
                    val binding: LibMarketLayoutComboProductWidgetItemBinding = LibMarketLayoutComboProductWidgetItemBinding.inflate(LayoutInflater.from(context), flowLayout, false)
                    binding.libMarketLayoutComboProductWidgetItemName.apply {
                        text = String.format("%s", t.comboName)
                        if (t.isSelected) {
                            setBackgroundResource(R.drawable.lib_market_layout_combo_product_widget_item_ic_selected)
                            setTextColor(Color.parseColor("#046626"))
                            binding.libMarketLayoutComboProductWidgetItemTag.setBackgroundResource(R.drawable.lib_market_layout_combo_product_widget_item_ic_tag_select)
                        } else {
                            setBackgroundResource(R.drawable.lib_market_layout_combo_product_widget_item_ic_unselected)
                            setTextColor(Color.parseColor("#7A7A7A"))
                            binding.libMarketLayoutComboProductWidgetItemTag.setBackgroundResource(R.drawable.lib_market_layout_combo_product_widget_item_ic_tag_unselect)
                        }
                        setOnClickListener {
                            if (arrayList[position].isSelected) {
                                arrayList.filter { it.isSelected }.forEach { it.isSelected = false }
                                arrayList[position].isSelected = false

                                block.invoke(false, t)
                            } else {
                                arrayList.filter { it.isSelected }.forEach { it.isSelected = false }
                                arrayList[position].isSelected = true

                                block.invoke(true, t)
                            }

                            notifyDataChanged()
                        }
                    }

                    if (ProductGroupResponse.ProductGroupEntity.ComboProductStatus.STOCK_NOT_ENOUGH == t.comboPreSaleControl) {
                        binding.libMarketLayoutComboProductWidgetItemTag.visibility = View.VISIBLE
                    } else {
                        binding.libMarketLayoutComboProductWidgetItemTag.visibility = View.INVISIBLE
                    }
                    return binding.root
                }
            }
        }
    }

}