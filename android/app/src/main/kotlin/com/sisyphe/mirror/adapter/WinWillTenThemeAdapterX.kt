package com.sisyphe.mirror.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mirror.view.WinWillTenThemeProductItemView
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillTenThemeItemXBinding
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillTenThemeItemXHeaderBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 镜像店,问问书店-十大主题列表
 */
class WinWillTenThemeAdapterX(private val stationCode: String?, private val index: Int = 0) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val ITEM_HEDER = 0
    private val ITEM_NORMAL = 1
    private var themeInfo: GoodsClassifyEntity? = null
    private val mEntities = mutableListOf<GoodsClassifyEntity>()

    //用于解决数据复用问题
    private val mProductsCache = mutableMapOf<String, MutableList<GoodsEntity>>()

    private var mContext: Context? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return if (viewType == ITEM_HEDER) {
            HeaderViewHolder(LibMirrorActivityWinWillTenThemeItemXHeaderBinding.inflate(LayoutInflater.from(parent.context), null, false))
        } else {
            ItemViewHolder(LibMirrorActivityWinWillTenThemeItemXBinding.inflate(LayoutInflater.from(parent.context), null, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is HeaderViewHolder) {
            dealHeaderCover(holder)
        } else if (holder is ItemViewHolder) {
            val index = position - 1
            if (mEntities.size > index) {
                val entity = mEntities[index]
                dealItemTitle(holder, entity)
                dealItemContent(holder, entity)
            }
        }
    }

    /**
     * 处理顶部Cover
     */
    private fun dealHeaderCover(holder: HeaderViewHolder) {
        val themeName = themeInfo?.categoryName
        val themeDesc = themeInfo?.categoryDescription

        holder.binding.libMirrorActivityWinWillTenThemeXItemHeadTitle.text = themeName
        holder.binding.libMirrorActivityWinWillTenThemeXItemHeadSubTitle.text = themeDesc
        when (index) {
            0 -> {
                holder.binding.libMirrorActivityWinWillTenThemeXItemHeadCover.setImageResource(R.mipmap.lib_mirror_ic_win_will_small_ten_theme1_bg)
            }

            1 -> {
                holder.binding.libMirrorActivityWinWillTenThemeXItemHeadCover.setImageResource(R.mipmap.lib_mirror_ic_win_will_small_ten_theme2_bg)
            }

            2 -> {
                holder.binding.libMirrorActivityWinWillTenThemeXItemHeadCover.setImageResource(R.mipmap.lib_mirror_ic_win_will_small_ten_theme3_bg)
            }

            3 -> {
                holder.binding.libMirrorActivityWinWillTenThemeXItemHeadCover.setImageResource(R.mipmap.lib_mirror_ic_win_will_small_ten_theme4_bg)
            }

            4 -> {
                holder.binding.libMirrorActivityWinWillTenThemeXItemHeadCover.setImageResource(R.mipmap.lib_mirror_ic_win_will_small_ten_theme5_bg)
            }

            5 -> {
                holder.binding.libMirrorActivityWinWillTenThemeXItemHeadCover.setImageResource(R.mipmap.lib_mirror_ic_win_will_small_ten_theme6_bg)
            }

            6 -> {
                holder.binding.libMirrorActivityWinWillTenThemeXItemHeadCover.setImageResource(R.mipmap.lib_mirror_ic_win_will_small_ten_theme7_bg)
            }

            7 -> {
                holder.binding.libMirrorActivityWinWillTenThemeXItemHeadCover.setImageResource(R.mipmap.lib_mirror_ic_win_will_small_ten_theme8_bg)
            }

            8 -> {
                holder.binding.libMirrorActivityWinWillTenThemeXItemHeadCover.setImageResource(R.mipmap.lib_mirror_ic_win_will_small_ten_theme9_bg)
            }

            9 -> {
                holder.binding.libMirrorActivityWinWillTenThemeXItemHeadCover.setImageResource(R.mipmap.lib_mirror_ic_win_will_small_ten_theme10_bg)
            }
        }
    }

    /**
     * 处理Item标题的显示和点击跳转
     */
    private fun dealItemTitle(holder: ItemViewHolder, entity: GoodsClassifyEntity) {
        val title = entity.categoryName
        val categoryCode = entity.categoryCode

        holder.binding.libMirrorActivityWinWillTenThemeItemXTitle.text = title
        holder.binding.libMirrorActivityWinWillTenThemeItemXTitleMore.setOnClickListener {
            // 跳转主题商品列表
            ARouter.getInstance().build(Router.ActivityScope.mirrorWinWillProducts)
                .withString(
                    CommonConstant.BundleKey.COME_FROM_INFO,
                    Router.ActivityScope.winWillTenTheme
                )
                .withString(CommonConstant.BundleKey.CATEGORY_TYPE, "2")
                .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, title)
                .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, categoryCode)
                .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                .navigation()
        }
    }

    /**
     * 处理Item商品的显示
     */
    private fun dealItemContent(holder: ItemViewHolder, entity: GoodsClassifyEntity) {
        val categoryCode = entity.categoryCode

        holder.binding.libMirrorActivityWinWillTenThemeItemXProduct.apply {
            sourceName = "镜像店概念店主题探索列表页"
            //用于解决数据复用问题
            setDataChangListener(object : WinWillTenThemeProductItemView.DataChangListener {
                override fun updateData(_categoryCode: String, productInfos: MutableList<GoodsEntity>) {
                    mProductsCache[_categoryCode] = productInfos
                }
            })
            // 加载书列表
            //主要解决无网络情况下，数据复用问题：缓存有数据就直接使用，无数据重新请求
            val productInfos = mProductsCache[categoryCode]
            if (productInfos == null) {
                //走请求
                stationCode?.let { dealRequest(it, categoryCode.toString()) }
            } else {
                //走缓存
                setDatas(productInfos)
            }
        }
    }

    override fun getItemCount(): Int {
        return if (mEntities.size == 0) {
            1
        } else {
            mEntities.size + 1
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == 0) {
            ITEM_HEDER
        } else {
            ITEM_NORMAL
        }
    }

    fun setThemeInfo(themeInfo: GoodsClassifyEntity?) {
        this.themeInfo = themeInfo
        notifyItemChanged(0)
    }

    fun setDatas(models: MutableList<GoodsClassifyEntity>) {
        mEntities.clear()
        mEntities.addAll(models)
        if (itemCount > models.size) {
            notifyItemRangeChanged(1, models.size)
        } else {
            notifyItemRangeChanged(0, models.size)
        }
    }

    private class HeaderViewHolder(var binding: LibMirrorActivityWinWillTenThemeItemXHeaderBinding) : RecyclerView.ViewHolder(binding.root)

    private class ItemViewHolder(var binding: LibMirrorActivityWinWillTenThemeItemXBinding) : RecyclerView.ViewHolder(binding.root)
}