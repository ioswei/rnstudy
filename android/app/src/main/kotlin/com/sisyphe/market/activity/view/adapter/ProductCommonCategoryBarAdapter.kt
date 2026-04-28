package com.sisyphe.market.activity.view.adapter

import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonCategoryBarItemBinding

/**
 * 分类商品列表分类（二级分类）适配器
 */
class ProductCommonCategoryBarAdapter(
    val block: (Int, MarketCategoryBean) -> Unit
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var categoryBeans: MutableList<MarketCategoryBean> =
        mutableListOf()

    /**
     * 0：图书、1：文创
     */
    private var productType = false

    private var currentCategory: MarketCategoryBean =
        MarketCategoryBean(
            categoryName = "全部",
            categoryFullName = "全部",
            categoryCode = "-1",
            isSelect = true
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
                item.categoryName
            holder.binding.libMarketLayoutProductCommonCategoryBarItemBook.text = item.categoryName
            if (productType || item.hasCulture) {
                //文创,展示图片
                holder.binding.libMarketLayoutProductCommonCategoryBarItemProduct.apply {
                    visibility = View.VISIBLE
                }
                holder.binding.libMarketLayoutProductCommonCategoryBarItemProductCover.apply {
                    borderColor = if (item.isSelect) {
                        Color.parseColor("#046626")
                    } else {
                        Color.parseColor("#00000000")
                    }
                    holder.binding.libMarketLayoutProductCommonCategoryBarItemProductCover.loadSrcImage(
                        url = item.iconUrl,
                        placeResource = com.sisyphe.framework.R.mipmap.lib_framework_pld_category,
                        errorResource = com.sisyphe.framework.R.mipmap.lib_framework_pld_category
                    )
                }
                holder.binding.libMarketLayoutProductCommonCategoryBarItemProductName.apply {
                    typeface = if (item.isSelect) {
                        setTextColor(Color.parseColor("#046626"))
                        Typeface.defaultFromStyle(Typeface.BOLD)
                    } else {
                        setTextColor(Color.parseColor("#333333"))
                        Typeface.defaultFromStyle(Typeface.NORMAL)
                    }
                }
            } else {
                //图书，不展示图片
                holder.binding.libMarketLayoutProductCommonCategoryBarItemBook.visibility =
                    View.VISIBLE
                holder.binding.libMarketLayoutProductCommonCategoryBarItemBook.apply {
                    if (item.isSelect) {
                        setTextColor(Color.parseColor("#046626"))
                        setBackgroundResource(R.drawable.lib_market_shape_blue_bg_frame_radius_16)
                    } else {
                        setTextColor(Color.parseColor("#333333"))
                        setBackgroundResource(R.drawable.lib_market_shape_gray_bg_radius_16)
                    }
                }
            }

            holder.binding.libMarketLayoutProductCommonCategoryBarItemProduct.setRepeatClickListener {
                categoryBeans.forEach { it.isSelect = false }
                item.isSelect = !item.isSelect

                holder.binding.libMarketLayoutProductCommonCategoryBarItemProduct.apply {
                    visibility = View.VISIBLE
                }
                holder.binding.libMarketLayoutProductCommonCategoryBarItemProductCover.apply {
                    borderColor = if (item.isSelect) {
                        Color.parseColor("#046626")
                    } else {
                        Color.parseColor("#00000000")
                    }
                }
                holder.binding.libMarketLayoutProductCommonCategoryBarItemProductName.apply {
                    if (item.isSelect) {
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
                categoryBeans.forEach { it.isSelect = false }
                item.isSelect = !item.isSelect
                currentCategory = item
                block.invoke(position, item)

                notifyDataSetChanged()
            }
        }

    }

    fun setAllData(beans: MutableList<MarketCategoryBean>) {
        categoryBeans.clear()
        if (beans.size > 0) {
            categoryBeans.addAll(beans)
            notifyDataSetChanged()
        }
    }

    /**
     * 设置当前需要选中的数据
     */
    fun setCurrentSelect(categoryBean: MarketCategoryBean) {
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