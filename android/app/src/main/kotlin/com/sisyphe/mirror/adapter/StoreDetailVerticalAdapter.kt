package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.mobile.databinding.LibMirrorActivityStoreDetailVerticalItemBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 镜像店店铺详情，书架-垂直模块-水平滚动书架
 */
class StoreDetailVerticalAdapter(private val stationCode: String) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    val mEntities = mutableListOf<StoreShowLayoutModelEntity>()

    private var mContext: Context? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        val binding = LibMirrorActivityStoreDetailVerticalItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val entity = mEntities[position]
            val title = entity.title
            val subTitle = entity.subTitle
            val refCode = entity.refCode
            val type = entity.type
            holder.binding.libMirrorActivityStoreDetailVerticalItemTitle.text = title
            holder.binding.libMirrorActivityStoreDetailVerticalItemDesc.text = subTitle
            holder.binding.libMirrorActivityStoreDetailVerticalItemRecycleView.apply {
                // 加载书列表
                dealRequest(stationCode, entity)
            }
            var frontCategoryCode = ""
            var currentZoneDetail = ""
            holder.binding.libMirrorActivityStoreDetailVerticalItemMore.setOnClickListener {
                //跳转更多(类型 1区位 2前台类目)
                if (type == 1) {
                    currentZoneDetail = refCode
                } else if (type == 2) {
                    frontCategoryCode = refCode
                }
                ARouter.getInstance()
                    .build(Router.ActivityScope.mirrorGoodsList)
                    .withString(CommonConstant.BundleKey.CATEGORY_TYPE, "$type")
                    .withString(CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_CODE, frontCategoryCode)
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, frontCategoryCode)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                    .withString(CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE, currentZoneDetail)
                    .withString(CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_NAME, title)
                    .navigation()
            }
        }
    }

    override fun getItemCount(): Int {
        return mEntities.size
    }

    fun setDatas(models: MutableList<StoreShowLayoutModelEntity>) {
        mEntities.clear()
        mEntities.addAll(models)
        notifyDataSetChanged()
    }

    private class MyViewHolder(var binding: LibMirrorActivityStoreDetailVerticalItemBinding) : RecyclerView.ViewHolder(binding.root)

}