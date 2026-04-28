package com.sisyphe.mirror.fragment.dialog.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mobile.R
import com.sisyphe.mirror.utils.MirrorJump
import com.sisyphe.mobile.databinding.LibMirrorAdapterMirrorStoreListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class MirrorStoreClickableBubbleAdapter @Inject constructor(@ActivityContext val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    private var highlightPosition = 0

    private val arrayList = arrayListOf<StoreInfoEntity>()

    /**
     * 是否显示距离
     */
    private var isShowDistance: Boolean = true

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return Holder(LibMirrorAdapterMirrorStoreListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]

            if (position == highlightPosition) {
                holder.binding.libMirrorAdapterMirrorStoreListContainerView.setBackgroundResource(R.drawable.lib_mirror_ic_shape_mirror_list_item_highlight)
            } else {
                holder.binding.libMirrorAdapterMirrorStoreListContainerView.setBackgroundResource(R.drawable.lib_mirror_ic_shape_mirror_list_item)
            }

            holder.binding.libMirrorAdapterMirrorStoreListTitle.text = String.format("%s", bean.showName)

            holder.binding.libMirrorAdapterMirrorStoreListAddress.text =
                String.format("%s%s%s", bean.provinceAddressName, bean.cityAddressName, bean.addressDetail)

            if (bean.stationTypeText.isNotEmpty()) {
                with(holder.binding.libMirrorAdapterMirrorStoreListTagType) {
                    text = String.format("%s", bean.stationTypeText)
                    visibility = View.VISIBLE
                }
            } else {
                holder.binding.libMirrorAdapterMirrorStoreListTagType.visibility = View.GONE
            }

            val color = when (bean.stationType) {
                StoreInfoEntity.StationType.GREEN -> {
                    ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_green, null)
                }

                StoreInfoEntity.StationType.RED -> {
                    ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_red, null)
                }

                StoreInfoEntity.StationType.BLACK -> {
                    ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_black, null)
                }

                StoreInfoEntity.StationType.TOPIC -> {
                    ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_topic, null)
                }

                StoreInfoEntity.StationType.CUSTOM -> {
                    ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_custom, null)
                }

                StoreInfoEntity.StationType.FAST -> {
                    ResourcesCompat.getColor(context.resources, R.color.lib_mirror_store_fast, null)
                }
            }
            holder.binding.libMirrorAdapterMirrorStoreListTagType.setTextColor(color)
            holder.binding.libMirrorAdapterMirrorStoreListTagType.background = GradientDrawable().apply {
                cornerRadius = 8.px()
                setColor(Color.WHITE)
                setStroke(0.5f.roundPx(), color)
            }

            if (bean.stationLvText.isNotEmpty()) {
                with(holder.binding.libMirrorAdapterMirrorStoreListTagOpeningDuration) {
                    text = String.format("%s", bean.stationLvText)
                    visibility = View.VISIBLE
                }
            } else {
                holder.binding.libMirrorAdapterMirrorStoreListTagOpeningDuration.visibility = View.GONE
            }

            val distance = bean.distance
            if (0f < distance && 1.0f > distance) {
                with(holder.binding.libMirrorAdapterMirrorStoreListActionDistance) {
                    text = String.format("%.1fm", distance * 1000)
                    visibility = View.VISIBLE
                }
            } else if (1.0f <= distance) {
                with(holder.binding.libMirrorAdapterMirrorStoreListActionDistance) {
                    text = String.format("%.1fkm", distance)
                    visibility = View.VISIBLE
                }
            } else {
                holder.binding.libMirrorAdapterMirrorStoreListActionDistance.visibility = View.GONE
            }

            if (bean.isShowNearest) {
                holder.binding.libMirrorAdapterMirrorStoreListActionNearestTips.visibility = View.VISIBLE
            } else {
                holder.binding.libMirrorAdapterMirrorStoreListActionNearestTips.visibility = View.INVISIBLE
            }

            if (bean.isActivity) {
                holder.binding.libMirrorAdapterMirrorStoreListTagActivityInProgress.visibility = View.VISIBLE
            } else {
                holder.binding.libMirrorAdapterMirrorStoreListTagActivityInProgress.visibility = View.GONE
            }

            holder.binding.root.setRepeatClickListener {
                val stationCode = bean.stationCode
                if (bean.errStation) {
                    ARouter.getInstance().build(Router.ActivityScope.mirrorStoreDetailError)
                        .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                        .navigation()
                } else {
                    when (bean.mirrorType) {
                        StoreInfoEntity.MirrorType.DEFAULT -> {
                            //标准店
                            MirrorJump.jumpMirrorStoreHome(stationCode, bean.stationType)
                        }

                        StoreInfoEntity.MirrorType.TRAVEL -> {
                            //定制店-上海世茂店
                            MirrorJump.jumpMirrorTravelStoreHome(stationCode)
                        }

                        StoreInfoEntity.MirrorType.WINWILL -> {
                            //定制店-问闻书店
                            MirrorJump.jumpMirrorWinWillStoreHome(stationCode)
                        }
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    inner class Holder(var binding: LibMirrorAdapterMirrorStoreListBinding) : ViewHolder(binding.root)

    fun insert(arrayList: ArrayList<StoreInfoEntity>, highlightPosition: Int = 0) {
        this.highlightPosition = highlightPosition
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    fun setShowDistance(isShowDistance: Boolean) {
        this.isShowDistance = isShowDistance
    }
}