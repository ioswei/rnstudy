package com.sisyphe.culture.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.mobile.databinding.LibCultureAdapterFocusIndexCultureBinding
import com.sisyphe.mobile.databinding.LibCultureAdapterFocusIndexCultureHeadBinding
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.CultureActivityEntity
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class FocusIndexCultureAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val headItems = mutableListOf<CityListResponse.CityBean>()
    private val items = mutableListOf<CultureActivityEntity>()

    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        if (getItemViewType(holder.layoutPosition) == HEAD_ITEM) {
            val lp = holder.itemView.layoutParams
            if (lp != null && lp is StaggeredGridLayoutManager.LayoutParams) {
                lp.isFullSpan = true
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (position >= headItems.size) {
            CONTENT_ITEM
        } else {
            HEAD_ITEM
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == HEAD_ITEM) {
            HeadHolder(LibCultureAdapterFocusIndexCultureHeadBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else {
            Holder(LibCultureAdapterFocusIndexCultureBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }

    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeadHolder -> {
                val item = headItems[position]
                // 0 黑色； 1 白色

                holder.binding.libCultureAdapterFocusIndexCultureHeadArea.apply {
                    text = item.cityAddressName.replace("市", "").let {
                        if (it.length > 4) {
                            "${it.substring(0, 3)}..."
                        } else {
                            it
                        }
                    }
                    isSelected = false
                    setRepeatClickListener {
                        ARouter.getInstance().build(Router.ActivityScope.citySearch)
                            .withBoolean(CommonConstant.BundleKey.IS_INCLUDE_COUNTRY, true)
                            .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.FragmentScope.focusIndexCultureFragment)
                            .navigation()
                    }
                }
                holder.binding.libCultureAdapterFocusIndexCultureHeadCalendar.apply {
                    isSelected = false
                    setRepeatClickListener {
                        ARouter.getInstance().build(Router.ActivityScope.calendarCultureList)
                            .withString(CommonConstant.BundleKey.CULTURE_ACTIVITY_CITY, item.cityAddressName)
                            .navigation()
                    }
                }
            }

            is Holder -> {
                val item = items[position - headItems.size]
                ResourcesCompat.getDrawable(context.resources, R.mipmap.lib_framework_pld_book_corner, null)?.let {
                    holder.binding.libCultureAdapterFocusIndexCultureCover.loadSrcImage(
                        url = item.placardImg ?: "",
                        placeDrawable = it,
                        errorDrawable = it
                    )
                }

                holder.binding.libCultureAdapterFocusIndexCultureTitle.text = item.activityName
                val timeStr = if (item.activityStartTime?.length ?: 0 > 16 && item.activityEndTime?.length ?: 0 > 16) {
                    "${item.activityStartTime?.substring(0, 10)?.replace("-", ".")} ${item.activityStartTime?.substring(11, 16)} - ${item.activityEndTime?.substring(11, 16)}"
                } else {
                    ""
                }
                holder.binding.libCultureAdapterFocusIndexCultureTime.text = timeStr
                holder.binding.libCultureAdapterFocusIndexCultureAddress.text = item.addressDetail
                holder.binding.libCultureAdapterFocusIndexCultureArea.apply {
                    text = item.areaCity?.replace("市", "").let {
                        if (it?.length ?: 0 > 4) {
                            "${it?.substring(0, 3)}..."
                        } else {
                            it
                        }
                    }
                    setRepeatClickListener {
                        ARouter.getInstance().build(Router.ActivityScope.areaCultureList)
                            .withString(CommonConstant.BundleKey.CULTURE_ACTIVITY_CITY, item.areaCity)
                            .navigation()
                    }
                }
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
        return items.size + headItems.size
    }

    inner class HeadHolder(val binding: LibCultureAdapterFocusIndexCultureHeadBinding) : RecyclerView.ViewHolder(binding.root)

    inner class Holder(val binding: LibCultureAdapterFocusIndexCultureBinding) : RecyclerView.ViewHolder(binding.root)

    fun insertHeadData(data: MutableList<CityListResponse.CityBean>) {
        headItems.apply {
            clear()
            addAll(data)
        }
        notifyItemRangeChanged(0, data.size)
    }

    fun insertData(data: MutableList<CultureActivityEntity>?) {
        items.apply {
            clear()
            data?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    fun updateData(data: MutableList<CultureActivityEntity>?) {
        val startPosition = items.size + headItems.size
        items.apply {
            data?.let { addAll(it) }
        }
        data?.size?.let { notifyItemRangeChanged(startPosition, it) }
    }

    companion object {
        const val HEAD_ITEM = 0
        const val CONTENT_ITEM = 1
    }

}