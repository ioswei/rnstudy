package com.sisyphe.order.fragment.shopping.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibOrderFragmentRecommendItemBinding
import com.sisyphe.mobile.databinding.LibOrderListFragmentEmptyHeaderBinding
import java.util.Locale
import javax.inject.Inject

class RecommendXAdapter @Inject constructor() : RecyclerView.Adapter<ViewHolder>() {

    private val arrayList = arrayListOf<Any>()

    companion object {
        private const val ITEM_HEADER = 0
        private const val ITEM_NORMAL = 1
    }

    override fun getItemViewType(position: Int): Int {
        if (arrayList[position] is String) {
            return ITEM_HEADER
        } else if (arrayList[position] is GoodsEntity) {
            return ITEM_NORMAL
        }
        return super.getItemViewType(position)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return if (ITEM_HEADER == viewType) {
            HeaderHolder(LibOrderListFragmentEmptyHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else if (ITEM_NORMAL == viewType) {
            Holder(LibOrderFragmentRecommendItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else {
            Holder(LibOrderFragmentRecommendItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position] as GoodsEntity
            //-商品名称取前端展示名称，若没有前端展示名称就取商品本身的名称
            //-图片取值：取商品的app封面图
            val imageUrl = bean.appImgUrl
            val spuAdvanceSale = bean.spuAdvanceSale

            val spuType = bean.spuType
            val spuCode = bean.spuCode


            val advName = bean.operatorAdvertise //运营广告

            // 活动标签
            ProductActivityUtil.setProductActivities(
                holder.binding.libOrderProductActivity,
                bean.goodsActivityDTOS
            )

            holder.binding.libOrderRecommendCover.apply {
                setShowPresale(spuAdvanceSale > 0)
                setImageUrl(
                    url = imageUrl,
                    localDrawableRes = null,
                    spuType = spuType
                )
            }

            holder.binding.libOrderRecommendTitle.text = String.format("%s", bean.appShowName)
            holder.binding.libOrderRecommendRmbPrice.text = String.format(Locale.CHINA, "%.2f", bean.minSalePrice)

            // 商城首页-筛选分类-显示商品标签
            if (advName == null || "" == advName) {
                holder.binding.libOrderProductLabel.visibility = View.GONE
            } else {
                holder.binding.libOrderProductLabel.visibility = View.VISIBLE
                holder.binding.libOrderProductLabel.text = String.format("%s", advName)
            }
            holder.binding.libOrderRecommendRmbPriceStartTag.visibility = View.GONE

            when (spuType) {
                1 -> {
                    holder.binding.libOrderRecommendRmbPrice.text = String.format(Locale.CHINA, "%.2f", bean.salePrice)
                }

                3 -> {
                    holder.binding.libOrderRecommendRmbPrice.text = String.format(Locale.CHINA, "%.2f", bean.minSalePrice)
                }
            }

            holder.binding.root.setRepeatClickListener {
                jumpGoodsDetails(spuCode = spuCode)
            }
        }
    }

    fun insert(arrayList: List<GoodsEntity>) {
        this.arrayList.apply {
            clear()
            add("")
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    fun append(arrayList: List<GoodsEntity>) {
        this.arrayList.apply {
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibOrderFragmentRecommendItemBinding) : ViewHolder(binding.root)

    inner class HeaderHolder(val binding: LibOrderListFragmentEmptyHeaderBinding) : ViewHolder(binding.root)
}