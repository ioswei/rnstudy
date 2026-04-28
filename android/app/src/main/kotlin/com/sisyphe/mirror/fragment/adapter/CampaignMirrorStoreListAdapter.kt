package com.sisyphe.mirror.fragment.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.utils.jumpToMirrorDetail

import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.pojo.mirror.response.CampaignMirrorStoreListResponse
import com.sisyphe.mirror.fragment.dialog.CampaignMirrorStoreListDialog
import com.sisyphe.mobile.databinding.LibMirrorAdapterCampaignMirrorStoreListBinding


/**
 * 镜像店-本地活动适配器
 */
class CampaignMirrorStoreListAdapter(private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = arrayListOf<CampaignMirrorStoreListResponse.CampaignMirrorStoreEntity>()
    private var mHasMoreData = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibMirrorAdapterCampaignMirrorStoreListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]
            holder.binding.libMirrorAdapterCampaignMirrorStoreListCampaignName.text = bean.activityTitle
            val storeInfoList = bean.stationInfos
            when (storeInfoList.size) {
                0 -> {
                    holder.binding.libMirrorAdapterCampaignMirrorStoreListStoreName.visibility = View.INVISIBLE
                    holder.binding.root.setOnClickListener {

                    }
                }

                1 -> {
                    holder.binding.libMirrorAdapterCampaignMirrorStoreListStoreName.visibility = View.VISIBLE
                    val storeEntity = storeInfoList.first()
                    holder.binding.libMirrorAdapterCampaignMirrorStoreListStoreName.text = storeEntity.showName
                    holder.binding.root.setOnClickListener {
                        jumpToMirrorDetail(
                            storeType = storeEntity.stationType,
                            stationCode = storeEntity.stationCode,
                            questionCode = "",
                            mirrorType = storeEntity.mirrorType.name,
                            mirrorFrom = StoreInfoEntity.MirrorFrom.MIRRORAD
                        )
                    }
                }

                else -> {
                    holder.binding.libMirrorAdapterCampaignMirrorStoreListStoreName.visibility = View.VISIBLE
                    holder.binding.libMirrorAdapterCampaignMirrorStoreListStoreName.text = String.format("%d家门店", storeInfoList.size)
                    holder.binding.root.setOnClickListener {
                        CampaignMirrorStoreListDialog(bean).open(context)
                    }
                }
            }

            if (arrayList.size - 1 == position && !mHasMoreData) {
                holder.binding.libMirrorAdapterCampaignMirrorStoreListDivided.visibility = View.INVISIBLE
            } else {
                holder.binding.libMirrorAdapterCampaignMirrorStoreListDivided.visibility = View.VISIBLE
            }
        }
    }

    fun insert(arrayList: ArrayList<CampaignMirrorStoreListResponse.CampaignMirrorStoreEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    fun setHasMoreData(hasMoreData: Boolean = false) {
        mHasMoreData = hasMoreData
    }


    inner class Holder(val binding: LibMirrorAdapterCampaignMirrorStoreListBinding) : RecyclerView.ViewHolder(binding.root)
}