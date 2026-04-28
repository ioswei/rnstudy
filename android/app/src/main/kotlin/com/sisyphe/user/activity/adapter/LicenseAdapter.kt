package com.sisyphe.user.activity.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.BaseAdapter
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.mobile.R


/**
 * 营业执照
 */
class LicenseAdapter(private val context: Context, private val items: MutableList<String> = mutableListOf()) :
    BaseAdapter<String, RecyclerView.ViewHolder>(items, context) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val mItemView = LayoutInflater.from(parent.context).inflate(R.layout.lib_user_item_license, parent, false)
        return MViewHolder(mItemView)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MViewHolder) {
            ResourcesCompat.getDrawable(context.resources, R.drawable.lib_framework_ic_default_bg, null)?.apply {
                holder.ivContent.loadSrcImage(
                    url = items[position],
                    placeDrawable = this,
                    errorDrawable = this,
                    radius = 4
                )
            }
        }
    }

    fun addData(arrayList: MutableList<String>) {
        this.items.clear()
        this.items.addAll(arrayList)
        notifyDataSetChanged()
    }

    inner class MViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivContent: ImageView = itemView.findViewById(R.id.lib_user_iv_license)
    }
}