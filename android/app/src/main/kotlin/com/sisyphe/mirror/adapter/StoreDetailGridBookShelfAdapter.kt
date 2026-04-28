package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMirrorActivityStoreDetailGridBookshelfItemBinding

/**
 * 镜像店店铺详情，书架-书
 */
class StoreDetailGridBookShelfAdapter(val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    val entities = mutableListOf<GoodsEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibMirrorActivityStoreDetailGridBookshelfItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        var coverImageUrl = ""
        var name = ""
        var spuType = 1
        if (entities.size > position) {
            val productInfo: GoodsEntity = entities[position]
            coverImageUrl = productInfo.appImgUrl
            name = productInfo.appShowName ?: ""
            spuType = productInfo.spuType
        }
        if (holder is MyViewHolder) {
            holder.binding.libMirrorActivityStoreDetailGridBookshelfItemName.text = name

            val drawableResource = if (1 == spuType) R.mipmap.lib_framework_pld_book_corner else R.mipmap.lib_framework_pld_product_corner
            holder.binding.libMirrorActivityStoreDetailGridBookshelfItemCover.loadSrcImage(
                url = coverImageUrl,
                placeResource = drawableResource,
                errorResource = drawableResource,
                radius = 4
            )
        }
    }

    override fun getItemCount(): Int {
        return 2
    }

    fun setDatas(productInfos: MutableList<GoodsEntity>) {
        entities.clear()
        entities.addAll(productInfos)
        notifyDataSetChanged()
    }

    private class MyViewHolder(var binding: LibMirrorActivityStoreDetailGridBookshelfItemBinding) : RecyclerView.ViewHolder(binding.root)

}