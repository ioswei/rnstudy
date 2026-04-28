package com.sisyphe.market.activity.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketItemGoodsCommentBinding

class GoodsCommentAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<CommentEntity>()
    private lateinit var mContext: Context

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return MyViewHolder(LibMarketItemGoodsCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libMarketItemGoodsCommentName.setTextColor(Color.parseColor("#FF1D1D12"))
            holder.binding.libMarketItemGoodsCommentCancelLabel.root.visibility = View.GONE
            var iconHeadDefault: Drawable? = mContext.let { ContextCompat.getDrawable(it, R.drawable.lib_framework_man) }
            var mHeadUrl = item.avatarUrl
            var mName = item.name
            if (item.status == "WRITE_OFF") {
                /*用户注销*/
                iconHeadDefault = ResourcesCompat.getDrawable(mContext.resources, R.drawable.lib_framework_ic_cancel_head, null)
                holder.binding.libMarketItemGoodsCommentName.setTextColor(Color.parseColor("#FF7A7A7A"))
                holder.binding.libMarketItemGoodsCommentCancelLabel.root.visibility = View.VISIBLE
                mHeadUrl = ""
                mName = item.userCode
            } else if (item.gender != null) {
                /*性别 UNKNOWN 未知| MALE 男| FEMALE女",*/
                if ("UNKNOWN" == item.gender || "MALE" == item.gender) {
                    iconHeadDefault = mContext.let { ContextCompat.getDrawable(it, R.drawable.lib_framework_man) }
                } else if ("FEMALE" == item.gender) {
                    iconHeadDefault = mContext.let { ContextCompat.getDrawable(it, R.drawable.lib_framework_woman) }
                }
            }

            iconHeadDefault?.let {
                holder.binding.libMarketItemGoodsCommentHead.loadSrcImage(
                    url = mHeadUrl ?: "",
                    placeDrawable = it,
                    errorDrawable = it,
                )
            }

            holder.binding.libMarketItemGoodsCommentName.apply {
                text = mName
            }
            holder.binding.libMarketItemGoodsCommentContent.text = item.content
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun insertData(data: MutableList<CommentEntity>?) {
        items.clear()
        if (!data.isNullOrEmpty()) {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    private class MyViewHolder(val binding: LibMarketItemGoodsCommentBinding) : RecyclerView.ViewHolder(binding.root)

}