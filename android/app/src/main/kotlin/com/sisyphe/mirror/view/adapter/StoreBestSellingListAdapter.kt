package com.sisyphe.mirror.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorAdapterStoreDetailBestSellingBinding
import java.util.Locale

class StoreBestSellingListAdapter(private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = ""

    private val arrayList = mutableListOf<GoodsEntity>()

    var storeCurrentCode: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMirrorAdapterStoreDetailBestSellingBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is Holder) {
            val bannerDataBean = arrayList[position]
            val defaultDrawableRes = when (bannerDataBean.spuType) {
                1 -> {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner
                }

                3 -> {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_product_corner
                }

                else -> {
                    com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner
                }
            }

            holder.binding.libMirrorStoreDetailBestSellingItemCover.loadSrcImage(
                url = bannerDataBean.appImgUrl,
                placeResource = defaultDrawableRes,
                errorResource = defaultDrawableRes

            )

            holder.binding.libMirrorStoreDetailBestSellingItemTitle.text = String.format(Locale.CHINA, "%s", bannerDataBean.appShowName)
            holder.binding.libMirrorStoreDetailBestSellingItemPrice.text = String.format(Locale.CHINA, "%.2f", bannerDataBean.standardPrice)

            holder.binding.root.setRepeatClickListener {
                jumpGoodsDetails(
                    spuCode = bannerDataBean.spuCode,
                    storeCode = storeCurrentCode ?: "",
                    sourceFrom = sourceName,
                    isGift = 1 == bannerDataBean.openSearch
                )
            }

            // 活动标签
            ProductActivityUtil.setProductActivities(
                holder.binding.libMirrorStoreDetailBestSellingItemProductActivity,
                bannerDataBean.goodsActivityDTOS
            )

            val categoryList = bannerDataBean.frontCategory
            if (categoryList.isNotEmpty()) {
                val categoryName = categoryList.first { !it.categoryCode.uppercase(Locale.CHINA).startsWith("HDQ") }.categoryCode.substring(0 until 2)
                when (categoryName) {
                    "A2" -> {
                        holder.binding.libMirrorStoreDetailBestSellingItemCategory.setImageResource(R.mipmap.lib_mirror_ic_store_category_literature)
                    }

                    "A3" -> {
                        holder.binding.libMirrorStoreDetailBestSellingItemCategory.setImageResource(R.mipmap.lib_mirror_ic_store_category_life)
                    }

                    "A4" -> {
                        holder.binding.libMirrorStoreDetailBestSellingItemCategory.setImageResource(R.mipmap.lib_mirror_ic_store_category_art)
                    }

                    "A5" -> {
                        holder.binding.libMirrorStoreDetailBestSellingItemCategory.setImageResource(R.mipmap.lib_mirror_ic_store_category_design)
                    }

                    "A6" -> {
                        holder.binding.libMirrorStoreDetailBestSellingItemCategory.setImageResource(R.mipmap.lib_mirror_ic_store_category_society)
                    }

                    "A7" -> {
                        holder.binding.libMirrorStoreDetailBestSellingItemCategory.setImageResource(R.mipmap.lib_mirror_ic_store_category_technology)
                    }

                    "A8" -> {
                        holder.binding.libMirrorStoreDetailBestSellingItemCategory.setImageResource(R.mipmap.lib_mirror_ic_store_category_economy)
                    }

                    "A9" -> {
                        holder.binding.libMirrorStoreDetailBestSellingItemCategory.setImageResource(R.mipmap.lib_mirror_ic_store_category_soul)
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun setData(arrayList: List<GoodsEntity>) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        notifyItemRangeChanged(0, this.arrayList.size)
    }

    inner class Holder(val binding: LibMirrorAdapterStoreDetailBestSellingBinding) : RecyclerView.ViewHolder(binding.root)
}