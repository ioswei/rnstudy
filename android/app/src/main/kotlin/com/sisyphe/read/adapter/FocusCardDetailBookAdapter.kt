package com.sisyphe.read.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.read.ArticleProductInfo
import com.sisyphe.mobile.databinding.LibReadActivityFocusBooksItemBinding
import com.sisyphe.toolkit.onFilterShakeClick
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject


/**
 * 书单详情书封列表
 */
class FocusCardDetailBookAdapter @Inject constructor(@ActivityContext val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "文章页"

    private val totalHeight = (screenWidth * 0.45).toInt() - 56f.roundPx()

    var arrayList: MutableList<ArticleProductInfo> = mutableListOf()

    fun addAllData(mList: MutableList<ArticleProductInfo>) {
        if (mList.size < 1) {
            return
        }
        arrayList.clear()
        arrayList.addAll(mList)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bookBean = arrayList[position]
        if (holder is Holder) {
            val coverImageUrl = bookBean.image
            val spuType = bookBean.spuType

            holder.binding.libReadFocusBookItemCoverImage.apply {
                setBookWidth((totalHeight - 24f.roundPx()) / 1.5125f)
            }

            holder.itemView.onFilterShakeClick {
                jumpProductDetail(bookBean.spuCode)
            }

            if (0 == bookBean.publishStatus) {
                holder.binding.libReadFocusBookItemCoverImage.apply {
                    setImageUrl(url = "", localDrawableRes = null, spuType = spuType)
                    setShowStyleOne(spuType)
                }
            } else {
                holder.binding.libReadFocusBookItemCoverImage.apply {
                    setImageUrl(url = coverImageUrl, localDrawableRes = null, spuType = spuType)
                    setShowStyleOne(spuType)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibReadActivityFocusBooksItemBinding.inflate(LayoutInflater.from(context), parent, false))
    }

    private fun jumpProductDetail(spuCode: String) {
        jumpGoodsDetails(spuCode = spuCode, sourceFrom = sourceName)
    }

    inner class Holder(val binding: LibReadActivityFocusBooksItemBinding) : RecyclerView.ViewHolder(binding.root)
}