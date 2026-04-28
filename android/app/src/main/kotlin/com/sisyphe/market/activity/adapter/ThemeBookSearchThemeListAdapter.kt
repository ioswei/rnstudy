package com.sisyphe.market.activity.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Rect
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.poseidon.Poseidon
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterThemeBookAnimListFooterBinding
import com.sisyphe.mobile.databinding.LibMarketAdapterThemeBookSearchThemeListBinding
import com.sisyphe.mobile.databinding.LibMarketThemeBookThemeUpdateLocationBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 主题列表页商品页面数据适配器
 */
class ThemeBookSearchThemeListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val mGoodsEntityArrayList = mutableListOf<GoodsEntity>()
    private var mSourceName: String = "主题商品列表页"

    companion object {
        const val ITEM_NORMAL = 0
        const val ITEM_UPDATE_DONE = 1
        const val ITEM_FOOTER = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (mGoodsEntityArrayList[position].itemType) {
            GoodsEntity.ThemeBookSearchThemeType.ITEM_NORMAL -> {
                ITEM_NORMAL
            }

            GoodsEntity.ThemeBookSearchThemeType.ITEM_UPDATE_DONE -> {
                ITEM_UPDATE_DONE
            }

            GoodsEntity.ThemeBookSearchThemeType.ITEM_FOOTER -> {
                ITEM_FOOTER
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return when (viewType) {
            ITEM_NORMAL -> {
                NormalHolder(LibMarketAdapterThemeBookSearchThemeListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_UPDATE_DONE -> {
                UpdateHolder(LibMarketThemeBookThemeUpdateLocationBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_FOOTER -> {
                FooterHolder(LibMarketAdapterThemeBookAnimListFooterBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                NormalHolder(LibMarketAdapterThemeBookSearchThemeListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is NormalHolder) {
            if (mGoodsEntityArrayList.size > position) {
                val goodsEntity = mGoodsEntityArrayList[position]
                holder.binding.libMarketAdapterThemeBookSearchThemeListBg.setRepeatClickListener {

                    if (!Poseidon.getBoolean(CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK, false)) {
                        Poseidon.putBoolean(CommonConstant.BundleKey.IS_FIRST_USE_SUBSCRIPTION_THEME_BOOK, true)
                    }

                    jumpGoodsDetails(
                        spuCode = goodsEntity.spuCode,
                        sourceFrom = mSourceName
                    )
                }

                holder.binding.libMarketAdapterThemeBookSearchThemeListBg.loadSrcImage(
                    url = mGoodsEntityArrayList[position].appImgUrl,
                    placeResource = R.mipmap.lib_framework_product_default,
                    errorResource = R.mipmap.lib_framework_product_default,
                )
            }
        } else if (holder is UpdateHolder) {
            trojan.debug("UpdateHolder")
        } else {
            trojan.debug("FooterHolder")
        }
    }

    override fun getItemCount(): Int {
        return mGoodsEntityArrayList.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun insertData(arrayList: MutableList<GoodsEntity>, hasData: Boolean) {
        this.mGoodsEntityArrayList.clear()
        this.mGoodsEntityArrayList.addAll(arrayList)
        if (!hasData) {
            this.mGoodsEntityArrayList.add(GoodsEntity(itemType = GoodsEntity.ThemeBookSearchThemeType.ITEM_FOOTER))
        }
        notifyDataSetChanged()
    }


    @SuppressLint("NotifyDataSetChanged")
    fun addData(arrayList: MutableList<GoodsEntity>) {
        this.mGoodsEntityArrayList.addAll(arrayList)
        notifyDataSetChanged()
    }


    /**
     * 三个不同的样式
     * 1：上次更新到这里
     * 2：正常
     * 3：到底了
     */
    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        val layoutManager = recyclerView.layoutManager
        if (layoutManager is GridLayoutManager) {
            // 每行的item数 = spanCount / spanSize
            layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return try {
                        when (this@ThemeBookSearchThemeListAdapter.mGoodsEntityArrayList[position].itemType) {
                            GoodsEntity.ThemeBookSearchThemeType.ITEM_NORMAL -> {
                                1
                            }

                            GoodsEntity.ThemeBookSearchThemeType.ITEM_UPDATE_DONE -> {
                                3
                            }

                            GoodsEntity.ThemeBookSearchThemeType.ITEM_FOOTER -> {
                                3
                            }
                        }
                    } catch (e: Exception) {
                        1
                    }
                }
            }
        }
        recyclerView.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                super.getItemOffsets(outRect, view, parent, state)
                val position = parent.getChildAdapterPosition(view)
                if (mGoodsEntityArrayList[position].itemType == GoodsEntity.ThemeBookSearchThemeType.ITEM_NORMAL) {
                    if (0 == position || 1 == position || 2 == position) {
                        outRect.top = 12.roundPx()
                    }
                    return
                }
            }
        })
    }


    inner class UpdateHolder(val binding: LibMarketThemeBookThemeUpdateLocationBinding) : RecyclerView.ViewHolder(binding.root)
    inner class FooterHolder(val binding: LibMarketAdapterThemeBookAnimListFooterBinding) : RecyclerView.ViewHolder(binding.root)
    inner class NormalHolder(val binding: LibMarketAdapterThemeBookSearchThemeListBinding) : RecyclerView.ViewHolder(binding.root)

}