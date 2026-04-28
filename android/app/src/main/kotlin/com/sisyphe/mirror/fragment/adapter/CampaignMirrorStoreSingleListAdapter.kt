package com.sisyphe.mirror.fragment.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.mirror.response.CampaignMirrorStoreDetailResponse
import com.sisyphe.mirror.utils.MirrorJump
import com.sisyphe.mobile.databinding.LibMirrorAdapterCampaignMirrorStoreSingleListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router


/**
 * 镜像店-本地活动适配器
 * 单个门店下面的全部门店
 */
class CampaignMirrorStoreSingleListAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mArrayList = arrayListOf<CampaignMirrorStoreDetailResponse.CampaignMirrorStoreEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMirrorAdapterCampaignMirrorStoreSingleListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return mArrayList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = mArrayList[position]
            holder.binding.libMirrorAdapterCampaignMirrorStoreSingleListTitle.text = bean.showName
            val distanceFloat = bean.distance.toFloat()
            if (position == 0) {
                if (distanceFloat < 1) {
                    holder.binding.libMirrorAdapterCampaignMirrorStoreSingleListContent.text = String.format("距离最近 %.1fm", distanceFloat * 1000)
                } else {
                    holder.binding.libMirrorAdapterCampaignMirrorStoreSingleListContent.text = String.format("距离最近 %.1fkm", distanceFloat)
                }
            } else {
                if (distanceFloat < 1) {
                    holder.binding.libMirrorAdapterCampaignMirrorStoreSingleListContent.text = String.format("%.1fm", distanceFloat * 1000)
                } else {
                    holder.binding.libMirrorAdapterCampaignMirrorStoreSingleListContent.text = String.format("%.1fkm", distanceFloat)
                }
            }

            holder.binding.libMirrorAdapterCampaignMirrorStoreSingleListToStore.setOnClickListener {
                //镜像店跳转
                val stationCode = bean.stationCode
                if (bean.errStation) {
                    ARouter.getInstance().build(Router.ActivityScope.mirrorStoreDetailError).withString(CommonConstant.BundleKey.STATION_CODE, stationCode).navigation()
                } else {
                    when (bean.mirrorType) {
                        CampaignMirrorStoreDetailResponse.MirrorType.DEFAULT -> {
                            //标准店
                            MirrorJump.jumpMirrorStoreHome(stationCode, bean.stationType, StoreInfoEntity.MirrorFrom.MIRRORAD)
                        }

                        CampaignMirrorStoreDetailResponse.MirrorType.TRAVEL -> {
                            //定制店-上海世茂店
                            MirrorJump.jumpMirrorTravelStoreHome(stationCode, StoreInfoEntity.MirrorFrom.MIRRORAD)
                        }

                        CampaignMirrorStoreDetailResponse.MirrorType.WINWILL -> {
                            //定制店-问闻书店
                            MirrorJump.jumpMirrorWinWillStoreHome(stationCode, StoreInfoEntity.MirrorFrom.MIRRORAD)
                        }
                    }
                }
            }
        }
    }

    fun insert(campaignMirrorStoreEntity: ArrayList<CampaignMirrorStoreDetailResponse.CampaignMirrorStoreEntity>) {
        this.mArrayList.apply {
            clear()
            addAll(campaignMirrorStoreEntity)
        }
        notifyDataSetChanged()
    }


    inner class Holder(val binding: LibMirrorAdapterCampaignMirrorStoreSingleListBinding) : RecyclerView.ViewHolder(binding.root)
}