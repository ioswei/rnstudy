package com.sisyphe.mirror.recyclerGallery

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillTenThemeItemXProductContentBinding
import java.util.Locale

class RecyclerGalleryContentAdapter(private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val entities by lazy { mutableListOf<GoodsEntity>() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMirrorActivityWinWillTenThemeItemXProductContentBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is Holder) {
            val productInfo: GoodsEntity = entities[position]

            val productName = productInfo.appShowName
            val price = String.format(Locale.CHINA, "%.2f", productInfo.salePrice)
            val authorNames = productInfo.authorAdapter.appendAuthorName()
            val publisher = productInfo.pressInfo.pressName
            var areaStr = if (true == productInfo.stationsDTO?.zoneName?.isEmpty()) "暂无落位信息，请咨询店内工作人员" else productInfo.stationsDTO?.zoneName
            if (true == productInfo.stationsDTO?.zoneName?.isNotEmpty() && productInfo.stationsDTO?.zoneName != "暂无落位信息，请咨询店内工作人员" && (productInfo.stationsDTO?.displayProps?.size
                    ?: 0) > 0
            ) {
                areaStr = "$areaStr."
                productInfo.stationsDTO?.displayProps?.forEach {
                    areaStr = "$areaStr$it,"
                }
                areaStr = if (true == areaStr?.contains(",")) {
                    areaStr?.substring(0, areaStr?.lastIndex ?: 0)
                } else {
                    ""
                }
            }

            holder.binding.libMirrorWinWillTenThemeGalleryRecyclerViewDescItemTitle.text = productName

            if (1 == productInfo.spuType) {
                holder.binding.libMirrorWinWillTenThemeGalleryRecyclerViewDescItemPrice.text = price
            } else if (3 == productInfo.spuType) {
                if (productInfo.minSalePrice >= productInfo.maxSalePrice) {
                    holder.binding.libMirrorWinWillTenThemeGalleryRecyclerViewDescItemPrice.apply {
                        text = String.format(Locale.CHINA, "%.2f", productInfo.minSalePrice)
                    }
                } else {
                    holder.binding.libMirrorWinWillTenThemeGalleryRecyclerViewDescItemPrice.apply {
                        text = String.format(Locale.CHINA, "%.2f-%.2f", productInfo.minSalePrice, productInfo.maxSalePrice)
                    }
                }
            } else {
                holder.binding.libMirrorWinWillTenThemeGalleryRecyclerViewDescItemPrice.text = price
            }

            holder.binding.libMirrorWinWillTenThemeGalleryRecyclerViewDescItemAuthor.text = authorNames
            holder.binding.libMirrorWinWillTenThemeGalleryRecyclerViewDescItemPublisher.text = publisher
            holder.binding.libMirrorWinWillTenThemeGalleryRecyclerViewDescItemAddressContent.text = areaStr
        }
    }

    override fun getItemCount(): Int {
        return if (entities.size > 30) {
            30
        } else {
            entities.size
        }
    }

    fun setDatas(productInfos: MutableList<GoodsEntity>) {
        entities.clear()
        productInfos.let { entities.addAll(it) }
        notifyItemRangeChanged(0, entities.size)
    }

    inner class Holder(val binding: LibMirrorActivityWinWillTenThemeItemXProductContentBinding) : RecyclerView.ViewHolder(binding.root)
}