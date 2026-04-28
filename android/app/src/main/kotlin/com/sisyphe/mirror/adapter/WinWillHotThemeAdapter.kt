package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.gaea.entity.WinWillHotThemeEntity
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillHotThemeItemBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 镜像店,问问书店-热门主题列表
 */
class WinWillHotThemeAdapter(private val stationCode: String?) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mEntities = mutableListOf<WinWillHotThemeEntity>()

    private var mContext: Context? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        val binding = LibMirrorActivityWinWillHotThemeItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val entity = mEntities[position]
            val title = entity.tagName
            val tagCode = entity.tagCode
            val products = entity.productInfos
            holder.binding.libMirrorActivityWinWillHotThemeItemTitle.text = title
            holder.binding.libMirrorActivityWinWillHotThemeItemTitleMore.setOnClickListener {
                // 跳转主题商品列表
                ARouter.getInstance().build(Router.ActivityScope.mirrorWinWillProducts)
                    .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.ActivityScope.winWillHotTheme)
                    .withString(CommonConstant.BundleKey.CATEGORY_TYPE, "3")
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, title)
                    .withString(CommonConstant.BundleKey.MIRROR_TAG_CODE, tagCode)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                    .navigation()
            }

            holder.binding.libMirrorActivityWinWillHotThemeItemProduct.apply {
                // 加载书列表
                //stationCode?.let { dealRequest(it, tagCode) }
                setDatas(products, tagCode, stationCode)
            }
        }
    }

    override fun getItemCount(): Int {
        return mEntities.size
    }

    fun setDatas(models: MutableList<WinWillHotThemeEntity>) {
        mEntities.clear()
        mEntities.addAll(models)
        notifyDataSetChanged()
    }

    private class MyViewHolder(var binding: LibMirrorActivityWinWillHotThemeItemBinding) : RecyclerView.ViewHolder(binding.root)

}