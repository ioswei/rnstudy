package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityStoreDetailHorizontalBookshelfItemBinding

/**
 * 镜像店店铺详情，书架-书
 */
class StoreDetailHorizontalBookShelfAdapter(val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = ""

    val entities = mutableListOf<GoodsEntity>()

    var areaName: String = ""

    var storeCurrentCode: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibMirrorActivityStoreDetailHorizontalBookshelfItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val productInfo: GoodsEntity = entities[position]
        val coverImageUrl = productInfo.appImgUrl
        val name = productInfo.appShowName
        val spuType = productInfo.spuType
        val spuCode = productInfo.spuCode
        val currentZoneDetail = productInfo.stationsDTO?.currentZoneDetail
        val categoryName = productInfo.firstCategoryName
        if (holder is MyViewHolder) {
            //1书 3非书（文创）
            if (spuType == 3) {
                holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemCoverMirr.visibility = View.INVISIBLE
            } else {
                holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemCoverMirr.visibility = View.VISIBLE
            }
            holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemName.text = name

            val drawableResource = if (1 == spuType) com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner else com.sisyphe.framework.R.mipmap.lib_framework_pld_product_corner
            holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemCover.loadSrcImage(
                url = coverImageUrl,
                placeResource = drawableResource,
                errorResource = drawableResource,
                radius = 4
            )

            holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemTag.visibility = View.GONE
            if (categoryName != "" && currentZoneDetail == "A") {
                //新品区
                holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemTag.text = categoryName
                holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemTag.visibility = View.VISIBLE
                holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemTag.setBackgroundResource(R.drawable.lib_mirror_store_bookshelf_yellow_tag)
            } else if (categoryName != "" && currentZoneDetail == "B") {
                //畅销区
                holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemTag.text = categoryName
                holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemTag.visibility = View.VISIBLE
                holder.binding.libMirrorActivityStoreDetailHorizontalBookshelfItemTag.setBackgroundResource(R.drawable.lib_mirror_store_bookshelf_red_tag)
            }

            holder.itemView.setRepeatClickListener {
                jumpGoodsDetails(
                    spuCode = spuCode,
                    storeCode = storeCurrentCode ?: "",
                    sourceFrom = sourceName,
                    isGift = 1 == productInfo.openSearch
                )
            }
        }
    }

    override fun getItemCount(): Int {
        return entities.size
    }

    fun setDatas(productInfos: MutableList<GoodsEntity>) {
        entities.clear()
        entities.addAll(productInfos)
        notifyDataSetChanged()
    }

    private class MyViewHolder(var binding: LibMirrorActivityStoreDetailHorizontalBookshelfItemBinding) : RecyclerView.ViewHolder(binding.root)

}