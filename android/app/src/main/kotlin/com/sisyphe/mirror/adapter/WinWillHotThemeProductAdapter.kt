package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillHotThemeItemProductItemBinding
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx

/**
 * 镜像店-问闻书店，热门主题商品（默认展示3条）
 */
class WinWillHotThemeProductAdapter(val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = ""

    val entities = mutableListOf<GoodsEntity>()

    // 分类id（统计使用）
    var tagCode = ""

    var stationCode: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibMirrorActivityWinWillHotThemeItemProductItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val width = (screenWidth - 20.px() * 2f - 18.px() * 2f) / 3f
        val height = 150f / 100f * width
        val coverParams = ConstraintLayout.LayoutParams(width.toInt(), height.toInt())

        if (holder is MyViewHolder) {
            holder.binding.libMirrorActivityWinWillHotThemeItemProductItemCover.layoutParams =
                coverParams
            if (position == 0) {
                holder.itemView.setPadding(20.roundPx(), 0, 0, 0)
            } else {
                holder.itemView.setPadding(18.roundPx(), 0, 0, 0)
            }
            if (position == entities.size - 1) {
                holder.itemView.setPadding(18.roundPx(), 0, 20.roundPx(), 0)
            }
        }

        val productInfo: GoodsEntity = entities[position]
        val coverImageUrl = productInfo.appImgUrl
        val name = productInfo.appShowName
        val spuType = productInfo.spuType
        val spuCode = productInfo.spuCode
        if (holder is MyViewHolder) {
            //1书 3非书（文创）
            if (spuType == 3) {
                holder.binding.libMirrorActivityWinWillHotThemeItemProductItemCoverMirr.visibility = View.INVISIBLE
            } else {
                holder.binding.libMirrorActivityWinWillHotThemeItemProductItemCoverMirr.visibility = View.VISIBLE
            }
            holder.binding.libMirrorActivityWinWillHotThemeItemProductItemName.text = name

            val drawableResource = if (1 == spuType) com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner else com.sisyphe.framework.R.mipmap.lib_framework_pld_product_corner
            holder.binding.libMirrorActivityWinWillHotThemeItemProductItemCover.loadSrcImage(
                url = coverImageUrl,
                placeResource = drawableResource,
                errorResource = drawableResource,
                radius = 4
            )

            holder.itemView.setRepeatClickListener {
                //1书 3非书（文创）
                jumpGoodsDetails(
                    spuCode = spuCode,
                    storeCode = stationCode ?: "",
                    sourceFrom = sourceName,
                    isGift = 1 == productInfo.openSearch
                )
            }
        }
    }

    override fun getItemCount(): Int {
        return if (entities.size > 3) {
            3
        } else {
            entities.size
        }
    }

    fun setDatas(productInfos: MutableList<GoodsEntity>) {
        entities.clear()
        entities.addAll(productInfos)
        notifyDataSetChanged()
    }

    private class MyViewHolder(var binding: LibMirrorActivityWinWillHotThemeItemProductItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}