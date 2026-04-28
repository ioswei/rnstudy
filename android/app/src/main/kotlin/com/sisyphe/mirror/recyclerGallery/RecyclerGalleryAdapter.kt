package com.sisyphe.mirror.recyclerGallery

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillTenThemeItemXProductCoverBinding
import com.sisyphe.toolkit.roundPx

class RecyclerGalleryAdapter(private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = ""

    var categoryCode = ""

    var storeCurrentCode: String? = null

    private val entities by lazy { mutableListOf<GoodsEntity>() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMirrorActivityWinWillTenThemeItemXProductCoverBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is Holder) {
            val productInfo: GoodsEntity = entities[position]
            val coverImageUrl = productInfo.appImgUrl
            val spuCode = productInfo.spuCode

            holder.binding.libMirrorWinWillTenThemeGalleryRecyclerViewItemCover.loadSrcImage(
                url = coverImageUrl,
                placeResource = R.mipmap.lib_framework_new_book_pld,
                errorResource = R.mipmap.lib_framework_new_book_pld,
                radius = 4.roundPx()
            )

            holder.binding.libMirrorWinWillTenThemeGalleryRecyclerViewItemCover.setRepeatClickListener {
                jumpGoodsDetails(
                    spuCode = spuCode,
                    storeCode = storeCurrentCode ?: "",
                    sourceFrom = sourceName
                )
            }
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

    inner class Holder(val binding: LibMirrorActivityWinWillTenThemeItemXProductCoverBinding) : RecyclerView.ViewHolder(binding.root)
}