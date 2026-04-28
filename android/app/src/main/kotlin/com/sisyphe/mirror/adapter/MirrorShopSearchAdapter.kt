package com.sisyphe.mirror.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mobile.R
import com.sisyphe.mirror.utils.MirrorJump
import com.sisyphe.mobile.databinding.LibMirrorShopSearchItemLayoutBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 *Created by chm
 *on 2020/12/25
 */
class MirrorShopSearchAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<MirrorShopSearchAdapter.ViewHolder>() {

    var datas = mutableListOf<StoreInfoEntity>()

    var cityName: String = ""

    private var clickBlock: ((Int, Int, StoreInfoEntity) -> Unit)? = null

    /**
     * 是否显示距离
     */
    var locationCity = ""

    /**
     * 页面来源 [Router.ActivityScope.shopSearch] [Router.FragmentScope.STORE_INDEX_FRAGMENT]
     */
    var sourceFrom = ""

    private var onItemClickListener: (storeInfoEntity: StoreInfoEntity) -> Unit = {}

    fun setOnItemClickListener(onItemClickListener: (storeInfoEntity: StoreInfoEntity) -> Unit) {
        this.onItemClickListener = onItemClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val mViewBinding = LibMirrorShopSearchItemLayoutBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(mViewBinding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val bean = datas[position]
        holder.mBinding.libMirrorSearchItemTitle.text = bean.showName
        holder.mBinding.libMirrorSearchItemDsc.text = String.format("%s%s%s", bean.cityAddressName, bean.areaAddressName, bean.addressDetail)
        val distance = bean.distance
        if (0f < distance && 1.0f > distance) {
            holder.mBinding.libMirrorSearchItemDistance.text = String.format("%.1fm", distance * 1000)
            holder.mBinding.libMirrorSearchItemDistance.visibility = View.VISIBLE

            holder.mBinding.libMirrorSearchItemDistanceNav.text = String.format("%.1fm", distance * 1000)
            holder.mBinding.libMirrorSearchItemDistanceNav.visibility = View.VISIBLE
        } else if (1.0f <= distance) {
            holder.mBinding.libMirrorSearchItemDistance.text = String.format("%.1fkm", distance)
            holder.mBinding.libMirrorSearchItemDistance.visibility = View.VISIBLE

            holder.mBinding.libMirrorSearchItemDistanceNav.text = String.format("%.1fkm", distance)
            holder.mBinding.libMirrorSearchItemDistanceNav.visibility = View.VISIBLE
        } else {
            holder.mBinding.libMirrorSearchItemDistance.visibility = View.GONE
            holder.mBinding.libMirrorSearchItemDistanceNav.visibility = View.GONE
        }

        if (Router.FragmentScope.STORE_INDEX_FRAGMENT == sourceFrom) {
            /* 镜像店 */
            holder.mBinding.libMirrorSearchItemRight.visibility = View.VISIBLE
            holder.mBinding.libMirrorSearchItemNav.visibility = View.GONE
            holder.mBinding.libMirrorSearchShopSearchItemLayoutNavButton.setOnClickListener {
                this.onItemClickListener.invoke(bean)
            }
            holder.itemView.setRepeatClickListener {
                if (bean.errStation) {
                    ARouter.getInstance().build(Router.ActivityScope.mirrorStoreDetailError)
                        .withString(CommonConstant.BundleKey.STATION_CODE, bean.stationCode)
                        .navigation()

                } else {
                    when (bean.mirrorType) {
                        StoreInfoEntity.MirrorType.DEFAULT -> {
                            //标准店
                            MirrorJump.jumpMirrorStoreHome(bean.stationCode, bean.stationType)
                        }

                        StoreInfoEntity.MirrorType.TRAVEL -> {
                            //上海世茂店
                            MirrorJump.jumpMirrorTravelStoreHome(bean.stationCode)
                        }

                        StoreInfoEntity.MirrorType.WINWILL -> {
                            //问闻店
                            MirrorJump.jumpMirrorWinWillStoreHome(bean.stationCode)
                        }
                    }
                }
                clickBlock?.invoke(GoodsListAdapter.CLICK_ITEM, position, bean)
            }
        } else if (Router.ActivityScope.shopSearch == sourceFrom) {
            /* 客服 */
            holder.mBinding.libMirrorSearchItemRight.visibility = View.GONE
            holder.mBinding.libMirrorSearchItemNav.visibility = View.VISIBLE
            holder.mBinding.libMirrorSearchShopSearchItemLayoutNavButton.setOnClickListener {
                this.onItemClickListener.invoke(bean)
            }
            holder.itemView.setRepeatClickListener {
                this.onItemClickListener.invoke(bean)
            }
        }

        val phone = bean.showPhone
        if (phone.isNotEmpty()) {
            holder.mBinding.libMirrorSearchItemLayoutPhone.text = bean.showPhone
            holder.mBinding.libMirrorSearchItemLayoutPhone.visibility = View.GONE
        } else {
            holder.mBinding.libMirrorSearchItemLayoutPhone.visibility = View.GONE
        }

        val mirrorAge = bean.stationLvText
        if (mirrorAge.isNotEmpty()) {
            holder.mBinding.libMirrorAdapterMirrorListTag.text = String.format("%s", mirrorAge)
            holder.mBinding.libMirrorAdapterMirrorListTag.visibility = View.VISIBLE
        } else {
            holder.mBinding.libMirrorAdapterMirrorListTag.visibility = View.INVISIBLE
        }

        //店铺类型
        val storeType = bean.stationType
        val storeTypeVal = bean.stationTypeText
        holder.mBinding.libMirrorAdapterMirrorListTagType.text = storeTypeVal
        val normalShape = GradientDrawable()
        normalShape.setColor(Color.parseColor("#FFFFFF"))
        normalShape.cornerRadius = 28f.px()
        var colorVal = Color.parseColor("#FFFFFF")
        when (storeType) {
            StoreInfoEntity.StationType.RED -> {
                colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_red)
                holder.mBinding.libMirrorAdapterMirrorListTagType.visibility = View.VISIBLE
            }

            StoreInfoEntity.StationType.GREEN -> {
                colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_green)
                holder.mBinding.libMirrorAdapterMirrorListTagType.visibility = View.VISIBLE
            }

            StoreInfoEntity.StationType.BLACK -> {
                colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_black)
                holder.mBinding.libMirrorAdapterMirrorListTagType.visibility = View.VISIBLE
            }

            StoreInfoEntity.StationType.CUSTOM -> {
                colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_custom)
                holder.mBinding.libMirrorAdapterMirrorListTagType.visibility = View.VISIBLE
            }

            StoreInfoEntity.StationType.TOPIC -> {
                colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_topic)
                holder.mBinding.libMirrorAdapterMirrorListTagType.visibility = View.VISIBLE
            }

            StoreInfoEntity.StationType.FAST -> {
                colorVal = ContextCompat.getColor(context, R.color.lib_mirror_store_fast)
                holder.mBinding.libMirrorAdapterMirrorListTagType.visibility = View.VISIBLE
            }
        }
        if (storeTypeVal == "") {
            holder.mBinding.libMirrorAdapterMirrorListTagType.visibility = View.GONE
        }
        normalShape.setStroke(0.5f.roundPx(), colorVal)
        holder.mBinding.libMirrorAdapterMirrorListTagType.setTextColor(colorVal)
        holder.mBinding.libMirrorAdapterMirrorListTagType.background = normalShape
    }

    override fun getItemCount(): Int {
        return datas.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun setData(list: MutableList<StoreInfoEntity>? = mutableListOf()) {
        datas = list ?: mutableListOf()
        notifyDataSetChanged()
    }

    fun addData(list: MutableList<StoreInfoEntity>?) {
        if (list != null) {
            datas.addAll(list)
            notifyDataSetChanged()
        }
    }

    fun setClickBlock(clickBlock: (Int, Int, StoreInfoEntity) -> Unit) {
        this.clickBlock = clickBlock
    }

    class ViewHolder(binding: LibMirrorShopSearchItemLayoutBinding) : RecyclerView.ViewHolder(binding.root) {
        val mBinding = binding
    }

    companion object {
        const val CLICK_ITEM = 0
    }
}