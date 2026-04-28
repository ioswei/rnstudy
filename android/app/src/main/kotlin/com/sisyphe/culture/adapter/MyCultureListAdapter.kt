package com.sisyphe.culture.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.CultureActivityEntity
import com.sisyphe.mobile.databinding.LibCultureAdapterMyCultureListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.qualifiers.ActivityContext
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

/**
 * 我的活动
 */
class MyCultureListAdapter @Inject constructor(@ActivityContext private val context: Context) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var block: (CultureActivityEntity) -> Unit = {}

    val items = mutableListOf<CultureActivityEntity>()

    private val chineseDays = mapOf(
        DayOfWeek.MONDAY to "（周一）",
        DayOfWeek.TUESDAY to "（周二）",
        DayOfWeek.WEDNESDAY to "（周三）",
        DayOfWeek.THURSDAY to "（周四）",
        DayOfWeek.FRIDAY to "（周五）",
        DayOfWeek.SATURDAY to "（周六）",
        DayOfWeek.SUNDAY to "（周日）"
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibCultureAdapterMyCultureListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item = items.filter { entity -> entity.isFavorites }[position]
            if (item.activityStatus == "NOT_START" && item.publishStatus == "RELEASED") {
                holder.binding.libCultureAdapterMyCultureListBg.isSelected = false
                holder.binding.libCultureAdapterMyCultureListQr.visibility = View.VISIBLE
            } else {
                holder.binding.libCultureAdapterMyCultureListBg.isSelected = true
                holder.binding.libCultureAdapterMyCultureListQr.visibility = View.GONE
            }

            ResourcesCompat.getDrawable(context.resources, R.mipmap.lib_framework_pld_book_corner, null)?.let {
                holder.binding.libCultureAdapterMyCultureListCover.setRadius(
                    topRightRadius = 14f,
                    topLeftRadius = 14f,
                )
                Glide.with(context).load(item.placardImg ?: "")
                    .transform(CenterCrop())
                    .error(com.sisyphe.mobile.R.mipmap.lib_framework_pld_banner_square)
                    .placeholder(com.sisyphe.mobile.R.mipmap.lib_framework_pld_banner_square)
                    .into(holder.binding.libCultureAdapterMyCultureListCover)
            }

            holder.binding.libCultureAdapterMyCultureListTitle.text = item.activityName ?: ""
            val timeStr = if ((item.activityStartTime?.length ?: 0) > 16 && (item.activityEndTime?.length ?: 0) > 16) {
                val startTime = item.activityStartTime?.substring(0, 10)
                // 解析日期
                val date = LocalDate.parse(startTime, DateTimeFormatter.ofPattern("yyyy-MM-dd").withLocale(Locale.CHINA))
                // 获取星期几
                val dayOfWeek = date.dayOfWeek
                val dayOfWeekString = chineseDays[dayOfWeek]
                //文案显示
                "${item.activityStartTime?.substring(0, 10)?.replace("-", ".")} $dayOfWeekString ${
                    item.activityStartTime?.substring(
                        11,
                        16
                    )
                } - ${item.activityEndTime?.substring(11, 16)}"
            } else {
                ""
            }

            holder.binding.libCultureAdapterMyCultureListTime.text = timeStr
            holder.binding.libCultureAdapterMyCultureListLocation.text = item.addressDetail
            holder.binding.libCultureAdapterMyCultureListStoreName.text = item.stationName
            holder.binding.libCultureAdapterMyCultureListButton.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.cultureDetail)
                    .withString(CommonConstant.BundleKey.ACTIVITY_ID, item.activityId)
                    .navigation()
            }

            holder.binding.libCultureAdapterMyCultureListQr.setRepeatClickListener {
                ARouter.getInstance().build(Router.ActivityScope.cultureApplySuccess)
                    .withString(CommonConstant.BundleKey.ACTIVITY_ID, item.activityId)
                    .navigation()
            }

            if (item.activityStatus == "OVER") {
                holder.binding.libCultureAdapterMyCultureListQr.visibility = View.GONE
            } else {
                holder.binding.libCultureAdapterMyCultureListQr.visibility = View.VISIBLE
            }

            //跳转导航
            holder.binding.libCultureAdapterMyCultureListStoreConstraint.setOnClickListener {
                block.invoke(item)
            }
        }
    }

    /**
     * 点击跳转功能
     */
    fun setOnClickNavigationListener(block: (CultureActivityEntity) -> Unit) {
        this.block = block
    }

    override fun getItemCount(): Int {
        return items.filter { entity -> entity.isFavorites }.size
    }

    private inner class MyViewHolder(val binding: LibCultureAdapterMyCultureListBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<CultureActivityEntity>? = null) {
        items.clear()
        data?.let { items.addAll(it) }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(data: MutableList<CultureActivityEntity>? = null) {
        data?.let { items.addAll(it) }
        notifyDataSetChanged()
    }
}