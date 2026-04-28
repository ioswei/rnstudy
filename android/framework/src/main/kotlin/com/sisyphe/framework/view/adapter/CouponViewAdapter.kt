package com.sisyphe.framework.view.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkAdapterViewCouponBinding
import com.sisyphe.framework.image.loadImage
import com.sisyphe.gaea.entity.shoppingcart.ProductBean

/**
 * 优惠券布局-包含的商品列表
 */
class CouponViewAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<ProductBean>()
    private var clickBlock: ((Boolean, ProductBean) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibFrameworkAdapterViewCouponBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            val local = if (item.spuType == 1) {
                R.mipmap.lib_framework_pld_book_corner
            } else {
                R.mipmap.lib_framework_pld_product_corner
            }

            holder.binding.libFrameworkAdapterViewCouponCover.loadImage(
                url = item.goodsImage,
                errorResource = local,
                placeResource = local,
                radius = 2,
            )
            //显示选中状态(0否 1是)
            holder.binding.libFrameworkAdapterViewCouponCheckbox.apply {
                isChecked = item.chooseStatus != 0
//                setRepeatClickListener {
//                    clickBlock?.invoke(this.isChecked, item)
//                }
            }
            holder.binding.libFrameworkAdapterViewCouponCheckboxClick.setRepeatClickListener {
                holder.binding.libFrameworkAdapterViewCouponCheckbox.apply {
                    isChecked = !isChecked
                    clickBlock?.invoke(isChecked, item)
                }
            }
            holder.binding.libFrameworkAdapterViewCouponPrice.text = "￥${String.format("%.2f", item.goodsPrice)}"
            holder.binding.libFrameworkAdapterViewCouponCount.text = "x${item.goodsCount}"
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class MyViewHolder(val binding: LibFrameworkAdapterViewCouponBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<ProductBean>?) {
        items.apply {
            clear()
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    fun setClickBlock(clickBlock: ((Boolean, ProductBean) -> Unit)) {
        this.clickBlock = clickBlock
    }

}