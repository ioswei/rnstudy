package com.sisyphe.culture.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkAdapterNoMoreDataBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.CultureActivityEntity
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibCultureAdapterCultureListContentBinding
import com.sisyphe.mobile.databinding.LibCultureAdapterCultureListHeadBinding
import com.sisyphe.mobile.databinding.LibCultureAdapterNoLocalShopContentBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import com.sisyphe.toolkit.convertToTimestamp
import com.sisyphe.toolkit.convertToWeek
import com.sisyphe.toolkit.roundPx
import javax.inject.Inject

class CultureListAdapter @Inject constructor() :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val headItems = mutableListOf<CityListResponse.CityBean>()
    private val contentItems = mutableListOf<CultureActivityEntity>()
    private var noMoreItem: String? = null
    private val items = mutableListOf<Any>()
    private var hasShowHistoryData = false
    private var hasShowLocalActivity = false
    private var hasShowActivityDataTitle = false

    //只有逛店进入才会传stationCode
    private var stationCode: String = ""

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
        return if (items[position] is CultureActivityEntity) {
            val cultureActivityEntity = items[position] as CultureActivityEntity
            if (cultureActivityEntity.localActivityType == 3) {
                NO_LOCAL_SHOP_ITEM
            } else {
                CONTENT_ITEM
            }

        } else if (items[position] is CityListResponse.CityBean) {
            HEAD_ITEM
        } else {
            NO_MORE_ITEM
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            HEAD_ITEM -> {
                HeadHolder(LibCultureAdapterCultureListHeadBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            CONTENT_ITEM -> {
                Holder(LibCultureAdapterCultureListContentBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            NO_LOCAL_SHOP_ITEM -> {
                NoLocalShopAroundMore(
                    LibCultureAdapterNoLocalShopContentBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            else -> {
                NoMore(LibFrameworkAdapterNoMoreDataBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }

    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeadHolder -> {
                val item = items[position] as CityListResponse.CityBean
                // 0 黑色； 1 白色

                holder.binding.libCultureAdapterCultureListHeadArea.apply {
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

                holder.binding.libCultureAdapterCultureListHeadCalendar.apply {
                    isSelected = false
                    setRepeatClickListener {
                        ARouter.getInstance().build(Router.ActivityScope.calendarCultureList)
                            .withString(CommonConstant.BundleKey.CULTURE_ACTIVITY_CITY, item.cityAddressName)
                            .navigation()
                    }
                }
            }

            is Holder -> {
                val item = items[position] as CultureActivityEntity

                holder.binding.libCultureAdapterCultureListContentCover.loadSrcImage(
                    url = item.placardImg ?: "",
                    placeResource = com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner,
                    errorResource = com.sisyphe.framework.R.mipmap.lib_framework_pld_book_corner,
                    radius = 2.roundPx()
                )

                val areaStr = item.areaCity.replace("市", "").let {
                    if (it.length > 4) {
                        "${it.substring(0, 3)}..."
                    } else {
                        it
                    }
                }
                holder.binding.libCultureAdapterCultureListContentTitle.text = String.format("%s", item.activityName)

                holder.binding.libCultureAdapterCultureListContentArea.text = String.format("%s", areaStr)
                holder.binding.libCultureAdapterCultureListContentType.apply {
                    text = when (item.typeAttr) {
                        "1" -> "签售见面会"
                        "2" -> "分享交流会"
                        "3" -> "体验互动会"
                        "4" -> "书友体验会"
                        "5" -> "产品发布会"
                        else -> ""
                    }
                }
                holder.binding.libCultureAdapterCultureListContentTime.apply {
                    text = String.format(
                        "%s\u0020%s\u0020%s-%s",
                        item.activityStartTime?.convert("yyyy.MM.dd"),
                        item.activityStartTime?.convertToTimestamp()?.convertToWeek(),
                        item.activityStartTime?.convert("HH:mm"),
                        item.activityEndTime?.convert("HH:mm")
                    )
                }

                if (stationCode == item.stationCode && stationCode.isNotBlank()) {
                    holder.binding.libCultureAdapterCultureListContentParents.setBackgroundResource(R.drawable.shape_culture_bg_local_shop_item)
                } else {
                    if (item.localActivityType != 1) {
                        holder.binding.libCultureAdapterCultureListContentParents.setBackgroundResource(R.drawable.shape_culture_norm_bg_item)
                    }
                }

                holder.binding.libCultureAdapterCultureListContentAddress.text = item.stationName.ifEmpty { item.addressDetail }
                if (item.statusTag.isNotEmpty()) {
                    holder.binding.libCultureAdapterCultureListContentStatus.visibility = View.VISIBLE
                } else {
                    holder.binding.libCultureAdapterCultureListContentStatus.visibility = View.GONE
                }
                if ("3" == item.activityStatus) {
                    holder.binding.libCultureAdapterCultureListContentStatus.setBackgroundResource(R.drawable.lib_culture_ic_adapter_status_bg_disable)
                    holder.binding.libCultureAdapterCultureListContentStatus.setTextColor(Color.parseColor("#D7A462"))

                } else {
                    holder.binding.libCultureAdapterCultureListContentHistory.visibility = View.GONE
                    holder.binding.libCultureAdapterCultureListContentStatus.setBackgroundResource(R.drawable.lib_culture_ic_adapter_status_bg)
                    holder.binding.libCultureAdapterCultureListContentStatus.setTextColor(Color.parseColor("#046626"))
                }

                holder.binding.libCultureAdapterCultureListContentStatus.text = item.statusTag

                if (item.localActivityType != -1) {
                    when (item.localActivityType) {
                        0 -> {
                            holder.binding.libCultureAdapterCultureListContentHistory.text = "本店活动"
                            holder.binding.libCultureAdapterCultureListContentHistory.visibility = View.VISIBLE
                        }

                        1 -> {
                            holder.binding.libCultureAdapterCultureListContentHistory.text = "同城活动"
                            holder.binding.libCultureAdapterCultureListContentHistory.visibility = View.VISIBLE
                            holder.binding.libCultureAdapterCultureListContentParents.setBackgroundResource(R.drawable.shape_culture_bg_item)
                        }

                        2 -> {
                            if (stationCode.isNotBlank()) {
                                holder.binding.libCultureAdapterCultureListContentHistory.text = "同城往期活动"
                            } else {
                                holder.binding.libCultureAdapterCultureListContentHistory.text = "往期活动"
                            }
                            holder.binding.libCultureAdapterCultureListContentHistory.visibility = View.VISIBLE
                        }
                    }
                } else {
                    holder.binding.libCultureAdapterCultureListContentHistory.visibility = View.GONE
                }

                holder.itemView.setRepeatClickListener {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.cultureDetail)
                        .withString(CommonConstant.BundleKey.ACTIVITY_ID, item.activityId)
                        .navigation()
                }
            }

            is NoLocalShopAroundMore -> {


            }
        }
    }

    override fun getItemCount(): Int {
        items.apply {
            clear()
            addAll(headItems)
            addAll(contentItems)
            noMoreItem?.let {
                add(it)
            }
        }
        return items.size
    }

    inner class HeadHolder(val binding: LibCultureAdapterCultureListHeadBinding) : RecyclerView.ViewHolder(binding.root)

    inner class Holder(val binding: LibCultureAdapterCultureListContentBinding) : RecyclerView.ViewHolder(binding.root)

    inner class NoMore(val binding: LibFrameworkAdapterNoMoreDataBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 本店无文化活动
     */
    inner class NoLocalShopAroundMore(val binding: LibCultureAdapterNoLocalShopContentBinding) :
        RecyclerView.ViewHolder(binding.root)


    @SuppressLint("NotifyDataSetChanged")
    fun insertData(data: MutableList<CultureActivityEntity>?) {

        hasShowLocalActivity = false
        hasShowHistoryData = false
        hasShowActivityDataTitle = false


        if (stationCode.isNotBlank()) {
            // 筛选出 station = 1 的数据，并将 activityStatus 修改为 4
            val filteredData = data?.filter { it.stationCode == stationCode }?.toMutableList()
            filteredData?.let { filtered ->
                // 移除原数据中 station = 1 的数据
                data.removeIf { it.stationCode == stationCode }

                // 将筛选后的数据放在原数据的顶部
                data.addAll(0,filtered)
            }


            //没有本店活动
            if (filteredData == null || filteredData.size == 0) {
                data?.add(0, CultureActivityEntity(localActivityType = 3))
            }
        }

        hasShowHistoryData = false
        contentItems.apply {
            clear()
            data?.let { addAll(it) }
        }

        contentItems.forEachIndexed { index, cultureActivityEntity ->
            correctionData(cultureActivityEntity, index)
        }

        noMoreItem = null
        notifyDataSetChanged()
    }

    fun updateData(data: MutableList<CultureActivityEntity>?) {

        hasShowLocalActivity = false
        hasShowHistoryData = false
        hasShowActivityDataTitle = false


        if (stationCode.isNotBlank()) {

            // 筛选出 station = 1 的数据，并将 activityStatus 修改为 4
            val filteredData = data?.filter { it.stationCode == stationCode }?.toMutableList()

            filteredData?.let {
                // 移除原数据中 station = 1 的数据
                data.removeIf { it.stationCode == stationCode }
            }

            // 将筛选后的数据放在原数据的顶部
            var lastIndex = contentItems.indexOfLast { it.stationCode == stationCode }

            if (filteredData?.isNotEmpty() == true) {
                if (lastIndex == -1) {
                    lastIndex = 0
                }
                if (lastIndex != 0) {
                    lastIndex += 1
                }
                contentItems.addAll(lastIndex, filteredData)
            }

            //如果分页有本地门店数据，则删除本店无数据的数据
            if (filteredData != null && filteredData.size > 0) {
                contentItems.removeIf {
                    it.localActivityType == 3
                }
            }
        }

        contentItems.apply {
            data?.let { addAll(it) }
        }

        contentItems.forEachIndexed { index, cultureActivityEntity ->
            correctionData(cultureActivityEntity, index)
        }

        data?.size?.let { notifyDataSetChanged() }
    }


    private fun correctionData(cultureActivityEntity: CultureActivityEntity, position: Int) {
        if (!hasShowLocalActivity && stationCode == cultureActivityEntity.stationCode && stationCode.isNotBlank()) {
            cultureActivityEntity.localActivityType = 0
            hasShowLocalActivity = true
            //仅逛店模式下才会显示同城活动
        } else if ("3" != cultureActivityEntity.activityStatus && stationCode != cultureActivityEntity.stationCode && !hasShowActivityDataTitle && stationCode.isNotBlank()) {
            if (position != 0) {
                cultureActivityEntity.localActivityType = 1
                hasShowActivityDataTitle = true
            }
            //往期活动
        } else if ("3" == cultureActivityEntity.activityStatus && !hasShowHistoryData && position != 0 && stationCode != cultureActivityEntity.stationCode) {
            hasShowHistoryData = true
            cultureActivityEntity.localActivityType = 2
        } else {
            cultureActivityEntity.localActivityType = -1
        }
    }

    fun setStationCode(stationCode: String = "") {
        this.stationCode = stationCode
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateNoMore() {
        noMoreItem = "NO_MORE"
        notifyDataSetChanged()
    }

    companion object {
        const val HEAD_ITEM = 0
        const val CONTENT_ITEM = 1
        const val NO_MORE_ITEM = -1
        const val NO_LOCAL_SHOP_ITEM = 3
    }


}