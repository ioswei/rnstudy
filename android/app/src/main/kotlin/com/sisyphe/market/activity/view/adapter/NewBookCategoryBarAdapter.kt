package com.sisyphe.market.activity.view.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.market.response.MarketFrontCategoryResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonCategoryBarItemBinding

/**
 * 新书速递分类商品列表分类适配器
 */
class NewBookCategoryBarAdapter(
    val block: (Int, MarketFrontCategoryResponse.FrontCategoryEntity) -> Unit
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var categoryBeans: MutableList<MarketFrontCategoryResponse.FrontCategoryEntity> =
        mutableListOf()

    /**
     * 0：图书、1：文创
     */
    private var productType = false

    private var currentCategory: MarketFrontCategoryResponse.FrontCategoryEntity =
        MarketFrontCategoryResponse.FrontCategoryEntity(
            name = "全部",
            frontCategoryCode = "-1",
            _isChecked = true
        )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(
            LibMarketLayoutProductCommonCategoryBarItemBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    override fun getItemCount(): Int = categoryBeans.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (categoryBeans.size <= position) {
            return
        }
        if (holder is Holder) {
            val item = categoryBeans[position]
            holder.binding.libMarketLayoutProductCommonCategoryBarItemBook.visibility = View.GONE
            holder.binding.libMarketLayoutProductCommonCategoryBarItemProduct.visibility =
                View.GONE
            holder.binding.libMarketLayoutProductCommonCategoryBarItemProductName.text =
                item.name
            holder.binding.libMarketLayoutProductCommonCategoryBarItemBook.text = item.name
            //图书，不展示图片
            holder.binding.libMarketLayoutProductCommonCategoryBarItemBook.visibility =
                View.VISIBLE
            holder.binding.libMarketLayoutProductCommonCategoryBarItemBook.apply {
                if (item._isChecked) {
                    setTextColor(Color.parseColor("#046626"))
                    setBackgroundResource(R.drawable.lib_market_shape_blue_bg_frame_radius_16)
                } else {
                    setTextColor(Color.parseColor("#333333"))
                    setBackgroundResource(R.drawable.lib_market_shape_gray_bg_radius_16)
                }
            }

            holder.binding.libMarketLayoutProductCommonCategoryBarItemProduct.setRepeatClickListener {
                categoryBeans.forEach { it._isChecked = false }
                item._isChecked = !item._isChecked

                holder.binding.libMarketLayoutProductCommonCategoryBarItemProduct.apply {
                    visibility = View.VISIBLE
                }
                holder.binding.libMarketLayoutProductCommonCategoryBarItemProductCover.apply {
                    borderColor = if (item._isChecked) {
                        Color.parseColor("#046626")
                    } else {
                        Color.parseColor("#00000000")
                    }
                }
                holder.binding.libMarketLayoutProductCommonCategoryBarItemProductName.apply {
                    if (item._isChecked) {
                        setTextColor(Color.parseColor("#046626"))
                    } else {
                        setTextColor(Color.parseColor("#333333"))
                    }
                }
                currentCategory = item
                block.invoke(position, item)

                notifyDataSetChanged()
            }
            holder.binding.libMarketLayoutProductCommonCategoryBarItemBook.setRepeatClickListener {
                categoryBeans.forEach { it._isChecked = false }
                item._isChecked = !item._isChecked
                currentCategory = item
                block.invoke(position, item)

                notifyDataSetChanged()
            }
        }

    }

    fun setAllData(beans: MutableList<MarketFrontCategoryResponse.FrontCategoryEntity>) {
        categoryBeans.clear()
        if (beans.size > 0) {
            categoryBeans.addAll(beans)
            notifyDataSetChanged()
        }
    }

    /**
     * 设置当前需要选中的数据
     */
    fun setCurrentSelect(categoryBean: MarketFrontCategoryResponse.FrontCategoryEntity) {
        this.currentCategory = categoryBean
        notifyDataSetChanged()
    }

    /**
     * 0：图书、1：文创
     */
    fun setProductType(type: Boolean) {
        productType = type
    }

    class Holder(val binding: LibMarketLayoutProductCommonCategoryBarItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}