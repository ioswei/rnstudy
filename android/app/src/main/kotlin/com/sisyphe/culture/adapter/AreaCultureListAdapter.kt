package com.sisyphe.culture.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.mobile.databinding.LibCultureAdapterAreaCultureListBinding
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.CultureActivityEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class AreaCultureListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<CultureActivityEntity>()
    var clickBlock: ((MutableMap<String, Any>) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ContentViewHolder(LibCultureAdapterAreaCultureListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is ContentViewHolder -> {
                val item = items[position]
                ResourcesCompat.getDrawable(context.resources, R.mipmap.lib_framework_pld_book_corner, null)?.let {
                    holder.binding.libCultureAdapterAreaCultureListCover.loadSrcImage(
                        url = item.placardImg ?: "",
                        placeDrawable = it,
                        errorDrawable = it
                    )
                }

                holder.binding.libCultureAdapterAreaCultureListTitle.text = item.activityName
                val timeStr = if (item.activityStartTime?.length ?: 0 > 16 && item.activityEndTime?.length ?: 0 > 16) {
                    "${item.activityStartTime?.substring(0, 10)?.replace("-", ".")} ${item.activityStartTime?.substring(11, 16)} - ${item.activityEndTime?.substring(11, 16)}"
                } else {
                    ""
                }
                holder.binding.libCultureAdapterAreaCultureListType.apply {
                    text = when (item.typeAttr) {
                        "1" -> "签售见面会"
                        "2" -> "分享交流会"
                        "3" -> "体验互动会"
                        "4" -> "书友体验会"
                        "5" -> "产品发布会"
                        else -> ""
                    }
                }
                holder.binding.libCultureAdapterAreaCultureListTime.text = timeStr
                holder.binding.libCultureAdapterAreaCultureListAddress.text = item.addressDetail
                holder.itemView.setRepeatClickListener {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.cultureDetail)
                        .withString(CommonConstant.BundleKey.ACTIVITY_ID, item.activityId)
                        .navigation()
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    private inner class ContentViewHolder(val binding: LibCultureAdapterAreaCultureListBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun insertData(data: MutableList<CultureActivityEntity>?) {
        items.apply {
            clear()
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(data: MutableList<CultureActivityEntity>?) {
        items.apply {
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

}